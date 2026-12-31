# Tasks: Timetracker

**Feature**: 001-timetracker | **Plan**: [plan.md](./plan.md)

Base package: `wtf.lampe.timetrackr_app`. Shared module root:
`shared/src/commonMain/kotlin/wtf/lampe/timetrackr_app/`.

## Phase 1: Setup

- [X] T001 Add `kotlin("plugin.serialization")` is NOT needed; confirm no new catalog entries required and that `shared/build.gradle.kts` keeps current deps (compose, lifecycle). No-op verification task.
- [X] T002 Create source package directories `model/`, `csv/`, `data/`, `platform/`, `ui/`, `ui/theme/` under `shared/src/commonMain/kotlin/wtf/lampe/timetrackr_app/`.

## Phase 2: Foundational (blocking prerequisites)

- [X] T003 [P] Create `model/EntryTime.kt` — value type (hour, minute), `HH:mm` format/parse, `Comparable`.
- [X] T004 [P] Create `model/EntryDate.kt` — value type (year, month, day), `dd.MM.yyyy` format/parse, `yearMonth()`, `Comparable`.
- [X] T005 [P] Create `model/YearMonth.kt` — (year, month), `displayName()`, `previous()`, `next()`, `Comparable`.
- [X] T006 Create `model/TimeEntry.kt` — id/date/start/end/label + validating factory `TimeEntry.create(...)` returning a result enforcing `end > start` and comma-free non-blank label (depends on T003, T004).
- [X] T007 [P] Create `model/PresetLabels.kt` — list incl. "Present", "Home office".

## Phase 3: User Story 1 — Log a time entry (P1)

**Goal**: Add an entry (day/start/end/label) and see it grouped by day.
**Independent test**: add entry → appears under correct day with right values.

- [X] T008 [US1] Create `data/TimeEntryRepository.kt` interface (observe entries, add, update, delete, replaceAll).
- [X] T009 [US1] Create `data/InMemoryTimeEntryRepository.kt` — `StateFlow<List<TimeEntry>>`, id generation.
- [X] T010 [US1] Create `ui/TimetrackerViewModel.kt` — `UiState` (selectedMonth, grouped entries, editor state, messages), intents: selectMonth, openAdd, addEntry. Grouping: day desc, start asc.
- [X] T011 [P] [US1] Create `ui/theme/Theme.kt` — Material3 color scheme + typography.
- [X] T012 [US1] Create `ui/TimetrackerScreen.kt` — month header with prev/next, day-grouped list, `+` FAB (depends on T010, T011).
- [X] T013 [US1] Create `ui/EntryEditorSheet.kt` — add form (day, start, end, label presets + free text) with inline validation message (depends on T010).
- [X] T014 [US1] Wire `App.kt` to host `TimetrackerScreen` inside the theme; remove Greeting demo usage.
- [X] T015 [P] [US1] Test `commonTest/.../TimeEntryValidationTest.kt` — "rejecting an entry whose end is before its start", "rejecting a label containing a comma", "accepting a valid entry".
- [X] T016 [P] [US1] Test `commonTest/.../TimeEntryRepositoryTest.kt` — "adding an entry lists it under its day", "entries within a day are ordered by start time".

## Phase 4: User Story 2 — Adjust an existing entry (P1)

**Goal**: Edit start/end/label and delete entries from the UI.
**Independent test**: edit an entry's end+label → list reflects it; delete → gone.

- [X] T017 [US2] Extend `TimetrackerViewModel` with intents: openEdit, updateEntry, deleteEntry; reject invalid edits with a message.
- [X] T018 [US2] Extend `EntryEditorSheet` to support edit mode (prefill, save = update) and a delete action.
- [X] T019 [US2] Add tap-to-edit + delete affordance to entry rows in `TimetrackerScreen`.
- [X] T020 [P] [US2] Test `TimeEntryRepositoryTest.kt` — "editing an entry updates its time and label", "deleting an entry removes it", "editing with end before start leaves the original unchanged".

## Phase 5: User Story 3 — Export a month to CSV and share (P2)

**Goal**: Export selected month as CSV and share/save it.
**Independent test**: known entries → exported CSV matches the fixed format.

