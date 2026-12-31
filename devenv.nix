{ pkgs, ... }:

{
  languages.java = {
    enable = true;
    jdk.package = pkgs.jdk25;
    gradle.enable = true;
  };

  android = {
    enable = true;
    platforms.version = [ "36" ];
    buildTools.version = [ "36.0.0" ];
    systemImageTypes = [ "google_apis_playstore" ];
    abis = [ "arm64-v8a" ];
    emulator.enable = true;
    sources.enable = false;
    systemImages.enable = true;
    ndk.enable = false;
  };

  scripts.tests.exec = ''
    ./gradlew :shared:testAndroidHostTest :shared:jvmTest "$@"
  '';

  scripts.run.exec = ''
    set -e

    AVD_NAME="timetrackr"
    SYSTEM_IMAGE="system-images;android-36;google_apis_playstore;arm64-v8a"

    if ! avdmanager list avd | grep -q "Name: $AVD_NAME"; then
      echo "no" | avdmanager create avd -n "$AVD_NAME" -k "$SYSTEM_IMAGE" --device "pixel_6" --force
    fi

    if ! adb devices | grep -q "^emulator-"; then
      emulator -avd "$AVD_NAME" -netdelay none -netspeed full &
      adb wait-for-device
      until [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do
        sleep 2
      done
    fi

    ./gradlew :androidApp:installDebug
    adb shell am start -n wtf.lampe.timetrackr_app/.MainActivity
  '';

  enterShell = ''
    echo "timetrackr-app dev shell"
    echo "  Android  : ./gradlew :androidApp:assembleDebug"
    echo "  Desktop  : ./gradlew :desktopApp:hotRun --auto"
    echo "  iOS      : open iosApp/ in Xcode (needs macOS + Xcode, not provided by nix)"
    echo "  Tests    : tests"
    echo "  Run      : run  (boot emulator, install + launch android app)"
  '';

  enterTest = "tests";
}
