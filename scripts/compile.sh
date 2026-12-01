#!/usr/bin/env bash
# Fastest feedback loop: compile Kotlin only, no APK.
set -euo pipefail
exec ./gradlew :app:compileDebugKotlin "$@"
