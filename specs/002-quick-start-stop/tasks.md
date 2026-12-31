# Tasks: Quick Start/Stop Tracking

## Phase 1: Foundational

- [X] T001 Create `model/RunningEntry.kt` (date, start, label, startMillis).
- [X] T002 Add `platform/Clock.kt` — `expect fun nowTime(): EntryTime`, `expect fun nowMillis(): Long`; actuals in jvmMain/androidMain/iosMain.

## Phase 2: US1 — One-tap start/stop

- [X] T003 [US1] Extend `TimeEntryRepository` + `InMemoryTimeEntryRepository` with `running` StateFlow, `startRunning`, `stopRunning`.
- [X] T004 [US1] Update `PersistentTimeEntryRepository` to persist/restore the running entry (`#RUNNING:` line) alongside the CSV.
- [X] T005 [US1] Add `start(label)`, `stop()`, and a 1s elapsed tick to `TimetrackerViewModel`; clamp end-after-start on stop.
- [X] T006 [US1] Test `RunningEntryTest.kt` — "starting creates an ongoing entry", "stopping records a completed entry ending after start".

## Phase 3: US2 — Today-only view

- [X] T007 [US2] Add `todaySection`/running to `UiState`; `TrackScreen` shows start/stop hero + today's entries only.
- [X] T008 [US2] Test "track screen lists only today's entries" via grouping helper.

## Phase 4: US3 — Data tab

- [X] T009 [US3] Create `DataScreen` (month nav + Export + Import); move those out of the track screen.
- [X] T010 [US3] Add Material3 `NavigationBar` to `TimetrackerScreen` switching Track/Data.

## Phase 5: Polish

- [X] T011 Run `./gradlew :shared:jvmTest`; build + launch Android to verify.
- [X] T012 Update README + CLAUDE plan pointer.
