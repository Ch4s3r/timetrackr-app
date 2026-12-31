package wtf.lampe.timetrackr_app

import wtf.lampe.timetrackr_app.data.InMemoryTimeEntryRepository
import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryTime
import wtf.lampe.timetrackr_app.model.TimeEntry
import wtf.lampe.timetrackr_app.model.YearMonth
import wtf.lampe.timetrackr_app.ui.TimetrackerViewModel
import kotlin.test.Test
import kotlin.test.assertEquals

class DirectEntryEditTest {

    private fun entry() =
        TimeEntry("a", EntryDate(2026, 5, 20), EntryTime(9, 0), EntryTime(10, 0), "Present")

    private fun viewModel(repo: InMemoryTimeEntryRepository) =
        TimetrackerViewModel(repo, YearMonth(2026, 5))

    @Test
    fun tapping_start_time_changes_only_the_start() {
        val repo = InMemoryTimeEntryRepository(listOf(entry()))
        viewModel(repo).updateEntryStart(entry(), EntryTime(8, 30))
        val updated = repo.entries.value.single()
        assertEquals(EntryTime(8, 30), updated.start)
        assertEquals(EntryTime(10, 0), updated.end)
        assertEquals("Present", updated.label)
    }

    @Test
    fun tapping_end_time_changes_only_the_end() {
        val repo = InMemoryTimeEntryRepository(listOf(entry()))
        viewModel(repo).updateEntryEnd(entry(), EntryTime(11, 15))
        val updated = repo.entries.value.single()
        assertEquals(EntryTime(9, 0), updated.start)
        assertEquals(EntryTime(11, 15), updated.end)
    }

    @Test
    fun tapping_label_changes_only_the_label() {
        val repo = InMemoryTimeEntryRepository(listOf(entry()))
        viewModel(repo).updateEntryLabel(entry(), "Home office")
        val updated = repo.entries.value.single()
        assertEquals("Home office", updated.label)
        assertEquals(EntryTime(9, 0), updated.start)
    }

    @Test
    fun an_invalid_end_before_start_leaves_the_entry_unchanged() {
        val repo = InMemoryTimeEntryRepository(listOf(entry()))
        viewModel(repo).updateEntryEnd(entry(), EntryTime(8, 0))
        assertEquals(EntryTime(10, 0), repo.entries.value.single().end)
    }

    @Test
    fun editing_an_entry_to_overlap_another_leaves_it_unchanged() {
        val first = entry()
        val second = TimeEntry("b", EntryDate(2026, 5, 20), EntryTime(11, 0), EntryTime(12, 0), "Present")
        val repo = InMemoryTimeEntryRepository(listOf(first, second))
        viewModel(repo).updateEntryEnd(first, EntryTime(11, 30))
        assertEquals(EntryTime(10, 0), repo.entries.value.first { it.id == "a" }.end)
    }

    @Test
    fun editing_an_entry_to_touch_the_next_one_at_the_boundary_is_allowed() {
        val first = entry()
        val second = TimeEntry("b", EntryDate(2026, 5, 20), EntryTime(11, 0), EntryTime(12, 0), "Present")
        val repo = InMemoryTimeEntryRepository(listOf(first, second))
        viewModel(repo).updateEntryEnd(first, EntryTime(11, 0))
        assertEquals(EntryTime(11, 0), repo.entries.value.first { it.id == "a" }.end)
    }
}
