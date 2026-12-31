# Implementation Plan: Calendar Data View

**Branch**: `004-calendar-data-view` | **Date**: 2026-06-01 | **Spec**: [spec.md](./spec.md)

## Summary

Replace the Data tab's flat list with a month calendar grid that marks days
having entries. Tapping a day opens a bottom sheet listing that day's entries;
tapping an entry reuses the existing `EntryEditorSheet`. Month nav + Import/
Export stay.

## Constitution Check

- KMP-First: PASS — weekday math in `model/EntryDate`, UI in commonMain.
- Compose Multiplatform UI: PASS — Material3 grid of Boxes.
- Test-Per-Use-Case: PASS — `EntryDate.dayOfWeek` tested.
- Centralized Deps / Offline: PASS — no new libs.

## Design

- **model/EntryDate.dayOfWeek()**: 1=Mon..7=Sun (Zeller's congruence). Tested.
- **ui/CalendarView**: weekday header (Mon..Sun) + week rows; each cell shows the
  day number, tinted/dotted when the date has entries, ringed for today.
- **ui/DataScreen**: month header nav, `CalendarView`, Import(left)/Export(right)
  at the bottom. A tapped day sets local `selectedDate`; a `DayEntriesSheet`
  (ModalBottomSheet) lists that day's entries (rows call `viewModel.openEditEntry`).
- Data source: `state.monthDays` (date → entries) gives both the marker set and
  per-day entries.

## Structure Decision

Shared-only; extends feature 002/003 Data tab. Editor reused as-is.
