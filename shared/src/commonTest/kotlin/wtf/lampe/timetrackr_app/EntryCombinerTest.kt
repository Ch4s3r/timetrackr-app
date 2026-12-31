package wtf.lampe.timetrackr_app

import wtf.lampe.timetrackr_app.data.InMemoryTimeEntryRepository
import wtf.lampe.timetrackr_app.model.EntryCombiner
import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryTime
import wtf.lampe.timetrackr_app.model.TimeEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class EntryCombinerTest {

    private val day = EntryDate(2026, 6, 1)

    private fun entry(id: String, sh: Int, sm: Int, eh: Int, em: Int, label: String = "Present") =
        TimeEntry(id, day, EntryTime(sh, sm), EntryTime(eh, em), label)

    private fun durationMinutes(e: TimeEntry) = e.end.minutesOfDay - e.start.minutesOfDay

    @Test
    fun combining_sums_the_durations_of_all_entries() {
        val entries = listOf(
            entry("a", 9, 0, 10, 0),   // 60
            entry("b", 11, 0, 11, 30), // 30
            entry("c", 13, 0, 15, 15), // 135
        )
        val combined = EntryCombiner.combine(entries, "x")!!
        assertEquals(60 + 30 + 135, durationMinutes(combined))
    }

    @Test
    fun combined_entry_starts_at_the_earliest_start() {
        val entries = listOf(
            entry("late", 13, 0, 14, 0),
            entry("early", 8, 30, 9, 0),
            entry("mid", 10, 0, 10, 30),
        )
        val combined = EntryCombiner.combine(entries, "x")!!
        assertEquals(EntryTime(8, 30), combined.start)
    }

    @Test
    fun combined_entry_uses_the_label_of_the_chronologically_first_entry() {
        val entries = listOf(
            entry("late", 13, 0, 14, 0, label = "Training"),
            entry("early", 8, 0, 9, 0, label = "Home office"),
            entry("mid", 10, 0, 11, 0, label = "Vacation"),
        )
        val combined = EntryCombiner.combine(entries, "x")!!
        assertEquals("Home office", combined.label)
    }

    @Test
    fun combined_end_equals_start_plus_total_duration() {
        val entries = listOf(
            entry("a", 9, 0, 10, 0),   // 60
            entry("b", 14, 0, 14, 45), // 45
        )
        val combined = EntryCombiner.combine(entries, "x")!!
        // start 09:00 + 105 minutes = 10:45
        assertEquals(EntryTime(10, 45), combined.end)
    }

    @Test
    fun combining_is_independent_of_input_order() {
        val a = entry("a", 9, 0, 10, 0, label = "Present")
        val b = entry("b", 11, 0, 12, 0, label = "Training")
        val forward = EntryCombiner.combine(listOf(a, b), "x")!!
        val reversed = EntryCombiner.combine(listOf(b, a), "y")!!
        assertEquals(forward.start, reversed.start)
        assertEquals(forward.end, reversed.end)
        assertEquals(forward.label, reversed.label)
    }

    @Test
    fun combining_a_single_entry_keeps_its_duration() {
        val combined = EntryCombiner.combine(listOf(entry("a", 9, 0, 10, 30)), "x")!!
        assertEquals(90, durationMinutes(combined))
        assertEquals(EntryTime(9, 0), combined.start)
        assertEquals(EntryTime(10, 30), combined.end)
    }

    @Test
    fun combining_an_empty_list_returns_null() {
        assertNull(EntryCombiner.combine(emptyList(), "x"))
    }

    @Test
    fun combined_end_is_clamped_to_end_of_day_on_overflow() {
        val entries = listOf(
            entry("a", 22, 0, 23, 0),  // 60
            entry("b", 8, 0, 18, 0),   // 600 -> total 660 from start 08:00 = 19:00, fits
            entry("c", 7, 0, 7, 30),   // start earliest 07:00, total 690 -> 18:30
        )
        val combined = EntryCombiner.combine(entries, "x")!!
        // earliest start 07:00 (420) + 690 = 1110 = 18:30, within day
        assertEquals(EntryTime(18, 30), combined.end)
    }

    @Test
    fun combined_end_clamps_when_sum_exceeds_midnight() {
        val entries = listOf(
            entry("a", 6, 0, 18, 0),   // 720
            entry("b", 19, 0, 23, 0),  // 240 -> total 960 from 06:00 = 22:00
            entry("c", 5, 0, 13, 0),   // 480 -> total 1440 from 05:00 = overflow
        )
        val combined = EntryCombiner.combine(entries, "x")!!
        assertEquals(EntryTime(23, 59), combined.end)
    }

    @Test
    fun overlapping_entries_sum_their_full_durations_without_deduplicating_the_overlap() {
        val entries = listOf(
            entry("a", 9, 0, 11, 0),  // 120
            entry("b", 10, 0, 12, 0), // 120, overlaps a by 60
        )
        val combined = EntryCombiner.combine(entries, "x")!!
        assertEquals(240, durationMinutes(combined))
        assertEquals(EntryTime(9, 0), combined.start)
        assertEquals(EntryTime(13, 0), combined.end)
    }

    @Test
    fun entries_with_equal_starts_pick_label_deterministically_regardless_of_input_order() {
        val present = entry("p", 9, 0, 10, 0, label = "Present")
        val training = entry("t", 9, 0, 11, 0, label = "Training")
        val forward = EntryCombiner.combine(listOf(present, training), "x")!!
        val reversed = EntryCombiner.combine(listOf(training, present), "y")!!
        assertEquals(forward.label, reversed.label)
    }

    @Test
    fun a_sum_landing_exactly_at_end_of_day_is_not_clamped() {
        // start 07:59 (479) + 960 = 1439 = 23:59 exactly
        val combined = EntryCombiner.combine(listOf(entry("a", 7, 59, 23, 59)), "x")!!
        assertEquals(EntryTime(23, 59), combined.end)
        assertEquals(960, durationMinutes(combined))
    }

    @Test
    fun clamping_loses_the_minutes_that_run_past_end_of_day() {
        val entries = listOf(
            entry("a", 6, 0, 18, 0), // 720
            entry("b", 5, 0, 13, 0), // 480 -> total 1200 from 05:00 = 25:00 overflow
        )
        val combined = EntryCombiner.combine(entries, "x")!!
        assertEquals(EntryTime(23, 59), combined.end)
        assertEquals(1200, EntryCombiner.totalMinutes(entries))
        assertEquals(1139, durationMinutes(combined)) // 05:00 -> 23:59, clamp dropped 61 minutes
    }

    @Test
    fun combining_starting_at_midnight_keeps_the_full_duration() {
        val combined = EntryCombiner.combine(listOf(entry("a", 0, 0, 1, 30)), "x")!!
        assertEquals(EntryTime(0, 0), combined.start)
        assertEquals(90, durationMinutes(combined))
    }

    @Test
    fun combining_entries_spanning_more_than_one_date_returns_null() {
        val entries = listOf(
            entry("a", 9, 0, 10, 0),
            TimeEntry("b", EntryDate(2026, 6, 2), EntryTime(9, 0), EntryTime(10, 0), "Present"),
        )
        assertNull(EntryCombiner.combine(entries, "x"))
    }

    @Test
    fun repository_replaceForDate_collapses_only_that_day() {
        val otherDay = EntryDate(2026, 5, 31)
        val repo = InMemoryTimeEntryRepository(
            listOf(
                entry("a", 9, 0, 10, 0),
                entry("b", 11, 0, 12, 0),
                TimeEntry("other", otherDay, EntryTime(9, 0), EntryTime(17, 0), "Present"),
            ),
        )
        val todays = repo.entries.value.filter { it.date == day }
        val combined = EntryCombiner.combine(todays, "combined")!!
        repo.replaceForDate(day, combined)

        val result = repo.entries.value
        assertEquals(1, result.count { it.date == day })
        assertEquals(120, result.first { it.date == day }.let { it.end.minutesOfDay - it.start.minutesOfDay })
        assertEquals(1, result.count { it.date == otherDay })
    }
}
