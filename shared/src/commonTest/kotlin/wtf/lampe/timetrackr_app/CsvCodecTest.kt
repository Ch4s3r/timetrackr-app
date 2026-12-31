package wtf.lampe.timetrackr_app

import wtf.lampe.timetrackr_app.csv.CsvCodec
import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryTime
import wtf.lampe.timetrackr_app.model.TimeEntry
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CsvCodecTest {

    private fun entry(id: String, day: Int, sh: Int, sm: Int, eh: Int, em: Int, label: String) =
        TimeEntry(id, EntryDate(2026, 5, day), EntryTime(sh, sm), EntryTime(eh, em), label)

    private val sample = listOf(
        entry("a", 20, 11, 0, 11, 30, "Home office"),
        entry("b", 20, 9, 0, 10, 0, "Home office"),
        entry("c", 19, 8, 0, 16, 0, "Present"),
        entry("d", 18, 9, 0, 17, 0, "Present"),
    )

    @Test
    fun exporting_a_month_produces_csv_with_header_Day_Start_End_Type() {
        val expected = listOf(
            "Day,Start,End,Type",
            "20.05.2026,11:00,11:30,Home office",
            "20.05.2026,09:00,10:00,Home office",
            "19.05.2026,08:00,16:00,Present",
            "18.05.2026,09:00,17:00,Present",
        ).joinToString("\n")
        assertEquals(expected, CsvCodec.encode(sample))
    }

    @Test
    fun importing_csv_adds_one_entry_per_data_row() {
        val csv = CsvCodec.encode(sample)
        val result = CsvCodec.decode(csv) { "id-$it" }
        assertEquals(4, result.entries.size)
        assertTrue(result.errors.isEmpty())
    }

    @Test
    fun exported_csv_re_imports_to_identical_entries() {
        val csv = CsvCodec.encode(sample)
        val decoded = CsvCodec.decode(csv) { "x" }.entries
        val original = sample.sortedWith(compareByDescending<TimeEntry> { it.date }.thenByDescending { it.start })
            .map { Triple(it.date, it.start to it.end, it.label) }
        val roundTripped = decoded.map { Triple(it.date, it.start to it.end, it.label) }
        assertEquals(original, roundTripped)
    }

    @Test
    fun importing_a_malformed_row_reports_it_and_keeps_valid_rows() {
        val csv = listOf(
            "Day,Start,End,Type",
            "20.05.2026,09:00,10:00,Present",
            "not-a-date,09:00,10:00,Present",
            "18.05.2026,25:00,10:00,Present",
            "18.05.2026,12:00,11:00,Present",
        ).joinToString("\n")
        val result = CsvCodec.decode(csv) { "id-$it" }
        assertEquals(1, result.entries.size)
        assertEquals(3, result.errors.size)
    }

    @Test
    fun importing_tolerates_crlf_and_missing_header() {
        val csv = "20.05.2026,09:00,10:00,Present\r\n19.05.2026,08:00,09:00,Present\r\n"
        val result = CsvCodec.decode(csv) { "id-$it" }
        assertEquals(2, result.entries.size)
    }
}
