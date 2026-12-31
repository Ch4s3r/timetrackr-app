# Implementation Plan: Daily Goal Progress Bar

**Branch**: `003-daily-goal-bar` | **Date**: 2026-06-01 | **Spec**: [spec.md](./spec.md)

## Summary

Replace the "Total today" footer with a Material3 progress bar showing today's
total worked minutes versus a daily goal (8:12 for one entry, 7:42 for several).
Goal + fraction live in a pure, tested object; the bar is a Compose component.

## Constitution Check

- KMP-First: PASS — pure logic in `model/WorkGoal`, UI in commonMain.
- Compose Multiplatform UI: PASS — `LinearProgressIndicator`.
- Test-Per-Use-Case: PASS — `WorkGoalTest` covers goal selection + fraction.
- Centralized Dependencies / Offline: PASS — no new libs.

## Design

- **model/WorkGoal.kt**: `SINGLE_ENTRY_MINUTES = 492`, `MULTI_ENTRY_MINUTES = 462`;
  `goalMinutes(entryCount)`, `fraction(totalMinutes, entryCount)` (clamped 0..1),
  `formatGoal(minutes)` → `H:MM`.
- **ui/TimetrackerScreen**: replace the Total row with `DailyGoalBar` — a label
  row (current total left, goal right) + `LinearProgressIndicator(progress)`,
  shown only when today has entries. Keep the Combine action.

## Structure Decision

Shared-only; extends feature 002's track screen footer.
