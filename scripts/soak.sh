#!/usr/bin/env bash
# 24/7 soak test on a connected device or emulator (debug build, demo mode).
# usage: scripts/soak.sh [duration-seconds] [sample-seconds] [out-dir]
# defaults: 28800 s (8 h), 60 s samples, soak-<timestamp>/
set -euo pipefail

DURATION="${1:-28800}"
SAMPLE="${2:-60}"
OUT="${3:-soak-$(date +%Y%m%d-%H%M%S)}"
PKG="io.github.neoscaler.atrium"
ACTIVITY="$PKG/app.atrium.MainActivity"
APK="app/build/outputs/apk/debug/app-debug.apk"
ADB="${ADB:-adb}"
MAX_GROWTH_KB="${MAX_GROWTH_KB:-65536}"
STALL_LIMIT="${STALL_LIMIT:-3}"

if [ "$DURATION" -le 0 ] || [ "$SAMPLE" -le 0 ]; then
  echo "duration and sample interval must be positive seconds" >&2
  exit 2
fi

if ! "$ADB" devices | grep -qE 'device$'; then
  echo "No Android device or emulator connected (adb devices)." >&2
  exit 1
fi

mkdir -p "$OUT"
CSV="$OUT/samples.csv"
LOG="$OUT/logcat.txt"
SUMMARY="$OUT/summary.txt"
echo "elapsed_s,pss_kb,frames" > "$CSV"

echo "Building debug APK ..."
./gradlew :app:assembleDebug -q
"$ADB" install -r "$APK" > /dev/null

"$ADB" shell am force-stop "$PKG" > /dev/null 2>&1 || true
"$ADB" logcat -c

echo "Starting demo player for ${DURATION}s (samples every ${SAMPLE}s) ..."
"$ADB" shell "am start -a android.intent.action.VIEW -d 'atrium://demo?interval=3&weather=0&exif=1' -n $ACTIVITY" > /dev/null
sleep 15

PID="$("$ADB" shell pidof "$PKG" 2>/dev/null | tr -d '\r' || true)"
if [ -z "$PID" ]; then
  echo "atrium did not start" >&2
  exit 1
fi
"$ADB" logcat --pid="$PID" -v time > "$LOG" 2>&1 &
LOGCAT_PID=$!
cleanup() {
  kill "$LOGCAT_PID" 2>/dev/null || true
}
trap cleanup EXIT INT TERM

START="$(date +%s)"
BASELINE_PSS=""
FIRST_PSS=""
MAX_PSS=0
LAST_PSS=0
FIRST_FRAMES=""
LAST_FRAMES=""
PREV_FRAMES=""
SAME_FRAMES=0
SAMPLES=0
FAILURE=""

while :; do
  NOW="$(date +%s)"
  ELAPSED=$((NOW - START))

  PID="$("$ADB" shell pidof "$PKG" 2>/dev/null | tr -d '\r' || true)"
  if [ -z "$PID" ]; then
    FAILURE="process died at ${ELAPSED}s"
    break
  fi

  MEMINFO="$("$ADB" shell dumpsys meminfo "$PKG" 2>/dev/null || true)"
  PSS="$(printf '%s\n' "$MEMINFO" | awk '
    /TOTAL PSS:/ { gsub(/[^0-9]/, "", $3); print $3; exit }
    /^ *TOTAL / { gsub(/[^0-9]/, "", $2); print $2; exit }
  ')"
  GFX="$("$ADB" shell dumpsys gfxinfo "$PKG" 2>/dev/null || true)"
  FRAMES="$(printf '%s\n' "$GFX" | awk '/Total frames rendered:/ { print $4; exit }')"
  PSS="${PSS:-0}"
  FRAMES="${FRAMES:-0}"

  echo "${ELAPSED},${PSS},${FRAMES}" >> "$CSV"
  SAMPLES=$((SAMPLES + 1))
  [ -z "$FIRST_PSS" ] && FIRST_PSS="$PSS"
  [ -z "$FIRST_FRAMES" ] && FIRST_FRAMES="$FRAMES"
  # Warm up for two minutes before taking the memory baseline.
  if [ -z "$BASELINE_PSS" ] && [ "$ELAPSED" -ge 120 ]; then
    BASELINE_PSS="$PSS"
  fi
  if [ "$PSS" -gt "$MAX_PSS" ]; then MAX_PSS="$PSS"; fi
  LAST_PSS="$PSS"
  LAST_FRAMES="$FRAMES"

  if [ -n "$PREV_FRAMES" ]; then
    if [ "$FRAMES" -eq "$PREV_FRAMES" ]; then
      SAME_FRAMES=$((SAME_FRAMES + 1))
      if [ "$SAME_FRAMES" -ge "$STALL_LIMIT" ]; then
        FAILURE="no frames rendered for ${SAME_FRAMES} samples at ${ELAPSED}s"
        break
      fi
    else
      SAME_FRAMES=0
    fi
  fi
  PREV_FRAMES="$FRAMES"

  printf 'elapsed=%ss pss=%sMB frames=%s\n' "$ELAPSED" "$((PSS / 1024))" "$FRAMES"
  [ "$ELAPSED" -ge "$DURATION" ] && break

  REMAINING=$((DURATION - ELAPSED))
  WAIT="$SAMPLE"
  if [ "$REMAINING" -lt "$WAIT" ]; then WAIT="$REMAINING"; fi
  sleep "$WAIT"
done

cleanup
trap - EXIT INT TERM

CRASHES=0
if [ -s "$LOG" ]; then
  CRASHES="$(grep -c 'FATAL EXCEPTION' "$LOG" || true)"
fi
if [ "$CRASHES" -gt 0 ]; then
  FAILURE="${FAILURE:-$CRASHES fatal exception(s) in logcat}"
fi

if [ -z "$BASELINE_PSS" ]; then BASELINE_PSS="$FIRST_PSS"; fi
GROWTH=$((LAST_PSS - BASELINE_PSS))
if [ "$GROWTH" -gt "$MAX_GROWTH_KB" ]; then
  FAILURE="${FAILURE:-memory grew ${GROWTH}KB (limit ${MAX_GROWTH_KB}KB)}"
fi

{
  echo "duration_s=$ELAPSED"
  echo "samples=$SAMPLES"
  echo "pss_first_kb=$FIRST_PSS"
  echo "pss_baseline_kb=$BASELINE_PSS"
  echo "pss_last_kb=$LAST_PSS"
  echo "pss_max_kb=$MAX_PSS"
  echo "pss_growth_kb=$GROWTH"
  echo "frames_first=$FIRST_FRAMES"
  echo "frames_last=$LAST_FRAMES"
  echo "fatal_exceptions=$CRASHES"
  echo "failure=${FAILURE:-none}"
} | tee "$SUMMARY"

if [ -n "$FAILURE" ]; then
  echo "Soak test FAILED: $FAILURE" >&2
  exit 1
fi
echo "Soak test passed, artifacts in $OUT/"
