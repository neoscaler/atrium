# atrium: a native Immich photo frame and Android screensaver

Turns an Android tablet into a full-screen display for your Immich library.
atrium is a native Android app (Kotlin + Jetpack Compose) that talks directly
to Immich over its REST API (v3 and v4) with an API key: no WebView, no embedded browser, no
companion server, no container, no middleware.

The same player runs two ways: as a normal app, and as a real Android
screensaver (`DreamService`) that Android starts when the tablet is docked or
charging. That is what turns a tablet into a photo frame instead of a browser
window that happens to be full-screen.

<a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/neoscaler/atrium">
  <img src="assets/obtainium-badge.png" alt="Get it on Obtainium" height="56">
</a>
<a href="https://neoscaler.github.io/atrium/repo">
  <img src="assets/fdroid-badge.png" alt="F-Droid repository" height="56">
</a>

[![Version](https://img.shields.io/github/v/release/neoscaler/atrium?style=flat-square&color=1E2630)](https://github.com/neoscaler/atrium/releases)
[![Downloads](https://img.shields.io/github/downloads/neoscaler/atrium/total?style=flat-square&label=downloads&color=1E2630)](https://github.com/neoscaler/atrium/releases)
[![Stars](https://img.shields.io/github/stars/neoscaler/atrium?style=flat-square&color=1E2630)](https://github.com/neoscaler/atrium/stargazers)
[![Platform](https://img.shields.io/badge/platform-Android%209%2B-1E2630?style=flat-square)](#install)
[![Language](https://img.shields.io/badge/kotlin-2.4.21-1E2630?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Build](https://img.shields.io/github/actions/workflow/status/neoscaler/atrium/ci.yml?style=flat-square&label=build)](https://github.com/neoscaler/atrium/actions/workflows/ci.yml)
[![License](https://img.shields.io/github/license/neoscaler/atrium?style=flat-square&color=1E2630)](LICENSE)

<img src="assets/demo.gif" alt="atrium slideshow: a pair of portrait photos and a full-bleed landscape photo, with clock, weather and photo details" width="800">

## Why atrium

- **Native, not a wrapped web app.** Kotlin + Compose, direct HTTP calls to
  Immich. No WebView, no embedded browser, no kiosk shell around a website.
- **A real Android screensaver.** atrium registers a `DreamService`, so Android
  starts it when the tablet is docked or charging and the system treats it as a
  screensaver. It is not a foreground activity that pretends to be one.
- **One player for app and dream.** Sources, timing, layouts, overlays and
  gestures behave the same in both modes.
- **No server component.** No Docker container, no reverse proxy, no companion
  service to install or maintain. The tablet talks to Immich, nothing else.
- **Built for 24/7.** Capped image caches, one video player, ID-only state,
  burn-in protection and a sleep window with a dim clock.
- **Native tablet layouts.** Landscape screens pair two portrait photos instead
  of pillarboxing one; portrait screens show the whole photo on a blurred fill.
  Face detection keeps the subject in frame.
- **Read-only by design.** atrium never writes, uploads or deletes. The API key
  only needs read scopes.

## Screenshots

| Portrait pair | Full-bleed landscape |
| --- | --- |
| <img src="assets/screenshots/tablet-pair.jpg" width="400" alt="Tablet landscape: two portrait photos side by side with clock, weather and EXIF overlays"> | <img src="assets/screenshots/tablet-landscape.jpg" width="400" alt="Tablet landscape: full-bleed landscape photo with clock, weather and EXIF overlays"> |
| Two portrait photos side by side, keeping faces in frame | One landscape photo filling the whole screen |

Tablet layout (1280 × 800): portrait pair on the left, full-bleed photo on the right,
both with clock, weather and location/EXIF overlays. Sample photos from
[Unsplash](https://unsplash.com/license).

## Features

- 📺 **Photo frame & screensaver**: fullscreen player, plus a native Android `DreamService` that starts automatically when docked or charging
- 🔌 **Direct from Immich**: your own server, your own library, no WebView, no middleware, no extra container
- 🖼️ **Photos & videos**: videos play muted to the end, then the slideshow continues
- 🎞️ **Slide transition & Ken Burns**: crossfade between slides, slow zoom on stills
- ⏱️ **Interval**: 5 s to 10 min per slide
- 📚 **Pick a source**: whole library, favorites, albums, people or tags — several per group, chosen in one picker
- 🗂️ **Album on demand**: tap the album icon, pick an album from the cover grid and it plays as a story, oldest photo first — then the normal slideshow takes over again
- 🚫 **Exclusions**: hide albums, people or tags, plus an optional year cutoff and minimum star rating
- 🧠 **Memories**: “On this day” and birthdays, mixed in by a configurable share
- 🎥 **Video share**: mix videos into the rotation, or show videos only at 100 %
- 🕒 **Clock & date overlay**
- 📍 **Photo details**: location, date, people, camera and description — each toggleable, also on memory slides
- 🏷️ **Memory badge**: “N years ago” on memory slides
- 🌦️ **Weather**: current conditions for the tablet’s location (Open-Meteo, no API key)
- 🗓️ **Calendar card**: upcoming events from the calendars synced on the tablet — Google, local and CalDAV (for example via DAVx5) — shown read-only in the top right as a swipeable stack of cards (1–5 events from the next 24 hours), rotating hourly; timed events within 6 hours lead the stack and rotate among themselves, while all-day and later events stay visible behind them; swipe the stack right to hide it for 2 hours
- 📊 **Library stats**: photo/video/album/person/tag counts and how many assets match your current selection (asset counts need the `asset.statistics` scope)
- 🌙 **Sleep window**: a black stage with a dim clock between set hours, tap wakes for 30 s
- 🛡️ **Burn-in protection**: moves the clock and overlays a few pixels every few minutes
- 🙂 **Face-aware crop**: keeps the largest face in frame; landscape screens pair two portraits side by side, portrait screens fit the whole photo on a blurred fill
- 🔒 **API key encrypted**: stored in Android Keystore, never logged
- 📶 **Quick setup**: LAN auto-discovery, manual fields with autofill, QR scan or deep link
- 🧪 **Demo mode** (debug builds only): bundled sample photos, no Immich or network required
- ♻️ **24/7 ready**: capped caches, a single video player, ID-only state

## Install

- **Obtainium** (recommended, gets updates automatically): use the badge above,
  or add `https://github.com/neoscaler/atrium` manually.
- **F-Droid repository** (Neo Store, Droid-ify, F-Droid): add
  `https://neoscaler.github.io/atrium/repo` with the fingerprint
  `9ab14cf2ab4fd0df0d22a51ebcf51743b34e77e01d489fd8906265585e3989a6`,
  open `fdroidrepos://neoscaler.github.io/atrium/repo?fingerprint=9ab14cf2ab4fd0df0d22a51ebcf51743b34e77e01d489fd8906265585e3989a6`
  on the device, or scan the code on the tablet:

  <img src="assets/fdroid-repo-qr.svg" width="160" alt="QR code that adds the atrium F-Droid repository">

- **APK**: download `atrium-<version>.apk` from
  [Releases](https://github.com/neoscaler/atrium/releases) and install it.

All three channels ship the same APK, signed with the project's release key, so
they update each other. The build is reproducible: given the tagged commit,

```sh
./gradlew :app:assembleRelease -PversionName=<x.y.z> -PversionCode=<xyzz>
```

produces the same binary that the release workflow publishes and the F-Droid
repository indexes.

Requirements:

- Android 9 (API 28) or newer; designed for a tablet in a dock
- Immich v3.x or v4.x reachable from the tablet (LAN is enough); older servers are rejected during setup
- An Immich API key with the read-only scopes below; no admin account and no
  password

### Immich API key

Create the key in Immich under *Account settings → API keys → New API key*.
Immich shows the secret once, so copy it before closing the dialog.

| Scope | Needed for |
| --- | --- |
| `asset.read` | Searching and sampling the photo pool |
| `asset.view` | Thumbnails and full-size media in the player |
| `asset.download` | Original files |
| `album.read` | Album picker and album contents |
| `person.read` | People picker and names on photos |
| `memory.read` | “On this day” and birthday memories |

Optional:

| Scope | Needed for |
| --- | --- |
| `tag.read` | Tag picker and tag exclusions |
| `asset.statistics` | Library statistics |

The key is validated against Immich when you connect, stored encrypted in the
Android Keystore, sent only to the configured Immich host and never written to
logs. It is read-only in practice: atrium only reads assets, albums, people,
tags, memories and faces.

## Setup

1. Start atrium. It scans your LAN for Immich on port 2283.
2. Enter the server URL and API key, or scan the QR code
   (`atrium://setup?server=…&key=…` or a JSON QR). Create the key first as
   described above. The key is validated and then stored encrypted.
3. Pick sources, interval and overlays in Settings.
4. Optional: set it as the system screensaver (*Android Settings → Display →
   Screensaver → atrium*). It then starts automatically while docked or charging.
5. Optional: enable Weather in Settings and allow location access (only asked
   when you switch it on).
6. Optional: enable *Overlays → Calendar* and allow calendar access to show the
   next events as a swipeable card stack in the top right (read-only, from the
   calendars already synced on the tablet; next 24 hours).

## Partner libraries

atrium shows everything Immich exposes to your account. To include a partner’s
photos and videos, enable **“Show in timeline”** for that partner in Immich
(*Settings → Sharing → partner → Show in timeline*). All of that partner’s
pictures and videos then appear in atrium automatically, with no extra setting
in the app. This works because Immich adds timeline-enabled partners to the
normal media search.

## Good to know

- Videos are always muted and play once; the slideshow continues afterwards.
- Archived and trashed assets are never shown.
- Memories are your own; partner memories are not exposed by the Immich API.
- A minimum rating also hides unrated photos; memories are filtered by rating as well,
  but album, person and tag exclusions only apply to the normal pool.
- Burn-in protection moves only the overlays, never the photo or its Ken Burns motion.
- Library stats are optional: without the `asset.statistics` scope the row stays hidden, everything else works.
- Faces are used to improve cropping and to show names on the photo, never uploaded anywhere.
- Weather uses the tablet’s current location; only those coordinates are sent to
  Open-Meteo. Nothing else leaves the device.
- Calendar access is read-only through the Android calendar provider. atrium reads
  events in a rolling 24-hour window, never edits them and never adds an account;
  event titles can be hidden in Settings for shared rooms.
- No writing, uploading or deleting: atrium is display-only.

## Development

### Tech stack

- Kotlin 2.x, Coroutines/Flow, Jetpack Compose (Material 3, edge-to-edge)
- Clean Architecture + UDF; Hilt (DI)
- Ktor 3 (HTTP), kotlinx.serialization; Immich API client generated from the
  official OpenAPI spec (see `codegen/`), pinned to Immich v4.x and compatible with v3.x
- Coil 3 (images), Media3 ExoPlayer (video), DataStore + EncryptedSharedPreferences

### Prerequisites

- **Recommended: devenv + direnv** (reproducible NixOS setup):
  ```sh
  nix shell nixpkgs#devenv -c devenv shell   # or: direnv allow
  ```
  `devenv.nix` provides JDK 21, Gradle 8, the Android SDK (`.sdk/`, via
  `scripts/setup-android-sdk.sh`, idempotent) and a patched `aapt2`
  (Nix derivation, via `ORG_GRADLE_PROJECT_android.aapt2FromMavenOverride`).
  `.envrc` enables direnv.
- Without devenv: JDK 21 + Android SDK 36 manually, `sdk.dir` in `local.properties`.

### Build

```sh
./gradlew :app:assembleDebug     # build APK
./gradlew testDebugUnitTest      # or: scripts/test.sh
./gradlew :app:lintDebug         # Android lint (also runs in CI)
./gradlew :app:connectedDebugAndroidTest  # device smoke tests (emulator or tablet)
scripts/dev.sh                   # build + tests + adb install + launch app
scripts/soak.sh                  # 8 h 24/7 soak run on a connected device
```

Speed (measured on this repo, with daemon):

- Daemon + Configuration Cache + Build Cache: **~2 s** for `assembleDebug + testDebugUnitTest` with no changes (cold daemon ~36 s)
- `scripts/compile.sh`: only `:app:compileDebugKotlin`, **~4 s**
- `scripts/watch.sh`: `--continuous` rebuilds automatically on every file change
- `configureondemand`, `nonTransitiveRClass`, incremental KSP, Compose Strong Skipping, test `maxParallelForks`
- Rule of thumb: never use `--no-daemon` in the dev loop

CI builds identically (`.github/workflows/ci.yml`).

### Releasing

Actions → *Release* → *Run workflow*: pick the version bump and run it. `auto`
derives the jump from the Conventional Commits since the last tag (`feat` →
minor, everything else → patch, `BREAKING CHANGE` or `type!:` → major); picking
major/minor/patch overrides it. With *publish* off the workflow only builds and
tests the APK.

A publish run resolves the next version and `versionCode` (`0.13.0` → `1300`),
builds and signs the APK, commits the new literals in `app/build.gradle.kts` and
`fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` as
`chore(release): x.y.z`, tags that commit, publishes the GitHub release with a
summary grouped by commit type and pushes the same APK to the F-Droid repository.
If a hand-written changelog for that `versionCode` already exists in the repo,
the workflow keeps it instead of overwriting it with commit subjects.

Pushing a `v<x.y.z>` tag by hand still works and skips the version commit; the
tag must be newer than the current release, otherwise the versionCode guard
aborts.

### Module structure

```
atrium/
├── app/               Application, MainActivity, deep-link handling
├── core/
│   ├── common/        Dispatchers, Logger, DeepLinkBus
│   ├── model/         ServerConfig, AppSettings, MediaAsset, …
│   ├── network/       Ktor/OkHttp base, LAN discovery, server probe
│   ├── datastore/     EncryptedSharedPreferences (key), DataStore (settings)
│   ├── designsystem/  M3 theme
│   ├── ui/            reusable Compose components
│   ├── input/         DisplayInput abstraction (touch now, D-Pad/TV later)
│   └── media/         Immich Coil ImageLoader + Media3 source with x-api-key
├── domain/            repository interfaces
├── data/
│   ├── immich/        generated API client (src/generated) + repository
│   ├── location/      device location for weather
│   ├── weather/       Open-Meteo client
│   ├── calendar/      Android calendar provider (read-only events)
│   └── settings/      repository implementations
├── feature/
│   ├── settings/      setup (LAN scan, fields, QR, validation) + settings
│   ├── player/        player UDF, layouts, overlays
│   └── dream/         DreamsService host
└── codegen/           own Gradle 9 build: Immich spec → Kotlin/Ktor client
```

Dependency rule: `feature/*` depends only on `domain` + `core/*`.
`core:input` + size classes keep the player TV-compatible (Android TV target
follows once tablet operation is stable).

### Updating the Immich spec

See `codegen/README.md` (enter the new commit in `codegen/SPEC_PIN.txt`,
reload `spec/immich-openapi-specs.json`, run `gradle generateImmich` with Gradle 9).

## AI disclosure

Most code in this repository was written by an AI coding agent from human prompts.
A human reviewed, built and tested every change before it was committed.
