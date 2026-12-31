package wtf.lampe.timetrackr_app.model

object EntryCombiner {

    const val MAX_MINUTE_OF_DAY: Int = 23 * 60 + 59

    fun totalMinutes(entries: List<TimeEntry>): Int =
        entries.sumOf { it.end.minutesOfDay - it.start.minutesOfDay }

    /**
     * Collapses [entries] (assumed same day) into a single entry whose duration equals the sum of
     * all input durations. Start is the earliest start; label is taken from the chronologically
     * first entry. Returns null when there is nothing to combine, or when the entries span more
     * than one date.
     */
    fun combine(entries: List<TimeEntry>, id: String): TimeEntry? {
        if (entries.isEmpty()) return null
        if (entries.distinctBy { it.date }.size > 1) return null
        val ordered = entries.sortedWith(compareBy({ it.start }, { it.end }, { it.label }))
        val first = ordered.first()
        val total = totalMinutes(ordered)
        val endMinutes = (first.start.minutesOfDay + total).coerceAtMost(MAX_MINUTE_OF_DAY)
        val end = EntryTime(endMinutes / 60, endMinutes % 60)
        return TimeEntry(
            id = id,
            date = first.date,
            start = first.start,
            end = end,
            label = first.label,
        )
    }
}
