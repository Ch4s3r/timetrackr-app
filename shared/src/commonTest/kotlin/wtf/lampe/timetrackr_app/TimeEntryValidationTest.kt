package wtf.lampe.timetrackr_app

import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryResult
import wtf.lampe.timetrackr_app.model.EntryTime
import wtf.lampe.timetrackr_app.model.EntryValidationError
import wtf.lampe.timetrackr_app.model.TimeEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class TimeEntryValidationTest {

    private val day = EntryDate(2026, 5, 20)

    private fun entry(id: String, sh: Int, sm: Int, eh: Int, em: Int) =
        TimeEntry(id, day, EntryTime(sh, sm), EntryTime(eh, em), "Present")

    @Test
    fun accepting_a_valid_entry() {
        val result = TimeEntry.create("1", day, EntryTime(9, 0), EntryTime(10, 0), "Home office")
        assertTrue(result is EntryResult.Success)
        assertEquals("Home office", result.entry.label)
    }

    @Test
    fun rejecting_an_entry_whose_end_is_before_its_start() {
        val result = TimeEntry.create("1", day, EntryTime(10, 0), EntryTime(9, 0), "Present")
        assertTrue(result is EntryResult.Failure)
        assertEquals(EntryValidationError.EndNotAfterStart, result.error)
    }

    @Test
    fun rejecting_an_entry_whose_end_equals_its_start() {
        val result = TimeEntry.create("1", day, EntryTime(9, 0), EntryTime(9, 0), "Present")
        assertTrue(result is EntryResult.Failure)
        assertEquals(EntryValidationError.EndNotAfterStart, result.error)
    }

    @Test
    fun rejecting_a_label_containing_a_comma() {
        val result = TimeEntry.create("1", day, EntryTime(9, 0), EntryTime(10, 0), "Present, remote")
        assertTrue(result is EntryResult.Failure)
        assertEquals(EntryValidationError.LabelContainsComma, result.error)
    }

    @Test
    fun rejecting_a_blank_label() {
        val result = TimeEntry.create("1", day, EntryTime(9, 0), EntryTime(10, 0), "   ")
        assertTrue(result is EntryResult.Failure)
        assertEquals(EntryValidationError.BlankLabel, result.error)
    }

    @Test
    fun two_entries_sharing_a_minute_overlap() {
        assertTrue(TimeEntry.overlaps(entry("a", 9, 0, 11, 0), entry("b", 10, 0, 12, 0)))
    }

    @Test
    fun an_entry_fully_inside_another_overlaps() {
        assertTrue(TimeEntry.overlaps(entry("a", 9, 0, 17, 0), entry("b", 11, 0, 12, 0)))
    }

    @Test
    fun back_to_back_entries_touching_at_the_boundary_do_not_overlap() {
        assertFalse(TimeEntry.overlaps(entry("a", 9, 0, 10, 0), entry("b", 10, 0, 11, 0)))
    }

    @Test
    fun entries_on_different_days_never_overlap() {
        val sameTimeNextDay = TimeEntry("b", EntryDate(2026, 5, 21), EntryTime(9, 0), EntryTime(11, 0), "Present")
        assertFalse(TimeEntry.overlaps(entry("a", 9, 0, 11, 0), sameTimeNextDay))
    }

    @Test
    fun firstOverlap_ignores_the_candidate_itself_by_id() {
        val existing = listOf(entry("a", 9, 0, 11, 0))
        assertNull(TimeEntry.firstOverlap(entry("a", 9, 0, 11, 0), existing))
    }

    @Test
    fun firstOverlap_returns_the_clashing_entry() {
        val clash = entry("a", 9, 0, 11, 0)
        val found = TimeEntry.firstOverlap(entry("b", 10, 0, 12, 0), listOf(clash))
        assertSame(clash, found)
    }
}
