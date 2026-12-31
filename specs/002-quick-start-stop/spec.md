# Feature Specification: Quick Start/Stop Tracking

**Feature Branch**: `002-quick-start-stop`

**Created**: 2026-06-01

**Status**: Draft

**Input**: "single click to start and stop a time entry, display it even while ongoing, only display the current day, move import/export to its own tab."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - One-tap start/stop (Priority: P1)

A user taps a single button to begin tracking; the running entry is shown with a
live elapsed time. Tapping again stops it and records a completed entry.

**Independent Test**: Tap Start → an ongoing entry appears with elapsed time
counting up. Tap Stop → it becomes a finished entry (start–end) in today's list.

**Acceptance Scenarios**:

1. **Given** nothing is running, **When** the user taps Start, **Then** a running
   entry begins at the current time and is shown as ongoing with live elapsed time.
2. **Given** an entry is running, **When** the user taps Stop, **Then** the entry
   is finished with end = current time and listed under today.
3. **Given** an entry is running, **When** the app is reopened, **Then** the
   running entry is still shown as ongoing.

### User Story 2 - Today-only view (Priority: P1)

The main screen shows only the current day's entries plus the running entry.

**Independent Test**: Entries from other days do not appear on the main screen;
only today's do.

**Acceptance Scenarios**:

1. **Given** entries on several days, **When** viewing the main screen, **Then**
   only today's entries (and any running one) are listed.

### User Story 3 - Import/Export on its own tab (Priority: P2)

CSV import/export lives on a separate tab, leaving the tracking screen focused.

**Independent Test**: A bottom navigation switches between the tracking screen
and a data screen that holds month selection + Import + Export.

**Acceptance Scenarios**:

1. **Given** the app, **When** the user opens the Data tab, **Then** month
   selection, Export, and Import are available there (not on the tracking tab).

### Edge Cases

- A running entry stopped after midnight (end before start same day) is clamped
  so end is after start.
- Only one entry runs at a time; Start is hidden/disabled while one runs.

## Requirements *(mandatory)*

- **FR-001**: Users MUST start tracking with a single tap; a running entry is
  created at the current date/time with a chosen label.
- **FR-002**: Users MUST stop the running entry with a single tap; it is recorded
  as a completed entry ending at the current time.
- **FR-003**: The running entry MUST be displayed while ongoing with a live,
  increasing elapsed time.
- **FR-004**: The running entry MUST survive app restart.
- **FR-005**: The tracking screen MUST show only the current day's entries.
- **FR-006**: Import and Export MUST be on a dedicated tab, separate from
  tracking.
- **FR-007**: At most one entry runs at a time.

## Success Criteria *(mandatory)*

- **SC-001**: Starting and stopping each take exactly one tap.
- **SC-002**: A running entry's elapsed time updates at least once per second.
- **SC-003**: Only today's entries appear on the tracking screen.
- **SC-004**: Export/Import are reachable only from the Data tab.

## Assumptions

- Single device/user (carried from feature 001).
- Quick-start uses a selectable preset label (default first preset).
- The CSV format and month export/import behavior are unchanged from feature 001;
  running entries are excluded from export until stopped.
