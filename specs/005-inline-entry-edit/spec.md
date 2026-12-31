# Feature Specification: Inline Entry Edit

**Feature Branch**: `005-inline-entry-edit`

**Created**: 2026-06-03

**Status**: Draft

**Input**: User description: "Direct inline editing of time entries: tapping an entry's start time, end time, or label opens the matching picker directly (time picker for start/end, type selector for label) and saves the change immediately, instead of opening a combined edit dialog/sheet. End must remain after start; labels can't contain commas. Applies to both the Track screen list and the Data screen day sheet."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Change a time directly (Priority: P1)

A user looking at a logged entry wants to fix its start or end time. They tap the
start time or the end time on the entry row and the time picker for exactly that
field opens immediately. After confirming, the entry is updated right away with no
intermediate edit form.

**Why this priority**: Correcting times is the most common edit and the core of
the feature. Without it there is no value.

**Independent Test**: Tap the start time on an entry, pick a new time, confirm,
and observe the entry's start change while end and label stay the same. Repeat for
end time.

**Acceptance Scenarios**:

1. **Given** an entry showing 09:00–10:00, **When** the user taps the start time and picks 08:30 and confirms, **Then** the entry shows 08:30–10:00 and the label is unchanged.
2. **Given** an entry showing 09:00–10:00, **When** the user taps the end time and picks 11:15 and confirms, **Then** the entry shows 09:00–11:15.
3. **Given** the time picker is open, **When** the user cancels, **Then** the entry is unchanged.

---

### User Story 2 - Change the type directly (Priority: P2)

A user wants to reclassify an entry. They tap the entry's label and a type selector
opens directly. Choosing a type applies it immediately.

**Why this priority**: Re-labelling is common but secondary to fixing times.

**Independent Test**: Tap an entry's label, select a different type, and observe
the label change while start and end stay the same.

**Acceptance Scenarios**:

1. **Given** an entry labelled "Present", **When** the user taps the label and selects "Home office", **Then** the entry shows the new label and its times are unchanged.
2. **Given** the type selector is open, **When** the user cancels, **Then** the label is unchanged.

---

### User Story 3 - Edit from both screens (Priority: P3)

The same direct-edit behaviour is available wherever an entry row appears: the
Track screen's today list and the Data screen's day sheet.

**Why this priority**: Consistency across screens; the underlying behaviour is the
same as P1/P2.

**Independent Test**: Open the Data screen day sheet for a day with entries and
confirm tapping start/end/label behaves the same as on the Track screen.

**Acceptance Scenarios**:

1. **Given** the Data screen day sheet is open, **When** the user taps an entry's start time and confirms a new time, **Then** the entry updates in place.

---

### Edge Cases

- When a chosen end time is not after the start time, the change is rejected, the entry stays unchanged, and the user is told why.
- When a chosen start time is not before the end time, the change is rejected the same way.
- Labels containing a comma are rejected (consistent with existing entry rules); preset types never contain commas, so the selector cannot produce one.
- Tapping a region while a running (in-progress) entry is shown does not apply, since running entries are not editable rows.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Users MUST be able to tap an entry's start time to open a time picker pre-set to that entry's current start.
- **FR-002**: Users MUST be able to tap an entry's end time to open a time picker pre-set to that entry's current end.
- **FR-003**: Users MUST be able to tap an entry's label to open a type selector showing the available types with the current one indicated.
- **FR-004**: Confirming a picker MUST apply the change to only the tapped field and persist it immediately, without a separate save step.
- **FR-005**: Cancelling or dismissing a picker MUST leave the entry unchanged.
- **FR-006**: The system MUST reject a change that would make end not strictly after start, leave the entry unchanged, and surface a clear message.
- **FR-007**: The system MUST reject a label containing a comma and leave the entry unchanged.
- **FR-008**: The direct-edit behaviour MUST be available on both the Track screen entry list and the Data screen day sheet.
- **FR-009**: The system MUST no longer require the combined edit dialog/sheet for editing an existing entry's start, end, or type.

### Key Entities *(include if feature involves data)*

- **Time Entry**: A logged span with a date, start time, end time, and type/label. This feature edits start, end, and label of an existing entry in place.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A user can change an entry's start, end, or type in two taps (tap field, confirm) with no intermediate form.
- **SC-002**: 100% of invalid edits (end not after start) leave the entry unchanged and produce a visible message.
- **SC-003**: The same edit interactions are available and behave identically on both the Track list and the Data day sheet.
- **SC-004**: Editing an existing entry no longer opens the multi-field edit sheet.

## Assumptions

- Adding a brand-new entry may still use the existing multi-field form; this feature only changes editing of existing entries.
- The set of selectable types is the existing preset list, none of which contain commas.
- Validation rules (end after start, no comma in label) are the project's existing entry rules and are reused unchanged.
- Validation failures are surfaced via the app's existing transient message mechanism.
