package wtf.lampe.timetrackr_app.data

import wtf.lampe.timetrackr_app.csv.CsvCodec
import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryTime
import wtf.lampe.timetrackr_app.model.RunningEntry
import wtf.lampe.timetrackr_app.model.TimeEntry
import wtf.lampe.timetrackr_app.platform.EntryStore

class PersistentTimeEntryRepository private constructor(
    private val store: EntryStore,
    initial: Loaded,
) : InMemoryTimeEntryRepository(initial.entries, initial.running) {

    constructor(store: EntryStore) : this(store, load(store))

    override fun onChanged() {
        store.save(serialize(entries.value, running.value))
    }

    private data class Loaded(val entries: List<TimeEntry>, val running: RunningEntry?)

    companion object {
        private const val RUNNING_PREFIX = "#RUNNING:"

        private fun serialize(entries: List<TimeEntry>, running: RunningEntry?): String {
            val csv = CsvCodec.encode(entries)
            return if (running == null) {
                csv
            } else {
                "$RUNNING_PREFIX${running.date.format()},${running.start.format()},${running.startMillis},${running.label}\n$csv"
            }
        }

        private fun load(store: EntryStore): Loaded {
            val content = store.load() ?: return Loaded(emptyList(), null)
            var running: RunningEntry? = null
            val csvText = if (content.startsWith(RUNNING_PREFIX)) {
                val newline = content.indexOf('\n')
                val line = if (newline >= 0) content.substring(0, newline) else content
                running = parseRunning(line.removePrefix(RUNNING_PREFIX))
                if (newline >= 0) content.substring(newline + 1) else ""
            } else {
                content
            }
            val entries = CsvCodec.decode(csvText) { index -> "entry-$index" }.entries
            return Loaded(entries, running)
        }

        private fun parseRunning(payload: String): RunningEntry? {
            val parts = payload.split(",", limit = 4)
            if (parts.size != 4) return null
            val date = EntryDate.parse(parts[0]) ?: return null
            val start = EntryTime.parse(parts[1]) ?: return null
            val millis = parts[2].toLongOrNull() ?: return null
            return RunningEntry(date, start, parts[3], millis)
        }
    }
}
