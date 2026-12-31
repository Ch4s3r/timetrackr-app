# Quickstart: Timetracker

## Run

- Desktop (hot reload): `./gradlew :desktopApp:hotRun --auto`
- Desktop (standard): `./gradlew :desktopApp:run`
- Android: `./gradlew :androidApp:assembleDebug` then install, or run from IDE.
- iOS: open `iosApp/` in Xcode and run.

## Test

```sh
./gradlew :shared:jvmTest
```

Use-case-named tests live in `shared/src/commonTest`.

## Try the core flows

1. **Log time**: tap the `+` FAB, pick a day, enter start/end (`HH:mm`), choose
   a preset label or type your own, save. The entry appears under its day.
2. **Adjust**: tap an entry to open the editor, change end time or label, save.
   Swipe / delete action removes it.
3. **Switch month**: use the month header arrows to move between months.
4. **Export**: month menu → Export CSV → share sheet (mobile) / save dialog
   (desktop). The file content matches `contracts/csv-format.md`.
5. **Import**: month menu → Import CSV → pick a file. Valid rows are added;
   malformed rows are reported.

## Validation you can observe

- Entering an end time before the start time shows an inline error and blocks
  save.
- A label with a comma is rejected (would break CSV columns).
