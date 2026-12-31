package wtf.lampe.timetrackr_app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import wtf.lampe.timetrackr_app.csv.CsvCodec
import wtf.lampe.timetrackr_app.data.TimeEntryRepository
import wtf.lampe.timetrackr_app.model.EntryCombiner
import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryResult
import wtf.lampe.timetrackr_app.model.EntryTime
import wtf.lampe.timetrackr_app.model.EntryValidationError
import wtf.lampe.timetrackr_app.model.PresetLabels
import wtf.lampe.timetrackr_app.model.RunningEntry
import wtf.lampe.timetrackr_app.model.TimeEntry
import wtf.lampe.timetrackr_app.model.YearMonth
import wtf.lampe.timetrackr_app.platform.nowMillis
import wtf.lampe.timetrackr_app.platform.nowTime
import wtf.lampe.timetrackr_app.platform.pickCsvContent
import wtf.lampe.timetrackr_app.platform.shareCsv
import wtf.lampe.timetrackr_app.platform.today

data class UiState(
    val todayDate: EntryDate,
    val todayEntries: List<TimeEntry>,
    val running: RunningEntry?,
    val elapsedMillis: Long,
    val selectedLabel: String,
    val labels: List<String>,
    val selectedMonth: YearMonth,
    val monthDays: List<DaySection>,
    val message: String? = null,
    val undoAvailable: Boolean = false,
)

class TimetrackerViewModel(
    private val repository: TimeEntryRepository,
    initialMonth: YearMonth = today().yearMonth(),
) : ViewModel() {

    private val selectedMonth = MutableStateFlow(initialMonth)
    private val selectedLabel = MutableStateFlow(PresetLabels.all.first())
    private val message = MutableStateFlow<String?>(null)
    private val lastDeleted = MutableStateFlow<TimeEntry?>(null)
    private val tick = MutableStateFlow(0L)

    init {
        viewModelScope.launch {
            while (true) {
                delay(1_000)
                if (repository.running.value != null) tick.value = tick.value + 1
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<UiState> =
        combine(
            listOf(
                repository.entries,
                repository.running,
                selectedMonth,
                selectedLabel,
                message,
                lastDeleted,
                tick,
            ),
        ) { values ->
            val entries = values[0] as List<TimeEntry>
            val running = values[1] as RunningEntry?
            val month = values[2] as YearMonth
            val label = values[3] as String
            buildState(entries, running, month, label, values[4] as String?, values[5] as TimeEntry?)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = buildState(
                repository.entries.value,
                repository.running.value,
                initialMonth,
                selectedLabel.value,
                null,
                null,
            ),
        )

    private fun buildState(
        entries: List<TimeEntry>,
        running: RunningEntry?,
        month: YearMonth,
        label: String,
        msg: String?,
        deleted: TimeEntry?,
    ): UiState {
        val todayDate = today()
        return UiState(
            todayDate = todayDate,
            todayEntries = entries.filter { it.date == todayDate }.sortedBy { it.start },
            running = running,
            elapsedMillis = if (running != null) nowMillis() - running.startMillis else 0L,
            selectedLabel = label,
            labels = PresetLabels.all,
            selectedMonth = month,
            monthDays = EntryGrouping.forMonth(entries, month),
            message = msg,
            undoAvailable = deleted != null,
        )
    }

    fun selectLabel(label: String) {
        selectedLabel.value = label
    }

    fun toggleTracking() {
        if (repository.running.value != null) stop() else start()
    }

    private fun start() {
        repository.startRunning(
            RunningEntry(
                date = today(),
                start = nowTime(),
                label = selectedLabel.value,
                startMillis = nowMillis(),
            ),
        )
    }

    private fun stop() {
        repository.stopRunning(today(), nowTime())
    }

    fun updateRunningStart(start: EntryTime) {
        repository.updateRunningStart(start)
    }

    fun combineToday() {
        val day = today()
        val todays = repository.entries.value.filter { it.date == day }
        if (todays.size < 2) return
        val combined = EntryCombiner.combine(todays, repository.newId()) ?: return
        repository.replaceForDate(day, combined)
    }

    fun showPreviousMonth() {
        selectedMonth.value = selectedMonth.value.previous()
    }

    fun showNextMonth() {
        selectedMonth.value = selectedMonth.value.next()
    }

    fun updateEntryStart(entry: TimeEntry, start: EntryTime) = applyEntryEdit(entry, start = start)

    fun updateEntryEnd(entry: TimeEntry, end: EntryTime) = applyEntryEdit(entry, end = end)

    fun updateEntryLabel(entry: TimeEntry, label: String) = applyEntryEdit(entry, label = label)

    private fun applyEntryEdit(
        entry: TimeEntry,
        start: EntryTime = entry.start,
        end: EntryTime = entry.end,
        label: String = entry.label,
    ) {
        when (val result = TimeEntry.create(entry.id, entry.date, start, end, label)) {
            is EntryResult.Success ->
                if (TimeEntry.firstOverlap(result.entry, repository.entries.value) != null) {
                    message.value = messageFor(EntryValidationError.OverlapsExisting)
                } else {
                    repository.update(result.entry)
                }
            is EntryResult.Failure -> message.value = messageFor(result.error)
        }
    }

    fun deleteEntry(entry: TimeEntry) {
        repository.delete(entry.id)
        lastDeleted.value = entry
        message.value = "Entry deleted"
    }

    fun undoDelete() {
        val entry = lastDeleted.value ?: return
        repository.add(entry)
        lastDeleted.value = null
        message.value = null
    }

    fun exportMonth() {
        val month = selectedMonth.value
        val monthEntries = repository.entries.value.filter { it.yearMonth() == month }
        val csv = CsvCodec.encode(monthEntries)
        shareCsv("${month.displayName()}.csv", csv)
    }

    fun importCsv() {
        pickCsvContent { content ->
            if (content == null) return@pickCsvContent
            val result = CsvCodec.decode(content) { repository.newId() }
            repository.addAll(result.entries)
            message.value = buildString {
                append("Imported ${result.entries.size} entries")
                if (result.errors.isNotEmpty()) append(", skipped ${result.errors.size} invalid rows")
            }
        }
    }

    fun consumeMessage() {
        message.value = null
        lastDeleted.value = null
    }

    private fun messageFor(error: EntryValidationError): String = when (error) {
        EntryValidationError.EndNotAfterStart -> "End time must be after start time"
        EntryValidationError.BlankLabel -> "Label must not be empty"
        EntryValidationError.LabelContainsComma -> "Label must not contain a comma"
        EntryValidationError.OverlapsExisting -> "Entry overlaps an existing entry"
    }
}
