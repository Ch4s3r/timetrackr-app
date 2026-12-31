package wtf.lampe.timetrackr_app.csv

import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryResult
import wtf.lampe.timetrackr_app.model.EntryTime
import wtf.lampe.timetrackr_app.model.TimeEntry

data class CsvRowError(val lineNumber: Int, val rawLine: String, val reason: String)

data class CsvDecodeResult(val entries: List<TimeEntry>, val errors: List<CsvRowError>)

object CsvCodec {

    const val HEADER: String = "Day,Start,End,Type"

    fun encode(entries: List<TimeEntry>): String {
        val ordered = entries.sortedWith(
            compareByDescending<TimeEntry> { it.date }.thenByDescending { it.start },
        )
        return buildString {
            append(HEADER)
            for (entry in ordered) {
                append('\n')
                append(entry.date.format())
                append(',')
                append(entry.start.format())
                append(',')
                append(entry.end.format())
                append(',')
                append(entry.label)
            }
        }
    }

    fun decode(text: String, idFactory: (Int) -> String): CsvDecodeResult {
        val entries = mutableListOf<TimeEntry>()
        val errors = mutableListOf<CsvRowError>()
        val lines = text.replace("\r\n", "\n").replace("\r", "\n").split("\n")
        var nextId = 0
        lines.forEachIndexed { index, rawLine ->
            val line = rawLine.trim()
            val lineNumber = index + 1
            if (line.isEmpty()) return@forEachIndexed
            if (line == HEADER) return@forEachIndexed

            val fields = line.split(",")
            if (fields.size != 4) {
                errors += CsvRowError(lineNumber, rawLine, "expected 4 fields, found ${fields.size}")
                return@forEachIndexed
            }
            val date = EntryDate.parse(fields[0])
            val start = EntryTime.parse(fields[1])
            val end = EntryTime.parse(fields[2])
            val label = fields[3]
            when {
                date == null -> errors += CsvRowError(lineNumber, rawLine, "invalid day '${fields[0]}'")
                start == null -> errors += CsvRowError(lineNumber, rawLine, "invalid start '${fields[1]}'")
                end == null -> errors += CsvRowError(lineNumber, rawLine, "invalid end '${fields[2]}'")
                else -> when (val result = TimeEntry.create(idFactory(nextId), date, start, end, label)) {
                    is EntryResult.Success -> {
                        entries += result.entry
                        nextId++
                    }
                    is EntryResult.Failure -> errors += CsvRowError(lineNumber, rawLine, result.error.name)
                }
            }
        }
        return CsvDecodeResult(entries, errors)
    }
}
