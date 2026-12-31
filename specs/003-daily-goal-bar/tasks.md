# Tasks: Daily Goal Progress Bar

- [ ] T001 Create `model/WorkGoal.kt` — goal constants, `goalMinutes`, `fraction`, `formatGoal`.
- [ ] T002 Test `WorkGoalTest.kt` — goal 8:12 single / 7:42 multiple, fraction correct, clamped at 1, format `H:MM`.
- [ ] T003 Replace "Total today" footer in `ui/TimetrackerScreen` with `DailyGoalBar` (current + goal labels + LinearProgressIndicator), keep Combine.
- [ ] T004 Build + launch Android to verify; run `./gradlew :shared:jvmTest`.
