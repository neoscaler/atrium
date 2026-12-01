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

- JDK 21, Android SDK (compileSdk 35) — unter NixOS z. B.:
  `nix shell nixpkgs#jdk21` und `sdk.dir` in `local.properties` setzen
- Immich-Server v3.x mit API-Key (Scopes: `asset.read`, `asset.view`,
  `asset.download`, `album.read`, `person.read`, `memory.read`)

## Build

```sh
./gradlew :app:assembleDebug
```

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
