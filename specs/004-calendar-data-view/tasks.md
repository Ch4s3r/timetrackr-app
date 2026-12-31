# Tasks: Calendar Data View

- [ ] T001 Add `EntryDate.dayOfWeek()` (1=Mon..7=Sun) via Zeller's congruence.
- [ ] T002 Test `EntryDateWeekdayTest.kt` — known dates map to correct weekdays.
- [ ] T003 Build `CalendarView` composable — weekday header + week rows, mark days with entries, ring today.
- [ ] T004 Rework `DataScreen` — month nav + CalendarView + Import(left)/Export(right) at bottom; tap day → `DayEntriesSheet`.
- [ ] T005 `DayEntriesSheet` lists the tapped day's entries; row tap → `viewModel.openEditEntry`.
- [ ] T006 Build + launch Android; run `./gradlew :shared:jvmTest`.
