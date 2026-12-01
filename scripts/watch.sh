#!/usr/bin/env bash
# Continuous build: recompiles on every file change.
set -euo pipefail
exec ./gradlew :app:assembleDebug testDebugUnitTest --continuous
