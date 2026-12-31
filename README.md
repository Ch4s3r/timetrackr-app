# Timetrackr

A cross-platform time tracker built with Kotlin Multiplatform and Compose
Multiplatform, targeting **Android, iOS, and Desktop (JVM)** from a single
shared codebase.

## Features

- **One-tap start/stop**: tap Start to begin tracking with a chosen label; the
  running entry shows a live elapsed timer. Tap Stop to record it. The running
  entry survives app restart. Tap the running entry's start time to correct it
  if tracking began late — the elapsed timer adjusts to match. The new start
  time can't be set in the future.
- **Two tabs**: *Track* shows only today's entries with the start/stop control
  pinned at the bottom; *Data* holds month browsing and CSV import/export.
- **Track time**: log a span (start–end) on any day with a label such as
  `Present` or `Home office`. Preset labels and free text are both
  supported.
- **Browse by month** (Data tab): entries grouped by day (newest first) with a
  per-day total; step between months from the header.
- **Adjust in the UI**: tap an entry's start time, end time, or label to change
  that field directly — the matching picker opens straight away, no extra dialog.
  End must be after start; labels can't contain commas.
- **No overlapping entries**: a day's entries may touch back-to-back but never
  overlap. Editing or creating an entry that would clash with an existing one on
  the same day is rejected (a message explains why); CSV import skips overlapping
  rows.
- **Delete an entry**: swipe an entry row sideways to delete it; a snackbar offers
  an Undo to restore it.
- **Export a month to CSV** and share it via the system share sheet (Android/
  iOS) or a save dialog (Desktop).
- **Import a month from CSV**: valid rows are added, malformed rows are reported.
- **Offline & local**: entries persist on-device; no account or network needed.
- **Material You theming** (Android 12+): the app adopts your system wallpaper
  colours automatically, with light/dark following the system setting. Other
  platforms use the built-in indigo/teal theme.

### CSV format

Header `Day,Start,End,Type`, day as `dd.MM.yyyy`, times as `HH:mm`:

```csv
Day,Start,End,Type
20.05.2026,11:00,11:30,Home office
20.05.2026,09:00,10:00,Home office
19.05.2026,08:00,16:00,Present
18.05.2026,09:00,17:00,Present
```

Export then import round-trips losslessly. The full contract lives in
[`specs/001-timetracker/contracts/csv-format.md`](./specs/001-timetracker/contracts/csv-format.md).

## Project layout

* [/iosApp](./iosApp/iosApp) contains an iOS application. Even if you’re sharing your UI with Compose Multiplatform,
  you need this entry point for your iOS app. This is also where you should add SwiftUI code for your project.

* [/shared](./shared/src) is for code that will be shared across your Compose Multiplatform applications.
  It contains several subfolders:
    - [commonMain](./shared/src/commonMain/kotlin) is for code that’s common for all targets.
    - Other folders are for Kotlin code that will be compiled for only the platform indicated in the folder name.
      For example, if you want to use Apple’s CoreCrypto for the iOS part of your Kotlin app,
      the [iosMain](./shared/src/iosMain/kotlin) folder would be the right place for such calls.
      Similarly, if you want to edit the Desktop (JVM) specific part, the [jvmMain](./shared/src/jvmMain/kotlin)
      folder is the appropriate location.

### Development environment (devenv)

A reproducible toolchain (JDK, Gradle, Android SDK) is provided via [devenv](https://devenv.sh).

- Automatically on `cd`: add `eval "$(devenv hook zsh)"` to your `~/.zshrc`, then run `devenv allow` once in the project.
- Manually: `devenv shell`.

The shell exports `ANDROID_HOME` and provisions Android platform 36 + build-tools 36.0.0,
so `./gradlew` works for Android and Desktop out of the box. iOS still requires macOS with
Xcode installed (not provided by Nix).

Run `tests` inside the dev shell, or `devenv test` outside it, to run the desktop and Android unit tests.

Run `run` inside the dev shell to boot the `timetrackr` emulator (creating the AVD on first
use), build the Android app, install it, and launch it.

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and
options:

- Android app: `./gradlew :androidApp:assembleDebug`
- Desktop app:
    - Hot reload: `./gradlew :desktopApp:hotRun --auto`
    - Standard run: `./gradlew :desktopApp:run`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :shared:testAndroidHostTest`
- Desktop tests: `./gradlew :shared:jvmTest`
- iOS tests: `./gradlew :shared:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…