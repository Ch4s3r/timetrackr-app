package wtf.lampe.timetrackr_app

import wtf.lampe.timetrackr_app.data.InMemoryTimeEntryRepository
import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryTime
import wtf.lampe.timetrackr_app.model.TimeEntry
import wtf.lampe.timetrackr_app.ui.EntryGrouping
import wtf.lampe.timetrackr_app.model.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TimeEntryRepositoryTest {

    private val may = YearMonth(2026, 5)

    private fun entry(id: String, day: Int, sh: Int, sm: Int, eh: Int, em: Int, label: String = "Present") =
        TimeEntry(id, EntryDate(2026, 5, day), EntryTime(sh, sm), EntryTime(eh, em), label)

    @Test
    fun adding_an_entry_lists_it_under_its_day() {
        val repo = InMemoryTimeEntryRepository()
        repo.add(entry("a", 20, 9, 0, 10, 0))
        val sections = EntryGrouping.forMonth(repo.entries.value, may)
        assertEquals(1, sections.size)
        assertEquals(EntryDate(2026, 5, 20), sections.first().date)
    }

    @Test
    fun entries_within_a_day_are_ordered_by_start_time() {
        val repo = InMemoryTimeEntryRepository()
        repo.add(entry("late", 20, 11, 0, 11, 30))
        repo.add(entry("early", 20, 9, 0, 10, 0))
        val day = EntryGrouping.forMonth(repo.entries.value, may).single()
        assertEquals(listOf("early", "late"), day.entries.map { it.id })
    }

    @Test
    fun editing_an_entry_updates_its_time_and_label() {
        val repo = InMemoryTimeEntryRepository(listOf(entry("a", 20, 11, 0, 11, 30)))
        repo.update(entry("a", 20, 11, 0, 12, 0, label = "Home office"))
        val updated = repo.entries.value.single()
        assertEquals(EntryTime(12, 0), updated.end)
        assertEquals("Home office", updated.label)
    }

    @Test
    fun adding_an_identical_entry_is_rejected_as_duplicate() {
        val repo = InMemoryTimeEntryRepository()
        repo.add(entry("a", 20, 9, 0, 10, 0, label = "Present"))
        repo.add(entry("b", 20, 9, 0, 10, 0, label = "Present"))
        assertEquals(1, repo.entries.value.size)
    }

    @Test
    fun adding_an_entry_that_overlaps_an_existing_one_is_rejected() {
        val repo = InMemoryTimeEntryRepository()
        repo.add(entry("a", 20, 9, 0, 11, 0))
        repo.add(entry("b", 20, 10, 0, 12, 0))
        assertEquals(1, repo.entries.value.size)
        assertEquals("a", repo.entries.value.single().id)
    }

    @Test
    fun adding_a_back_to_back_entry_touching_the_boundary_is_allowed() {
        val repo = InMemoryTimeEntryRepository()
        repo.add(entry("a", 20, 9, 0, 10, 0))
        repo.add(entry("b", 20, 10, 0, 11, 0))
        assertEquals(2, repo.entries.value.size)
    }

    @Test
    fun importing_a_batch_skips_entries_overlapping_already_accepted_ones() {
        val repo = InMemoryTimeEntryRepository()
        repo.addAll(
            listOf(
                entry("a", 20, 9, 0, 11, 0),
                entry("b", 20, 10, 30, 12, 0),
                entry("c", 20, 13, 0, 14, 0),
            ),
        )
        assertEquals(listOf("a", "c"), repo.entries.value.map { it.id })
    }

    @Test
    fun deleting_an_entry_removes_it() {
        val repo = InMemoryTimeEntryRepository(listOf(entry("a", 20, 9, 0, 10, 0)))
        repo.delete("a")
        assertTrue(repo.entries.value.isEmpty())
    }
}
