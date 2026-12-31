package wtf.lampe.timetrackr_app

import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryTime
import wtf.lampe.timetrackr_app.model.TimeEntry
import wtf.lampe.timetrackr_app.model.YearMonth
import wtf.lampe.timetrackr_app.ui.EntryGrouping
import kotlin.test.Test
import kotlin.test.assertEquals

class MonthFilterTest {

    private fun entry(year: Int, month: Int, day: Int) =
        TimeEntry("$year-$month-$day", EntryDate(year, month, day), EntryTime(9, 0), EntryTime(10, 0), "Present")

    private val entries = listOf(
        entry(2026, 4, 30),
        entry(2026, 5, 18),
        entry(2026, 5, 20),
        entry(2026, 6, 1),
    )

    @Test
    fun only_entries_of_the_selected_month_are_listed() {
        val sections = EntryGrouping.forMonth(entries, YearMonth(2026, 5))
        assertEquals(listOf(EntryDate(2026, 5, 20), EntryDate(2026, 5, 18)), sections.map { it.date })
    }

    @Test
    fun month_navigation_moves_to_previous_and_next_month() {
        val may = YearMonth(2026, 5)
        assertEquals(YearMonth(2026, 4), may.previous())
        assertEquals(YearMonth(2026, 6), may.next())
        assertEquals(YearMonth(2025, 12), YearMonth(2026, 1).previous())
        assertEquals(YearMonth(2027, 1), YearMonth(2026, 12).next())
    }
}
