# Phase 0 Research: Timetracker

## Decision: Model date/time in plain Kotlin (no kotlinx-datetime)

- **Decision**: Represent a day as `EntryDate(year, month, day)` and a time as
  `EntryTime(hour, minute)`, both plain value types with formatting and ordering.
- **Rationale**: The feature needs only: format `dd.MM.yyyy` / `HH:mm`, compare
  times (end > start), and group/filter by `(year, month)`. All trivial in pure
  Kotlin. Avoiding `kotlinx-datetime` keeps the build dependency-free and
  offline-buildable, and sidesteps version-alignment risk with Kotlin 2.3.21.
- **Alternatives considered**: `kotlinx-datetime` (adds a dependency + version
  matrix for a few formatting/comparison operations we can do directly);
  `java.time` (not multiplatform — forbidden by constitution in commonMain).

## Decision: Persist by reusing the CSV codec

- **Decision**: `PersistentTimeEntryRepository` serializes all entries via the
  same `CsvCodec` used for export, stored in a per-platform app directory through
  the `EntryStore` seam. Ids are reassigned deterministically on load.
- **Rationale**: One serialization format to maintain and test. The CSV codec is
  already the round-trip-tested contract; reusing it for persistence means
  persistence correctness rides on the same tests.
- **Alternatives considered**: `kotlinx-serialization` JSON (extra dependency +
  plugin; unnecessary given the CSV codec already exists); SQLite/SQLDelight
  (overkill for hundreds of records, adds native driver complexity).

## Decision: Three platform seams — store, share, pick

- **Decision**: `expect fun`/`expect object` for (1) `EntryStore.load/save`,
  (2) `shareCsv(fileName, content)`, (3) `pickCsvContent(onResult)`.
- **Rationale**: These are the only capabilities with no common API. Keeping
  them to three narrow functions confines platform code and keeps all logic in
  common (constitution principle I).
- **Platform realizations**:
  - **Desktop (JVM)**: store = `~/.timetrackr/entries.csv` via `java.io`;
    share = `JFileChooser` save dialog writing the file; pick = `JFileChooser`
    open dialog reading text.
  - **Android**: store = `context.filesDir/entries.csv`; share = `ACTION_SEND`
    with `text/csv` (CSV as `EXTRA_TEXT`, filename as subject — no FileProvider
    needed); pick = `ACTION_OPEN_DOCUMENT` via a registered launcher. A small
    `AndroidPlatformContext` holder is initialized from `MainActivity`.
  - **iOS**: store = file in `NSDocumentDirectory`; share =
    `UIActivityViewController`; pick = `UIDocumentPickerViewController`,
    presented from the key window's root view controller.
- **Alternatives considered**: A multiplatform file library (okio/kotlinx-io)
  still cannot provide share sheets or document pickers, so platform seams are
  unavoidable regardless; adding such a lib would not reduce the seam count.

## Decision: State management with a Compose ViewModel

- **Decision**: `TimetrackerViewModel` (lifecycle `ViewModel`) exposes a single
  immutable `UiState` and intent functions; the UI is stateless and recomposes
  from state.
- **Rationale**: `lifecycle-viewmodel-compose` is already a project dependency
  and is multiplatform; keeps logic testable apart from Composables
  (constitution principle III).
- **Alternatives considered**: Raw `remember`/`mutableStateOf` in Composables
  (mixes logic into UI, harder to unit-test).
