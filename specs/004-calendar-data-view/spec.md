# Feature Specification: Calendar Data View

**Feature Branch**: `004-calendar-data-view`

**Created**: 2026-06-01

**Status**: Draft

**Input**: "make the export/data view a calendar where you see at a glance which dates have entries; click a date to open an edit menu listing that date's entries, editable like on the track screen."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - See which days have entries at a glance (Priority: P1)

The Data tab shows the selected month as a calendar grid. Days that have time
entries are visually marked; empty days are plain.

**Acceptance Scenarios**:

1. **Given** a month with entries on some days, **When** viewing the calendar,
   **Then** those days are marked and days without entries are not.
2. **Given** the calendar, **When** the user changes month, **Then** the grid and
   markers update for that month.

### User Story 2 - Edit a day's entries from the calendar (Priority: P1)

Tapping a day opens that day's entries; tapping an entry opens the same editor
used on the track screen.

**Acceptance Scenarios**:

1. **Given** a day with entries, **When** the user taps it, **Then** that day's
   entries are listed.
2. **Given** the day's entry list, **When** the user taps an entry, **Then** the
   editor opens for it; saving updates the entry.

### Edge Cases

- Tapping a day with no entries shows an empty state for that day.
- The calendar lays out weeks Monday-first with correct leading offset.

## Requirements *(mandatory)*

- **FR-001**: The Data tab MUST render the selected month as a weekday-aligned
  calendar grid.
- **FR-002**: Days with at least one entry MUST be visually distinguished from
  empty days.
- **FR-003**: Tapping a day MUST open that day's entries.
- **FR-004**: Tapping an entry MUST open the existing entry editor.
- **FR-005**: Month navigation MUST update the grid and markers.
- **FR-006**: Import/Export MUST remain available on the Data tab.

## Success Criteria *(mandatory)*

- **SC-001**: Days with entries are distinguishable from empty days at a glance.
- **SC-002**: Calendar weekday alignment is correct for any month.

## Assumptions

- Reuses the existing month selection, entry grouping, and editor.
- "Edit menu like on the first screen" = the existing `EntryEditorSheet`.
