package wtf.lampe.timetrackr_app.platform

import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryTime
import java.io.File
import java.time.LocalDate
import java.time.LocalTime
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

private class FileEntryStore(private val file: File) : EntryStore {
    override fun load(): String? = if (file.exists()) file.readText() else null
    override fun save(content: String) {
        file.parentFile?.mkdirs()
        file.writeText(content)
    }
}

actual fun provideEntryStore(): EntryStore {
    val dir = File(System.getProperty("user.home"), ".timetrackr")
    return FileEntryStore(File(dir, "entries.csv"))
}

fun writeCsvFile(file: File, content: String) {
    file.writeText(content)
}

fun readCsvFile(file: File): String = file.readText()

actual fun shareCsv(fileName: String, content: String) {
    val chooser = JFileChooser().apply {
        dialogTitle = "Export CSV"
        selectedFile = File(fileName)
        fileFilter = FileNameExtensionFilter("CSV files", "csv")
    }
    if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
        writeCsvFile(chooser.selectedFile, content)
    }
}

actual fun pickCsvContent(onResult: (String?) -> Unit) {
    val chooser = JFileChooser().apply {
        dialogTitle = "Import CSV"
        fileFilter = FileNameExtensionFilter("CSV files", "csv")
    }
    if (chooser.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
        onResult(readCsvFile(chooser.selectedFile))
    } else {
        onResult(null)
    }
}

actual fun today(): EntryDate {
    val now = LocalDate.now()
    return EntryDate(now.year, now.monthValue, now.dayOfMonth)
}

actual fun nowTime(): EntryTime {
    val now = LocalTime.now()
    return EntryTime(now.hour, now.minute)
}

actual fun nowMillis(): Long = System.currentTimeMillis()
