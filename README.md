# atrium — Native Immich Display

Native Android app (Kotlin + Jetpack Compose) that turns an Android tablet — e.g. a
Google Pixel Tablet in its dock — into a smart-home display and a native
screensaver (Android `DreamsService`). Talks directly to an Immich server via
API key, no WebView, no middleware, no Docker container.

<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/neoscaler/atrium">
  <img src="assets/obtainium-badge.png" alt="Get it on Obtainium" height="48">
</a>

Direct link (opens the Obtainium app straight away if installed): `obtainium://add/https://github.com/neoscaler/atrium`

## Tech stack

- Kotlin 2.x, Coroutines/Flow, Jetpack Compose (Material 3, edge-to-edge)
- Clean Architecture + UDF; Hilt (DI)
- Ktor 3 (HTTP), kotlinx.serialization; Immich API client generated from the
  official OpenAPI spec (see `codegen/`), pinned to Immich v3.x
- Coil 3 (images), Media3 ExoPlayer (video), DataStore + EncryptedSharedPreferences
- Setup: LAN auto-discovery (port 2283, `GET /api/server/version`), manual
  input with autofill, QR scan (`atrium://setup?server=…&key=…` or JSON QR)

## Prerequisites

- **Recommended: devenv + direnv** (reproducible NixOS setup):
  ```sh
  nix shell nixpkgs#devenv -c devenv shell   # or: direnv allow
  ```
  `devenv.nix` provides JDK 21, Gradle 8, the Android SDK (`.sdk/`, via
  `scripts/setup-android-sdk.sh`, idempotent) and a patched `aapt2`
  (Nix derivation, via `ORG_GRADLE_PROJECT_android.aapt2FromMavenOverride`).
  `.envrc` enables direnv.
- Without devenv: JDK 21 + Android SDK 36 manually, `sdk.dir` in `local.properties`.
- Immich server v3.x with an API key (scopes: `asset.read`, `asset.view`,
  `asset.download`, `album.read`, `person.read`, `memory.read`)

## Build & development

```sh
./gradlew :app:assembleDebug     # build APK
./gradlew testDebugUnitTest      # or: scripts/test.sh
scripts/dev.sh                   # build + tests + adb install + launch app
```

Speed (measured on this repo, with daemon):

- Daemon + Configuration Cache + Build Cache: **~2 s** for `assembleDebug + testDebugUnitTest` with no changes (cold daemon ~36 s)
- `scripts/compile.sh` — only `:app:compileDebugKotlin`, **~4 s**
- `scripts/watch.sh` — `--continuous`: rebuilds automatically on every file change
- `configureondemand`, `nonTransitiveRClass`, incremental KSP, Compose Strong Skipping, test `maxParallelForks`
- Rule of thumb: never use `--no-daemon` in the dev loop

CI builds identically (`.github/workflows/ci.yml`).

## Module structure

```
app/                  Application, MainActivity, deep-link handling
core/common           Dispatchers, Logger, DeepLinkBus
core/model            ServerConfig, AppSettings, DiscoveredServer, …
core/network          Ktor/OkHttp base, LAN discovery, server probe
core/datastore        EncryptedSharedPreferences (key), DataStore (settings)
core/designsystem     M3 theme
core/ui               reusable Compose components
core/input            DisplayInput abstraction (touch now, D-Pad/TV later)
domain                Repository interfaces
data/immich           generated API client (src/generated) + repository
data/weather          Open-Meteo client
data/settings         Repository implementations
feature/settings      Setup screen (LAN scan, fields, QR, validation)
feature/player        Player UDF, layouts, overlays (phase 3+4)
feature/dream         DreamsService host (phase 5)
codegen/              own Gradle 9 build: Immich spec → Kotlin/Ktor client
```

Dependency rule: `feature/*` depends only on `domain` + `core/*`.
`core:input` + size classes keep the player TV-compatible (Android TV target
follows once tablet operation is stable).

## Updating the Immich spec

  see `codegen/README.md` (enter the new commit in `codegen/SPEC_PIN.txt`,
  reload `spec/immich-openapi-specs.json`, run `gradle generateImmich` with Gradle 9).

## AI disclosure

Most code in this repository was written by an AI coding agent from human prompts.
A human reviewed, built and tested every change before it was committed.
