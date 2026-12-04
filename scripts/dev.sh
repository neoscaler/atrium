#!/usr/bin/env bash
# Builds, tests, installs on the connected device/emulator and launches the app.
set -euo pipefail
./gradlew :app:assembleDebug testDebugUnitTest
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n io.github.neoscaler.atrium/app.atrium.MainActivity
