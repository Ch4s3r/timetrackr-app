package wtf.lampe.timetrackr_app

import wtf.lampe.timetrackr_app.data.InMemoryTimeEntryRepository
import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryTime
import wtf.lampe.timetrackr_app.model.RunningEntry
import wtf.lampe.timetrackr_app.platform.nowMillis
import wtf.lampe.timetrackr_app.platform.nowTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RunningEntryTest {

    private val day = EntryDate(2026, 6, 1)

    @Test
    fun starting_creates_an_ongoing_entry() {
        val repo = InMemoryTimeEntryRepository()
        repo.startRunning(RunningEntry(day, EntryTime(9, 0), "Present", 1_000L))
        assertNotNull(repo.running.value)
        assertTrue(repo.entries.value.isEmpty())
    }

    @Test
    fun stopping_records_a_completed_entry_ending_after_start() {
        val repo = InMemoryTimeEntryRepository()
        repo.startRunning(RunningEntry(day, EntryTime(9, 0), "Present", 1_000L))
        repo.stopRunning(day, EntryTime(10, 30))
        assertNull(repo.running.value)
        val entry = repo.entries.value.single()
        assertEquals(EntryTime(9, 0), entry.start)
        assertEquals(EntryTime(10, 30), entry.end)
        assertTrue(entry.end > entry.start)
    }

    @Test
    fun stopping_before_start_clamps_end_after_start() {
        val repo = InMemoryTimeEntryRepository()
        repo.startRunning(RunningEntry(day, EntryTime(23, 0), "Present", 1_000L))
        repo.stopRunning(day, EntryTime(1, 0))
        val entry = repo.entries.value.single()
        assertTrue(entry.end > entry.start)
    }

    @Test
    fun editing_running_start_earlier_shifts_start_time_and_extends_elapsed_millis() {
        val repo = InMemoryTimeEntryRepository()
        repo.startRunning(RunningEntry(day, EntryTime(9, 0), "Present", 1_000_000L))
        repo.updateRunningStart(EntryTime(8, 30))
        val running = repo.running.value
        assertNotNull(running)
        assertEquals(EntryTime(8, 30), running.start)
        assertEquals(1_000_000L - 30 * 60_000L, running.startMillis)
    }

    @Test
    fun editing_running_start_later_shifts_start_time_and_shrinks_elapsed_millis() {
        val repo = InMemoryTimeEntryRepository()
        repo.startRunning(RunningEntry(day, EntryTime(9, 0), "Present", 1_000_000L))
        repo.updateRunningStart(EntryTime(9, 45))
        val running = repo.running.value
        assertNotNull(running)
        assertEquals(EntryTime(9, 45), running.start)
        assertEquals(1_000_000L + 45 * 60_000L, running.startMillis)
    }

    @Test
    fun editing_running_start_into_the_future_is_rejected() {
        val repo = InMemoryTimeEntryRepository()
        val start = nowTime()
        val startMillis = nowMillis()
        repo.startRunning(RunningEntry(day, start, "Present", startMillis))
        val futureMinutesOfDay = (start.minutesOfDay + 5) % (24 * 60)
        val future = EntryTime(futureMinutesOfDay / 60, futureMinutesOfDay % 60)
        repo.updateRunningStart(future)
        val running = repo.running.value
        assertNotNull(running)
        assertEquals(start, running.start)
        assertEquals(startMillis, running.startMillis)
    }
}
