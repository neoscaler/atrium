{ pkgs, lib, ... }:

let
  # Neueres devenv interpoliert $DEVENV_ROOT in env nicht mehr; Root selbst aufloesen.
  root = let envRoot = builtins.getEnv "DEVENV_ROOT"; in if envRoot != "" then envRoot else toString ./.;
  # aapt2-Version, die AGP 8.13.2 erwartet; als Nix-Derivation gepatcht (NixOS kann
  # das generische Linux-Binary sonst nicht ausfuehren).
  aapt2Version = "8.13.2-14304508";
  aapt2Jar = pkgs.fetchurl {
    url = "https://dl.google.com/dl/android/maven2/com/android/tools/build/aapt2/${aapt2Version}/aapt2-${aapt2Version}-linux.jar";
    hash = "sha256-g5YJ1td21t1goCqld9lxk84+ZQzx3qq/BiMh4ju9a/Y=";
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
    pkgs.gradle_8 # nur zum Bootstrappen des Wrappers; Builds laufen ueber ./gradlew
    pkgs.unzip
    pkgs.curl
    pkgs.jq
  ];

  env = {
    ANDROID_HOME = "${root}/.sdk";
    ANDROID_SDK_ROOT = "${root}/.sdk";
  };

  enterShell = ''
    echo "== Atrium devenv =="
    echo "JDK:        $(java -version 2>&1 | head -1)"
    echo "Android SDK: $ANDROID_HOME"
    bash scripts/setup-android-sdk.sh
    # aapt2-Override (NixOS): gepunktete env vars ueberleben direnv nicht und
    # local.properties landet nicht als AGP-Projekt-Property; daher user-level
    # ~/.gradle/gradle.properties (maschinenlokal, nicht im Repo). Ueberschreibt das
    # von AGP heruntergeladene Binary, das auf NixOS nicht startet.
    mkdir -p "$HOME/.gradle"
    touch "$HOME/.gradle/gradle.properties"
    grep -v '^android.aapt2FromMavenOverride=' "$HOME/.gradle/gradle.properties" > "$HOME/.gradle/gradle.properties.tmp" || true
    echo "android.aapt2FromMavenOverride=${aapt2}/bin/aapt2" >> "$HOME/.gradle/gradle.properties.tmp"
    mv "$HOME/.gradle/gradle.properties.tmp" "$HOME/.gradle/gradle.properties"
  '';
}
