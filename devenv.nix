{ pkgs, lib, ... }:

let
  # Newer devenv no longer interpolates $DEVENV_ROOT into env; resolve root directly.
  root = let envRoot = builtins.getEnv "DEVENV_ROOT"; in if envRoot != "" then envRoot else toString ./.;
  # aapt2 version expected by AGP 9.5.3; patched as a Nix derivation (NixOS cannot
  # run the generic Linux binary otherwise).
  aapt2Version = "9.5.3-16666295";
  aapt2Jar = pkgs.fetchurl {
    url = "https://dl.google.com/dl/android/maven2/com/android/tools/build/aapt2/${aapt2Version}/aapt2-${aapt2Version}-linux.jar";
    hash = "sha256-+hAUyxQxYi0pLvVbqHDnWILqGZh77FQWmLkS9Eai0I8=";
  };
  aapt2 = pkgs.runCommand "aapt2-nix-${aapt2Version}" { nativeBuildInputs = [ pkgs.unzip pkgs.patchelf ]; } ''
    mkdir -p tmp "$out/bin"
    unzip -p ${aapt2Jar} aapt2 > tmp/aapt2
    chmod +x tmp/aapt2
    patchelf --set-interpreter ${pkgs.glibc}/lib/ld-linux-x86-64.so.2 \
      --set-rpath ${lib.makeLibraryPath [ pkgs.glibc pkgs.stdenv.cc.cc.lib ]} tmp/aapt2
    mv tmp/aapt2 "$out/bin/aapt2"
  '';
in
{
  languages.java = {
    enable = true;
    jdk.package = pkgs.jdk21;
  };

  packages = [
    pkgs.gradle_9 # bootstrap for ./gradlew and codegen (litote plugin needs Gradle 9+)
    pkgs.unzip
    pkgs.curl
    pkgs.jq
  ];

  env = {
    ANDROID_HOME = "${root}/.sdk";
    ANDROID_SDK_ROOT = "${root}/.sdk";
    # Robolectric NATIVE-Grafik (libandroid_graphics aus android-all) braucht libz;
    # auf NixOS sonst Bitmap.createBitmap -> null in Compose-Screenshot-Tests.
    LD_LIBRARY_PATH = lib.makeLibraryPath [ pkgs.zlib ];
  };

  enterShell = ''
    echo "== atrium devenv =="
    echo "JDK:        $(java -version 2>&1 | head -1)"
    echo "Android SDK: $ANDROID_HOME"
    bash scripts/setup-android-sdk.sh
    # aapt2 override (NixOS): exported env vars do not survive direnv and
    # local.properties is not picked up as an AGP project property; therefore user-level
    # ~/.gradle/gradle.properties (machine-local, not in the repo). Overrides the
    # binary downloaded by AGP, which does not start on NixOS.
    mkdir -p "$HOME/.gradle"
    touch "$HOME/.gradle/gradle.properties"
    grep -v '^android.aapt2FromMavenOverride=' "$HOME/.gradle/gradle.properties" > "$HOME/.gradle/gradle.properties.tmp" || true
    echo "android.aapt2FromMavenOverride=${aapt2}/bin/aapt2" >> "$HOME/.gradle/gradle.properties.tmp"
    mv "$HOME/.gradle/gradle.properties.tmp" "$HOME/.gradle/gradle.properties"
  '';
}
