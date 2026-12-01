#!/usr/bin/env bash
# Continuous Build: kompiliert bei jeder Dateiänderung neu.
set -euo pipefail
exec ./gradlew :app:assembleDebug testDebugUnitTest --continuous
