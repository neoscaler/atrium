#!/usr/bin/env bash
# Schnellster Feedback-Loop: nur Kotlin kompilieren, kein APK.
set -euo pipefail
exec ./gradlew :app:compileDebugKotlin "$@"
