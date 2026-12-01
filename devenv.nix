{ pkgs, lib, ... }:

let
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
    package = pkgs.jdk21;
  };

  packages = [
    pkgs.gradle_8 # nur zum Bootstrappen des Wrappers; Builds laufen ueber ./gradlew
    pkgs.unzip
    pkgs.curl
    pkgs.jq
  ];

  env = {
    ANDROID_HOME = "$DEVENV_ROOT/.sdk";
    ANDROID_SDK_ROOT = "$DEVENV_ROOT/.sdk";
    # AGP liest aapt2FromMavenOverride als Projekt-Property; per env override setzen
    # (ueberschreibt das von AGP heruntergeladene Binary, das auf NixOS nicht startet).
    ORG_GRADLE_PROJECT_android.aapt2FromMavenOverride = "${aapt2}/bin/aapt2";
  };

  enterShell = ''
    echo "== Atrium devenv =="
    echo "JDK:        $(java -version 2>&1 | head -1)"
    echo "Android SDK: $ANDROID_HOME"
    bash scripts/setup-android-sdk.sh
  '';
}
