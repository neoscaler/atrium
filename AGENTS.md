# AGENTS.md — Atrium

Native Android-App (Kotlin + Jetpack Compose): Android-Tablet (z. B. Pixel Tablet im Dock)
wird zum Smart-Home-Display + nativer Bildschirmschoner (DreamsService). Direkte
Immich-v3-API per API-Key — kein WebView, keine Middleware, kein Docker.

## Sprache & Kommunikation

- Antworten und Doku auf **Deutsch**, Code/APIs/Terms auf Englisch.
- Conventional Commits (`feat:`, `fix:`, `chore:`, `perf:`, `ci:`, …).
- Code **fachlich** strukturieren (nach Domäne, nicht nach Technik).
- Kommentare nur wenn nicht selbsterklärend — kein Code-Nacherzählen.
- Rückfragen/Entscheidungen über das `question`-Tool, nie als Fließtext.

## Tech-Stack (gepinnt, siehe `gradle/libs.versions.toml`)

Kotlin 2.2.20 · AGP 8.13.2 (compileSdk/targetSdk 36, minSdk 28, JVM 17) · Compose BOM
2025.09.01 (Material 3 **1.4 = Expressive**, UI responsiv via WindowSizeClass) · Hilt 2.57.2
(KSP 2.2.20-2.0.4) · Ktor 3.3.3 + kotlinx.serialization · Coil 3.3.0 · Media3 1.10.1 ·
CameraX 1.4.1 + ML Kit Barcode + ZXing · DataStore + EncryptedSharedPreferences (Keystore) ·
LeakCanary (debug) · Open-Meteo (Wetter, keyless). Gradle 8.14.8 (Wrapper).

## Architektur

Clean Architecture + UDF. Abhängigkeitsregel: `feature/*` hängt nur von `domain` +
`core/*` (Ausnahme: Medien-Factories in `core:media`).

```
app/            AtriumApp (Hilt), MainActivity (Config-Gate, Deep Link atrium://setup)
core/common     Dispatchers, Logger, DeepLinkBus
core/model      ServerConfig, MediaAsset, FaceBox, Album/Person, AppSettings, …
core/network    Ktor/OkHttp-Basis, LAN-Discovery (Port 2283, GET /api/server/version), ServerProbe (validateToken)
core/datastore  SecureStore (EncryptedSharedPreferences), SettingsStore (DataStore)
core/designsystem  M3-Theme
core/ui         SmartCrop (pure Geometrie + Tests)
core/input      DisplayInput (Touch jetzt, D-Pad/Android-TV später)
core/media      ImmichMediaFactory: Coil-ImageLoader + Media3-DataSource mit x-api-key (nur Immich-Host), Caches gedeckelt für 24/7
domain          Repository-Interfaces (SecureConfigRepository, AppSettingsRepository, ImmichRepository)
data/immich     generierter API-Client (src/generated, aus offiziellem Spec) + ImmichRepositoryImpl + Mapper
data/weather    Open-Meteo (geplant)
data/settings   Repository-Implementierungen
data/immich/codegen  eigener Gradle-9-Build: Immich-Spec → Kotlin/Ktor-Client (siehe codegen/README.md)
feature/settings  Setup (LAN-Scan, Felder, QR-Scan, Deep Link, validateToken) + Settings (M3 Expressive, Rail auf Tablets)
feature/player  PlayerViewModel (UDF), AssetFeed, PlayerScreen, Overlays, Gesten via DisplayInput
feature/dream   DreamsService (Phase 5)
```

## Festgelegte Entscheidungen

- HTTP: **Ktor 3** überall. DI: **Hilt**.
- Immich-Client: **Codegen aus offiziellem OpenAPI-Spec** (Litote-Plugin, Gradle 9 in `codegen/`),
  gepinnt auf Immich **v3.4.0-rc.0** (Commit `codegen/SPEC_PIN.txt`), `allowedPaths` schlank,
  **v3 only**. Regenerieren: siehe `codegen/README.md`.
- **Android TV später** (nach stabilem Tablet); `core:input` + Size-Classes halten TV-kompatibel.
- Video: **bis Ende, dann nächstes Asset** (stumm), Auto-Loop nur konfigurierbar.
- Setup: LAN-Autoerkennung → manuelle Felder → QR (`atrium://setup?server=…&key=…` oder JSON);
  Key nach `validateToken` sofort in EncryptedSharedPreferences, nie loggen.
- API-Key-Scopes: `asset.read`, `asset.view`, `asset.download`, `album.read`, `person.read`, `memory.read` (+ optional `tag.read`, `asset.statistics`).
- Gesichts-Boxen: `/faces` → `AssetFaceResponseDto`, auf 0..1 normalisiert (Smart Crop).
- Memories: `searchMemories(type = ON_THIS_DAY)`, Badge „Vor N Jahren".
- Features einzeln per Settings-Schalter: Ken Burns, Crossfade, Shuffle, Uhr, EXIF, Memory-Badge, Wetter; Quellen: Alle/Alben/Personen/Favoriten/Erinnerungen.
- UI: Material 3 Expressive, Phone = TopBar, Tablet (Expanded) = Navigation Rail.
- 24/7: Coil Memory-Cache 10 % Heap, Disk 512 MB, eine ExoPlayer-Instanz, State hält nur IDs/URLs.

## Entwicklung (NixOS)

```sh
direnv allow                  # devenv: JDK 21, Android SDK (.sdk/), gepatchtes aapt2
./gradlew :app:assembleDebug  # APK
scripts/test.sh               # Unit-Tests
scripts/compile.sh            # schnellster Compile-Loop (~4 s)
scripts/watch.sh              # --continuous Rebuild
scripts/dev.sh                # build + tests + adb install + App starten
```

- Nie `--no-daemon` in der Dev-Loop (Daemon warm: ~2 s, kalt ~36 s).
- `ORG_GRADLE_PROJECT_android.aapt2FromMavenOverride` setzt devenv automatisch (NixOS-aapt2-Patch); auf normalem Linux nicht nötig.
- CI: `.github/workflows/ci.yml` (JDK 21, SDK 36, `assembleDebug + testDebugUnitTest`, APK-Artefakt).
- Release: `.github/workflows/release.yml` bei Tag `v*` oder Release published — `assembleRelease`
  (debug-signiert, Version aus Tag via `-PversionName/-PversionCode`), APK als Artefakt + am Release angehängt
  (`atrium-<version>.apk`).

## Phasen-Status

0 ✅ Fundament · 1 ✅ Setup/Security (LAN-Scan, QR, Deep Link, Keystore) · 2 ✅ Immich-Datenlayer
(codegen, Repository, Mapper, Tests) · 3 ✅ Player-UDF + Settings-UI · 4 ⏳ Feinschliff Layouts ·
5 ⏳ **DreamsService** (nächste Phase) · 6 ⏳ Wetter + QR-Config-Teilen · 7 ⏳ 24/7-Härtung (Watchdog, 8h-Stresstest) ·
8 ⏳ Android-TV-Target

## Test-Stand

13 Unit-Tests grün (ServerConfig, QrPayloadParser, AssetMapper, SmartCrop).
Smoke auf Emulator (connectedAndroidTest) folgt mit Phase 5/7.
