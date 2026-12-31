# Implementation Plan: Quick Start/Stop Tracking

**Branch**: `002-quick-start-stop` | **Date**: 2026-06-01 | **Spec**: [spec.md](./spec.md)

## Summary

Add a running-entry concept and a one-tap start/stop control, restrict the
tracking screen to today, and split the app into two tabs (Track, Data) for
import/export. All logic and UI stay in `:shared/commonMain`; one new platform
seam (`nowMillis`) plus a `nowTime()` are added for wall-clock reads.

## Technical Context

Reuses feature 001 stack: Kotlin 2.3.21, Compose Multiplatform 1.11.0, Material3,
lifecycle ViewModel. No new third-party libraries.

## Constitution Check

| Principle | Status |
|-----------|--------|
| I. KMP-First, Shared-Only | PASS — only `nowTime()`/`nowMillis()` seams added |
| II. Compose Multiplatform UI | PASS — Material3 NavigationBar |
| III. Test-Per-Use-Case | PASS — running start/stop + today-filter tests |
| IV. Centralized Dependencies | PASS — no new libs |
| V. Offline-First, Local Data | PASS — running entry persisted locally |

## Design

- **model/RunningEntry.kt**: `date`, `start` (EntryTime), `label`, `startMillis`.
- **TimeEntryRepository**: add `running: StateFlow<RunningEntry?>`,
  `startRunning(...)`, `stopRunning(endDate, endTime)`; InMemory + Persistent.
- **Persistence**: `PersistentTimeEntryRepository` serializes an optional
  `#RUNNING:dd.MM.yyyy,HH:mm,millis,label` line before the CSV; parses it on load.
  `CsvCodec` is unchanged.
- **platform/Clock.kt**: `expect fun nowTime(): EntryTime`, `expect fun nowMillis(): Long`
  (actuals in jvm/android/ios). `today()` already exists.
- **ui/TimetrackerViewModel**: `start(label)`, `stop()`, expose `running` +
  today's sections; a 1s tick drives elapsed display.
- **ui**: `TrackScreen` (start/stop hero + today list), `DataScreen`
  (month nav + Export/Import), `TimetrackerScreen` hosts a `NavigationBar`.

## Structure Decision

Shared-only; extends feature 001 files. Plan reference:
`specs/002-quick-start-stop/plan.md`.
