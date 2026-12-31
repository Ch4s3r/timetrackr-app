package wtf.lampe.timetrackr_app.data

import kotlinx.coroutines.flow.StateFlow
import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryTime
import wtf.lampe.timetrackr_app.model.RunningEntry
import wtf.lampe.timetrackr_app.model.TimeEntry

interface TimeEntryRepository {
    val entries: StateFlow<List<TimeEntry>>
    val running: StateFlow<RunningEntry?>

    fun add(entry: TimeEntry)
    fun update(entry: TimeEntry)
    fun delete(id: String)
    fun addAll(entries: List<TimeEntry>)
    fun newId(): String

    fun startRunning(entry: RunningEntry)
    fun stopRunning(endDate: EntryDate, end: EntryTime)
    fun updateRunningStart(start: EntryTime)

    fun replaceForDate(date: EntryDate, entry: TimeEntry)
}
