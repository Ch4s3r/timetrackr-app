package wtf.lampe.timetrackr_app.ui

import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.TimeEntry
import wtf.lampe.timetrackr_app.model.YearMonth

data class DaySection(val date: EntryDate, val entries: List<TimeEntry>) {
    val totalMinutes: Int get() = entries.sumOf { it.end.minutesOfDay - it.start.minutesOfDay }
}

object EntryGrouping {
    fun forMonth(entries: List<TimeEntry>, month: YearMonth): List<DaySection> =
        entries.filter { it.yearMonth() == month }
            .groupBy { it.date }
            .map { (date, dayEntries) -> DaySection(date, dayEntries.sortedBy { it.start }) }
            .sortedByDescending { it.date }
}
