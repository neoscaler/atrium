#!/usr/bin/env bash
# Installiert Android SDK (platform 36, build-tools 36) idempotent nach $ANDROID_HOME.
set -euo pipefail
SDK="${ANDROID_HOME:-$PWD/.sdk}"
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
  "platforms;android-36" "build-tools;36.0.0" "platform-tools" >/dev/null
echo "Android SDK bereit: $SDK"
