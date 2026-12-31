package wtf.lampe.timetrackr_app.platform

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlatformIoFileExportImportTest {

    @Test
    fun `exporting writes csv content to the chosen file on disk`() {
        val file = File.createTempFile("export", ".csv").apply { deleteOnExit() }
        val csvContent = "date,start,end\n2026-07-29,09:00,17:00\n"

        writeCsvFile(file, csvContent)

        assertTrue(file.exists())
        assertEquals(csvContent, file.readText())
    }

    @Test
    fun `importing reads back exactly what was previously exported`() {
        val file = File.createTempFile("import", ".csv").apply { deleteOnExit() }
        val csvContent = "date,start,end\n2026-07-29,09:00,17:00\n"
        writeCsvFile(file, csvContent)

        val imported = readCsvFile(file)

        assertEquals(csvContent, imported)
    }
}
