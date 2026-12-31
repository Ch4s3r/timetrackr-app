# Feature Specification: Daily Goal Progress Bar

**Feature Branch**: `003-daily-goal-bar`

**Created**: 2026-06-01

**Status**: Draft

**Input**: "progress bar of working time done today; max 8:12 if a single entry, 7:42 if multiple entries; replaces 'Total today'; show current and end; visually pleasing."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - See daily progress toward the work goal (Priority: P1)

On the tracking screen, instead of a plain total, the user sees a progress bar
of how much working time is logged today versus the daily goal, with the current
amount and the goal end value shown.

**Independent Test**: With known today entries, the bar fill = total/goal and the
labels show current total and the goal.

**Acceptance Scenarios**:

1. **Given** exactly one entry today, **When** viewing the bar, **Then** the goal
   (end) is `8:12` and the fill = total ÷ 492 minutes.
2. **Given** two or more entries today, **When** viewing the bar, **Then** the
   goal is `7:42` and the fill = total ÷ 462 minutes.
3. **Given** total ≥ goal, **When** viewing the bar, **Then** the bar is full
   (clamped to 100%).
4. **Given** no entries today, **When** viewing the screen, **Then** no bar is
   shown.

### Edge Cases

- Total exceeding the goal clamps the bar at 100% (current label may still show
  the real total).

## Requirements *(mandatory)*

- **FR-001**: The tracking screen MUST show a progress bar of today's total
  worked time toward a daily goal, replacing the previous "Total today" row.
- **FR-002**: The goal MUST be `8:12` (492 min) when exactly one entry exists
  today and `7:42` (462 min) when two or more exist.
- **FR-003**: The bar fill MUST equal total ÷ goal, clamped to [0, 1].
- **FR-004**: The bar MUST display the current total and the goal end value.

## Success Criteria *(mandatory)*

- **SC-001**: Goal switches between 8:12 and 7:42 based on entry count.
- **SC-002**: Fill fraction is correct and never exceeds 100%.

## Assumptions

- "Working time" = sum of today's completed entry durations (running entry
  excluded until stopped), reusing the existing daily total.
- Goal values are fixed constants for v1.
