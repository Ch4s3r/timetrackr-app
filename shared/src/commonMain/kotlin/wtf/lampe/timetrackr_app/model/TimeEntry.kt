package wtf.lampe.timetrackr_app.model

data class TimeEntry(
    val id: String,
    val date: EntryDate,
    val start: EntryTime,
    val end: EntryTime,
    val label: String,
) {
    fun yearMonth(): YearMonth = date.yearMonth()

    companion object {
        fun validate(start: EntryTime, end: EntryTime, label: String): EntryValidationError? = when {
            end <= start -> EntryValidationError.EndNotAfterStart
            label.isBlank() -> EntryValidationError.BlankLabel
            label.contains(",") -> EntryValidationError.LabelContainsComma
            else -> null
        }

        fun overlaps(first: TimeEntry, second: TimeEntry): Boolean =
            first.date == second.date && first.start < second.end && second.start < first.end

        fun firstOverlap(candidate: TimeEntry, existing: List<TimeEntry>): TimeEntry? =
            existing.firstOrNull { it.id != candidate.id && overlaps(it, candidate) }

        fun create(
            id: String,
            date: EntryDate,
            start: EntryTime,
            end: EntryTime,
            label: String,
        ): EntryResult {
            val error = validate(start, end, label)
            return if (error == null) {
                EntryResult.Success(TimeEntry(id, date, start, end, label.trim()))
            } else {
                EntryResult.Failure(error)
            }
        }
    }
}

enum class EntryValidationError {
    EndNotAfterStart,
    BlankLabel,
    LabelContainsComma,
    OverlapsExisting,
}

sealed interface EntryResult {
    data class Success(val entry: TimeEntry) : EntryResult
    data class Failure(val error: EntryValidationError) : EntryResult
}
