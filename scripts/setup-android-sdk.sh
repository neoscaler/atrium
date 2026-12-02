#!/usr/bin/env bash
# Installs Android SDK (platform 37.2, build-tools 36) idempotently into $ANDROID_HOME.
set -euo pipefail
SDK="${ANDROID_HOME:-$PWD/.sdk}"

if [ -f "$SDK/.setup-done" ]; then
  echo "Android SDK ready: $SDK (cached)"
  exit 0
fi

mkdir -p "$SDK/cmdline-tools"

if [ ! -x "$SDK/cmdline-tools/latest/bin/sdkmanager" ]; then
  TMP="$(mktemp -d)"
  curl -sfL -o "$TMP/cmdtools.zip" \
    https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip
  unzip -q "$TMP/cmdtools.zip" -d "$SDK/cmdline-tools"
  mv "$SDK/cmdline-tools/cmdline-tools" "$SDK/cmdline-tools/latest"
  rm -rf "$TMP"
fi

yes | "$SDK/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK" --licenses >/dev/null 2>&1 || true
"$SDK/cmdline-tools/latest/bin/sdkmanager" --sdk_root="$SDK" \
  "platforms;android-37.2" "build-tools;36.0.0" "platform-tools" >/dev/null
touch "$SDK/.setup-done"
echo "Android SDK ready: $SDK"
