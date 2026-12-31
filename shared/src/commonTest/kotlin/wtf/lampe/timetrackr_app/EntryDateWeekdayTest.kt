package wtf.lampe.timetrackr_app

import wtf.lampe.timetrackr_app.model.EntryDate
import kotlin.test.Test
import kotlin.test.assertEquals

class EntryDateWeekdayTest {

    @Test
    fun known_dates_map_to_the_correct_weekday() {
        // 1 = Monday .. 7 = Sunday
        assertEquals(1, EntryDate(2024, 1, 1).dayOfWeek())   // Mon
        assertEquals(4, EntryDate(2025, 12, 25).dayOfWeek()) // Thu
        assertEquals(1, EntryDate(2026, 6, 1).dayOfWeek())   // Mon
        assertEquals(7, EntryDate(2026, 6, 7).dayOfWeek())   // Sun
        assertEquals(6, EntryDate(2026, 2, 28).dayOfWeek())  // Sat
        assertEquals(7, EntryDate(2026, 3, 1).dayOfWeek())   // Sun (after non-leap Feb)
    }
}
