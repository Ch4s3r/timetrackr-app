# Implementation Plan: Timetracker

**Branch**: `001-timetracker` | **Date**: 2026-06-01 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `specs/001-timetracker/spec.md`

## Summary

A Kotlin Multiplatform + Compose Multiplatform time tracker. Users log time
spans with labels, edit/delete them, browse by month, and export/import a month
as CSV (`Day,Start,End,Type`). All domain logic (model, validation, CSV codec,
repository, month filtering) and the entire UI live in `:shared/commonMain` and
are unit-tested there. The only platform-specific code is the unavoidable I/O
edge: local persistence, the share sheet, and the file picker — each behind a
tiny `expect`/`actual` seam.

## Technical Context

**Language/Version**: Kotlin 2.3.21 (Multiplatform)

**Primary Dependencies**: Compose Multiplatform 1.11.0 (Material3),
lifecycle-viewmodel-compose. No new third-party libraries — date/time and CSV
are modeled in plain Kotlin to keep the build offline-friendly and dependency
-light.

**Storage**: Local only. Entries serialized to the app's own CSV (reusing the
export codec) in a per-platform app directory via an `EntryStore` seam.

**Testing**: `kotlin-test` in `commonTest`; run with `./gradlew :shared:jvmTest`
(also `testAndroidHostTest`, `iosSimulatorArm64Test`).

**Target Platform**: Android (minSdk 24), iOS (arm64 + simulator), Desktop (JVM 11).

**Project Type**: KMP mobile + desktop app; shared-only architecture.

**Performance Goals**: Instant UI (60 fps Compose); handles hundreds of entries
per month with no perceptible lag.

**Constraints**: Offline-capable; no backend; minimize platform-specific code
(constitution principle I).

**Scale/Scope**: Single user, single device; hundreds of entries per month.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Status | Notes |
|-----------|--------|-------|
| I. KMP-First, Shared-Only | PASS (with justified seams) | Logic + UI in commonMain. Persistence/share/pick require platform I/O → minimal `expect`/`actual`, justified in Complexity Tracking. |
| II. Compose Multiplatform UI | PASS | Material3 only, no native UI toolkits. |
| III. Test-Per-Use-Case | PASS | CSV codec, validation, repository, month filtering tested in commonTest with use-case-named tests. |
| IV. Centralized Dependencies | PASS | No inline versions; no new libs added. |
| V. Offline-First, Local Data | PASS | No network; local CSV persistence. |

Post-Phase-1 re-check: still PASS. The three `expect`/`actual` seams
(`EntryStore`, `shareCsv`, `pickCsvContent`) are the smallest possible surface
for genuinely platform-only capabilities.

## Project Structure

### Documentation (this feature)

```text
specs/001-timetracker/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── csv-format.md
├── checklists/
│   └── requirements.md
└── tasks.md
```

### Source Code (repository root)

```text
shared/src/commonMain/kotlin/wtf/lampe/timetrackr_app/
├── App.kt                          # Compose entry point → TimetrackerApp()
├── model/
│   ├── EntryDate.kt                # year/month/day value type, dd.MM.yyyy
│   ├── EntryTime.kt                # hour/minute value type, HH:mm, ordering
│   ├── TimeEntry.kt                # id, date, start, end, label + invariant
│   ├── YearMonth.kt                # month scope for view/export/import
│   └── PresetLabels.kt             # "Present", "Home office", ...
├── csv/
│   └── CsvCodec.kt                 # encode/decode Day,Start,End,Type + result
├── data/
│   ├── TimeEntryRepository.kt      # interface
│   ├── InMemoryTimeEntryRepository.kt
│   └── PersistentTimeEntryRepository.kt  # wraps store + InMemory
├── platform/
│   ├── EntryStore.kt               # expect: load()/save()
│   ├── Sharing.kt                  # expect fun shareCsv(...)
│   └── FilePicking.kt              # expect fun pickCsvContent(...)
├── ui/
│   ├── TimetrackerViewModel.kt     # state + intents (add/edit/delete/export/import/month)
│   ├── TimetrackerScreen.kt        # month header, day-grouped list, FAB
│   ├── EntryEditorSheet.kt         # add/edit bottom sheet with validation
│   └── theme/Theme.kt              # Material3 theme
└── Platform.kt                     # existing expect getPlatform()

shared/src/jvmMain/...      # actuals: file in user home; JFileChooser; write file
shared/src/androidMain/...  # actuals: filesDir via context holder; ACTION_SEND; OpenDocument
shared/src/iosMain/...      # actuals: NSDocumentDirectory; UIActivityViewController; UIDocumentPicker

shared/src/commonTest/kotlin/wtf/lampe/timetrackr_app/
├── CsvCodecTest.kt
├── TimeEntryValidationTest.kt
├── TimeEntryRepositoryTest.kt
└── MonthFilterTest.kt
```

**Structure Decision**: Shared-only (constitution principle I). Everything lives
in `:shared/commonMain` except three platform I/O seams. Platform app modules
stay thin (`setContent { App() }` / `Window { App() }` / `MainViewController`).

## Complexity Tracking

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|--------------------------------------|
| `expect`/`actual` for `EntryStore`, `shareCsv`, `pickCsvContent` | Local file location, the OS share sheet, and the document picker have no common-code API; they are inherently per-platform | A pure-common store/share is impossible — there is no multiplatform file path, share intent, or picker. Surface kept to 3 functions; all logic stays common. |
| Android needs a `Context`/`Activity` holder | Android file I/O, share intent, and picker all require a `Context`/`Activity` | Passing `Context` through common code would leak platform types into `commonMain`, violating principle I. A small holder set in `MainActivity` keeps common code clean. |
