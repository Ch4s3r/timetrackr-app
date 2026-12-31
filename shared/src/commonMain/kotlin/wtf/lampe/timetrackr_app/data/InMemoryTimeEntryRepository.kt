package wtf.lampe.timetrackr_app.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryResult
import wtf.lampe.timetrackr_app.model.EntryTime
import wtf.lampe.timetrackr_app.model.RunningEntry
import wtf.lampe.timetrackr_app.model.TimeEntry
import wtf.lampe.timetrackr_app.platform.nowMillis

open class InMemoryTimeEntryRepository(
    initial: List<TimeEntry> = emptyList(),
    initialRunning: RunningEntry? = null,
) : TimeEntryRepository {

    private val state = MutableStateFlow(initial)
    private val runningState = MutableStateFlow(initialRunning)
    private var idCounter = initial.size

    override val entries: StateFlow<List<TimeEntry>> = state.asStateFlow()
    override val running: StateFlow<RunningEntry?> = runningState.asStateFlow()

    override fun newId(): String = "entry-${idCounter++}"

    override fun add(entry: TimeEntry) {
        if (isDuplicate(state.value, entry) || overlapsExisting(state.value, entry)) return
        state.value = state.value + entry
        onChanged()
    }

    override fun addAll(entries: List<TimeEntry>) {
        if (entries.isEmpty()) return
        val accepted = mutableListOf<TimeEntry>()
        val combined = state.value.toMutableList()
        for (entry in entries) {
            if (!isDuplicate(combined, entry) && !overlapsExisting(combined, entry)) {
                accepted += entry
                combined += entry
            }
        }
        if (accepted.isEmpty()) return
        state.value = state.value + accepted
        onChanged()
    }

    override fun update(entry: TimeEntry) {
        state.value = state.value.map { if (it.id == entry.id) entry else it }
        onChanged()
    }

    override fun delete(id: String) {
        state.value = state.value.filterNot { it.id == id }
        onChanged()
    }

    override fun startRunning(entry: RunningEntry) {
        runningState.value = entry
        onChanged()
    }

    override fun stopRunning(endDate: EntryDate, end: EntryTime) {
        val current = runningState.value ?: return
        val safeEnd = if (end > current.start) end else plusOneMinute(current.start)
        val result = TimeEntry.create(newId(), current.date, current.start, safeEnd, current.label)
        if (result is EntryResult.Success &&
            !isDuplicate(state.value, result.entry) &&
            !overlapsExisting(state.value, result.entry)
        ) {
            state.value = state.value + result.entry
        }
        runningState.value = null
        onChanged()
    }

    override fun updateRunningStart(start: EntryTime) {
        val current = runningState.value ?: return
        val deltaMinutes = start.minutesOfDay - current.start.minutesOfDay
        val newStartMillis = current.startMillis + deltaMinutes * 60_000L
        if (newStartMillis > nowMillis()) return
        runningState.value = current.copy(start = start, startMillis = newStartMillis)
        onChanged()
    }

    override fun replaceForDate(date: EntryDate, entry: TimeEntry) {
        state.value = state.value.filterNot { it.date == date } + entry
        onChanged()
    }

    private fun isDuplicate(existing: List<TimeEntry>, entry: TimeEntry): Boolean =
        existing.any {
            it.date == entry.date && it.start == entry.start && it.end == entry.end && it.label == entry.label
        }

    private fun overlapsExisting(existing: List<TimeEntry>, entry: TimeEntry): Boolean =
        TimeEntry.firstOverlap(entry, existing) != null

    private fun plusOneMinute(time: EntryTime): EntryTime {
        if (time.hour == 23 && time.minute == 59) return time
        return if (time.minute == 59) EntryTime(time.hour + 1, 0) else EntryTime(time.hour, time.minute + 1)
    }

    protected open fun onChanged() {}
}