- [X] T021 [US3] Create `csv/CsvCodec.kt` — `encode(entries): String` (header `Day,Start,End,Type` + rows), ordering day desc/start asc.
- [X] T022 [US3] Create `platform/Sharing.kt` — `expect fun shareCsv(fileName: String, content: String)`.
- [X] T023 [P] [US3] Implement `jvmMain` actual — `JFileChooser` save dialog writing the file.
- [X] T024 [P] [US3] Implement `androidMain` actual — `ACTION_SEND` text/csv via context holder.
- [X] T025 [P] [US3] Implement `iosMain` actual — `UIActivityViewController` from key window.
- [X] T026 [US3] Add `exportMonth()` intent to `TimetrackerViewModel` (filter by selected month, encode, call shareCsv with `"<Month Year>.csv"`).
- [X] T027 [US3] Add Export action to month menu in `TimetrackerScreen`.
- [X] T028 [P] [US3] Test `CsvCodecTest.kt` — "exporting a month produces csv with header Day,Start,End,Type", "exporting only includes the selected month".

## Phase 6: User Story 4 — Import a month from CSV (P2)

**Goal**: Import CSV, add valid rows, report malformed ones.
**Independent test**: CSV string → entries match line-for-line; round-trip lossless.

- [X] T029 [US4] Extend `csv/CsvCodec.kt` — `decode(text): CsvDecodeResult(entries, errors)` per contract (skip header, tolerate CRLF, collect row errors).
- [X] T030 [US4] Create `platform/FilePicking.kt` — `expect fun pickCsvContent(onResult: (String?) -> Unit)`.
- [X] T031 [P] [US4] Implement `jvmMain` actual — `JFileChooser` open dialog reading text.
- [X] T032 [P] [US4] Implement `androidMain` actual — `ACTION_OPEN_DOCUMENT` launcher via context holder.
- [X] T033 [P] [US4] Implement `iosMain` actual — `UIDocumentPickerViewController`.
- [X] T034 [US4] Add `importCsv()` intent to `TimetrackerViewModel` (pick → decode → add valid entries → surface error count).
- [X] T035 [US4] Add Import action to month menu in `TimetrackerScreen`.
- [X] T036 [P] [US4] Test `CsvCodecTest.kt` — "importing csv adds one entry per data row", "exported csv re-imports to identical entries", "importing a malformed row reports it and keeps valid rows".

## Phase 7: Persistence (cross-cutting, supports all stories)

- [X] T037 Create `platform/EntryStore.kt` — `expect` interface `EntryStore { load(): String?; save(content: String) }` + `expect fun provideEntryStore(): EntryStore`.
- [X] T038 [P] Implement `jvmMain` actual — `~/.timetrackr/entries.csv`.
- [X] T039 [P] Implement `androidMain` actual — `context.filesDir/entries.csv` + `AndroidPlatformContext` holder; init in `:androidApp` `MainActivity`.
- [X] T040 [P] Implement `iosMain` actual — file in `NSDocumentDirectory`.
- [X] T041 Create `data/PersistentTimeEntryRepository.kt` — wraps `InMemory` + `EntryStore`, loads on init (reassign ids), saves on every mutation, reusing `CsvCodec`.
- [X] T042 Wire `App.kt`/ViewModel factory to use `PersistentTimeEntryRepository` on device; keep `InMemory` for tests.

## Phase 8: Polish & Cross-Cutting

- [X] T043 [P] Test `MonthFilterTest.kt` — "month navigation moves to previous and next month", "only entries of the selected month are listed".
- [X] T044 [P] Modern UI pass: spacing, day section headers with daily total, empty-state, snackbar for messages in `TimetrackerScreen`.
- [X] T045 Remove obsolete `Greeting.kt`/`GreetingUtil.kt` demo and update `SharedCommonTest.kt` if it references them.
- [X] T046 Update `README.md` (features + CSV format) and confirm `CLAUDE.md` reflects the timetracker.
- [X] T047 Run `./gradlew :shared:jvmTest` and fix failures.

## Dependencies

- Setup (T001–T002) → Foundational (T003–T007) → all stories.
- US1 (T008–T016) is the MVP and unblocks US2.
- US2 (T017–T020) depends on US1.
- US3 (T021–T028) and US4 (T029–T036) depend on Foundational + repository (US1);
  US4 `decode` pairs with US3 `encode` in the same `CsvCodec`.
- Persistence (T037–T042) depends on `CsvCodec` (T021) and repository (T009).
- Polish (T043–T047) last.

## Parallel execution examples

- Foundational: T003, T004, T005, T007 in parallel (distinct files); T006 after T003/T004.
- US3 actuals T023/T024/T025 in parallel; US4 actuals T031/T032/T033 in parallel.
- Tests T015, T016, T020, T028, T036, T043 are parallel-friendly (distinct files).

## MVP scope

User Story 1 alone (T001–T016) is a usable MVP: log and view time entries.
