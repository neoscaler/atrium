#!/usr/bin/env bash
# Screenshots vom Demo-Modus auf lokalem Emulator — ohne Immich-Instanz.
# Nutzung: scripts/screenshot.sh [out-dir] [anzahl-shots]
#   devenv aktiv (direnv), Emulator gestartet oder AVD vorhanden.
# Demo-Deep-Link: atrium://demo?interval=3&weather=1&exif=1
set -euo pipefail

OUT="${1:-screenshots}"
COUNT="${2:-6}"
PKG="io.github.neoscaler.atrium"
ACTIVITY="$PKG/app.atrium.MainActivity"
APK="app/build/outputs/apk/debug/app-debug.apk"

mkdir -p "$OUT"

if ! adb devices | grep -qE "device$"; then
    AVD="$(emulator -list-avds | head -1)"
    if [ -z "$AVD" ]; then
        echo "Kein Device und kein AVD gefunden. Emulator manuell starten." >&2
        exit 1
    fi
    echo "Starte Emulator: $AVD"
    nohup emulator -avd "$AVD" -no-snapshot -gpu swiftshader_indirect > /dev/null 2>&1 &
    adb wait-for-device
    while [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" != "1" ]; do
        sleep 2
    done
fi

echo "Baue Debug-APK …"
./gradlew :app:assembleDebug -q
adb install -r "$APK"

echo "Starte Demo-Modus (intervall=3s, Wetter+EXIF an) …"
adb shell "am start -a android.intent.action.VIEW -d 'atrium://demo?interval=3&weather=1&exif=1' -n $ACTIVITY" > /dev/null
sleep 5

SIZE="$(adb shell wm size | grep -oE '[0-9]+x[0-9]+' | head -1)"
W="${SIZE%x*}"
H="${SIZE#*x}"
echo "Display: ${W}x${H}"

shot() { adb exec-out screencap -p > "$OUT/$1.png"; echo "gespeichert: $OUT/$1.png ($(stat -c%s "$OUT/$1.png") Bytes)"; }

# Steuerleiste einblenden (Tap Mitte), aufnehmen, wieder ausblenden
adb shell input tap $((W / 2)) $((H / 2)) > /dev/null
sleep 1
shot "01_controls"
adb shell input tap $((W / 2)) $((H / 2)) > /dev/null

# Auto-Advance (3 s) abwarten — verschiedene Fotos inkl. Overlays
for i in $(seq -w 2 "$COUNT"); do
    sleep 3
    shot "$i"
done

echo "---"
echo "Fertig: $OUT"
for f in "$OUT"/*.png; do
    SIZE_BYTES=$(stat -c%s "$f")
    if [ "$SIZE_BYTES" -lt 60000 ]; then
        echo "WARNUNG: $f nur ${SIZE_BYTES} Bytes — evtl. schwarz/leer?" >&2
    fi
done
