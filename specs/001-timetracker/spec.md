# Feature Specification: Timetracker

**Feature Branch**: `001-timetracker`

**Created**: 2026-06-01

**Status**: Draft

**Input**: User description: "build a timetracker app: track time from/to with specific labels (e.g. Present, Home office), export/import csv via share per month (format Day,Start,End,Type), adjust times in the UI, modern compose look and feel."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Log a time entry with a label (Priority: P1)

A user records that they worked a span of time on a given day, tagging it with a
label such as "Present" or "Home office". The entry shows up in a list
grouped by day.

**Why this priority**: Capturing time is the core purpose of the app. Without
it nothing else has data to operate on. This alone is a usable MVP.

**Independent Test**: Open the app, add an entry (day, start, end, label),
confirm it appears under the correct day with the right start/end/label.

**Acceptance Scenarios**:

1. **Given** an empty day, **When** the user adds an entry 09:00–10:00 labeled
   "Home office" on 20.05.2026, **Then** the entry appears under
   20.05.2026 showing 09:00–10:00 and the label.
2. **Given** a day with one entry, **When** the user adds a second entry the
   same day, **Then** both entries appear under that day ordered by start time.
3. **Given** the add form, **When** the user enters an end time earlier than the
   start time, **Then** the app rejects it with a clear message and does not
   save.

---

### User Story 2 - Adjust an existing entry (Priority: P1)

A user corrects a previously logged entry — changing its start time, end time,
or label — directly in the UI.

**Why this priority**: Real time logs are edited constantly (forgot to stop,
wrong label). Editing is essential to the core loop, not optional polish.

**Independent Test**: With an existing entry, edit its end time and label, save,
and confirm the list reflects the new values; delete an entry and confirm it is
gone.

**Acceptance Scenarios**:

1. **Given** an entry 11:00–11:30, **When** the user changes the end time to
   12:00 and saves, **Then** the entry shows 11:00–12:00.
2. **Given** an entry, **When** the user changes its label and saves, **Then**
   the new label is shown.
3. **Given** an entry, **When** the user deletes it, **Then** it no longer
   appears in the list.
4. **Given** an edit with end before start, **When** the user tries to save,
   **Then** the change is rejected and the original entry is unchanged.

---

### User Story 3 - Export a month to CSV and share it (Priority: P2)

A user exports all entries of a chosen month as a CSV file and shares it through
the platform share mechanism (or saves it on desktop).

**Why this priority**: Backup and handoff to other systems. Adds
high value but depends on entries existing first.

**Independent Test**: With known entries across a month, trigger export, and
verify the produced CSV text matches the fixed format exactly.

**Acceptance Scenarios**:

1. **Given** four entries in May 2026, **When** the user exports May 2026,
   **Then** the CSV starts with header `Day,Start,End,Type` followed by one line
   per entry as `dd.MM.yyyy,HH:mm,HH:mm,Type`.
2. **Given** entries in several months, **When** the user exports May 2026,
   **Then** only May 2026 entries are included.
3. **Given** an exported CSV, **When** the user invokes share, **Then** the
   platform share sheet (Android/iOS) opens with the file, or a file is written
   to disk (Desktop).

---

### User Story 4 - Import a month from CSV (Priority: P2)

A user imports a CSV file in the fixed format, adding its entries to the app.

**Why this priority**: Completes the round-trip with export; lets users restore
or migrate data. Depends on the format contract from export.

**Independent Test**: Feed a CSV string in the fixed format to import and verify
the resulting entries match line-for-line.

**Acceptance Scenarios**:

1. **Given** a CSV with header and four data rows, **When** the user imports it,
   **Then** four entries appear with matching day/start/end/label.
2. **Given** a CSV exported by the app, **When** it is re-imported, **Then** the
   entries are identical to the originals (lossless round-trip).
3. **Given** a CSV with a malformed row, **When** the user imports it, **Then**
   valid rows are imported and the malformed row is reported, not silently
   dropped without notice.

---

### Edge Cases

- An entry spanning past midnight is out of scope for v1; end must be after
  start on the same calendar day.
- Empty month export produces a CSV containing only the header line.
- Duplicate entries (same day/start/end/label) on import are added as-is; the
  app does not deduplicate.
- A label containing a comma would break the fixed CSV columns; labels are
  restricted to comma-free text.
- Times are stored and displayed in the device's local interpretation; no time
  zone conversion is performed.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Users MUST be able to create a time entry consisting of a day, a
  start time, an end time, and a text label.
- **FR-002**: The app MUST display entries grouped by day, ordered by start time
  within each day and by most-recent day first.
- **FR-003**: Users MUST be able to edit the start time, end time, and label of
  an existing entry.
- **FR-004**: Users MUST be able to delete an existing entry.
- **FR-005**: The app MUST reject any entry or edit where the end time is not
  strictly after the start time, with a user-visible message.
- **FR-006**: The app MUST offer a set of common preset labels (at least
  "Present" and "Home office") while allowing free-text labels.
- **FR-007**: The app MUST persist entries locally so they survive app restart.
- **FR-008**: The app MUST export all entries of a selected month as CSV text
  with header `Day,Start,End,Type` and rows `dd.MM.yyyy,HH:mm,HH:mm,Type`.
- **FR-009**: The export MUST be shareable via the platform share mechanism on
  mobile and savable to a file on desktop.
- **FR-010**: The app MUST import entries from CSV text in the same fixed
  format, reporting any rows it could not parse.
- **FR-011**: Export then import of the same month MUST reproduce the original
  entries exactly (lossless round-trip).
- **FR-012**: Users MUST be able to select which month to view, export, and
  import.

### Key Entities *(include if feature involves data)*

- **TimeEntry**: One tracked span. Attributes: stable id, day (calendar date),
  start time (hour/minute), end time (hour/minute), label (text). Invariant:
  end strictly after start.
- **Month**: A year + month used to scope listing, export, and import.
- **Label**: Text describing the entry type; presets provided, free text
  allowed; must not contain commas.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can add a new time entry in under 20 seconds from app open.
- **SC-002**: 100% of entries exported and then re-imported match the originals
  field-for-field.
- **SC-003**: Exported CSV byte-for-byte matches the documented format for a
  known set of entries (verified by automated test).
- **SC-004**: Editing an entry's time or label is reflected in the list with no
  app restart and no data loss.
- **SC-005**: The app builds and all shared logic tests pass on Android, iOS,
  and Desktop targets.

## Assumptions

- Single user, single device; no multi-user, sync, or accounts in v1.
- Entries do not span midnight; each entry is within one calendar day.
- Local device time is authoritative; no time zone math.
- Labels are short comma-free strings; presets cover the common cases.
- Persistence can be a simple local store (file/preferences); a full database is
  not required for the expected data volume (hundreds of entries per month).
- "Share per month" means the unit of export/import is one month at a time.
