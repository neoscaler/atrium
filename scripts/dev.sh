#!/usr/bin/env bash
# Baut, testet, installiert auf verbundenem Geraet/Emulator und startet die App.
set -euo pipefail
./gradlew :app:assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n app.atrium/.MainActivity
