# Atrium — Native Immich Display

Native Android-App (Kotlin + Jetpack Compose), die ein Android-Tablet — z. B. ein
Google Pixel Tablet im Dock — in ein Smart-Home-Display und einen nativen
Bildschirmschoner (Android `DreamsService`) verwandelt. Direkte Kommunikation mit
einem Immich-Server per API-Key, ohne WebView, Middleware oder Docker-Container.

## Tech-Stack

- Kotlin 2.x, Coroutines/Flow, Jetpack Compose (Material 3, Edge-to-Edge)
- Clean Architecture + UDF; Hilt (DI)
- Ktor 3 (HTTP), kotlinx.serialization; Immich-API-Client per Codegen aus dem
  offiziellen OpenAPI-Spec (siehe `codegen/`), gepinnt auf Immich v3.x
- Coil 3 (Bilder), Media3 ExoPlayer (Video), DataStore + EncryptedSharedPreferences
- Setup: LAN-Autoerkennung (Port 2283, `GET /api/server/version`), manuelle
  Eingabe mit Autofill, QR-Scan (`atrium://setup?server=…&key=…` oder JSON-QR)

## Voraussetzungen

- **Empfohlen: devenv + direnv** (reproduzierbares NixOS-Setup):
  ```sh
  nix shell nixpkgs#devenv -c devenv shell   # oder: direnv allow
  ```
  `devenv.nix` stellt JDK 21, Gradle 8, das Android SDK (`.sdk/`, per
  `scripts/setup-android-sdk.sh` idempotent) und ein gepatchtes `aapt2`
  (Nix-Derivation, via `ORG_GRADLE_PROJECT_android.aapt2FromMavenOverride`)
  bereit. `.envrc` aktiviert direnv.
- Ohne devenv: JDK 21 + Android SDK 36 manuell, `sdk.dir` in `local.properties`.
- Immich-Server v3.x mit API-Key (Scopes: `asset.read`, `asset.view`,
  `asset.download`, `album.read`, `person.read`, `memory.read`)

## Build & Entwicklung

```sh
./gradlew :app:assembleDebug     # APK bauen
./gradlew testDebugUnitTest      # oder: scripts/test.sh
scripts/dev.sh                   # build + tests + adb install + App starten
```

Beschleunigung (gemessen auf diesem Repo, mit Daemon):

- Daemon + Configuration Cache + Build Cache: **~2 s** für `assembleDebug + testDebugUnitTest` ohne Änderungen (kalter Daemon ~36 s)
- `scripts/compile.sh` — nur `:app:compileDebugKotlin`, **~4 s**
- `scripts/watch.sh` — `--continuous`: baut bei jeder Dateiänderung automatisch neu
- `configureondemand`, `nonTransitiveRClass`, KSP incrementell, Compose Strong Skipping, Test-`maxParallelForks`
- Faustregel: nie `--no-daemon` in der Entwicklung verwenden

CI baut identisch (`.github/workflows/ci.yml`).

## Modulstruktur

```
app/                  Application, MainActivity, Deep-Link-Handling
core/common           Dispatchers, Logger, DeepLinkBus
core/model            ServerConfig, AppSettings, DiscoveredServer, …
core/network          Ktor/OkHttp-Basis, LAN-Discovery, Server-Probe
core/datastore        EncryptedSharedPreferences (Key), DataStore (Settings)
core/designsystem     M3-Theme
core/ui               wiederverwendbare Compose-Komponenten
core/input            DisplayInput-Abstraktion (Touch jetzt, D-Pad/TV später)
domain                Repository-Interfaces
data/immich           generierter API-Client (src/generated) + Repository
data/weather          Open-Meteo-Client
data/settings         Repository-Implementierungen
feature/settings      Setup-Screen (LAN-Scan, Felder, QR, Validierung)
feature/player        Player-UDF, Layouts, Overlays (Phase 3+4)
feature/dream         DreamsService-Host (Phase 5)
codegen/              eigener Gradle-9-Build: Immich-Spec → Kotlin/Ktor-Client
```

Abhängigkeitsregel: `feature/*` hängt nur von `domain` + `core/*` ab.
`core:input` + Size-Classes halten den Player TV-kompatibel (Android-TV-Target folgt
nach stabilem Tablet-Betrieb).

## Immich-Spec aktualisieren

 siehe `codegen/README.md` (neuen Commit in `codegen/SPEC_PIN.txt` eintragen,
 `spec/immich-openapi-specs.json` neu laden, `gradle generateImmich` mit Gradle 9).
