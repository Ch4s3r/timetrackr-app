package wtf.lampe.timetrackr_app.platform

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryTime
import java.io.File
import java.util.Calendar

object TimetrackrAndroid {
    @Volatile
    var appContext: Context? = null

    @Volatile
    var shareHandler: ((fileName: String, content: String) -> Unit)? = null

    @Volatile
    var importHandler: ((onResult: (String?) -> Unit) -> Unit)? = null

    fun requireContext(): Context =
        appContext ?: error("TimetrackrAndroid.appContext not initialized; set it in MainActivity")
}

private class AndroidEntryStore(private val file: File) : EntryStore {
    override fun load(): String? = if (file.exists()) file.readText() else null
    override fun save(content: String) {
        file.parentFile?.mkdirs()
        file.writeText(content)
    }
}

actual fun provideEntryStore(): EntryStore {
    val context = TimetrackrAndroid.requireContext()
    return AndroidEntryStore(File(context.filesDir, "entries.csv"))
}

actual fun shareCsv(fileName: String, content: String) {
    val handler = TimetrackrAndroid.shareHandler
    if (handler != null) {
        handler(fileName, content)
        return
    }
    val context = TimetrackrAndroid.requireContext()
    val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
    val file = File(exportsDir, fileName).apply { writeText(content) }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_SUBJECT, fileName)
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(intent, "Share $fileName").apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
}

actual fun pickCsvContent(onResult: (String?) -> Unit) {
    val handler = TimetrackrAndroid.importHandler
    if (handler != null) {
        handler(onResult)
    } else {
        onResult(null)
    }
}

actual fun today(): EntryDate {
    val calendar = Calendar.getInstance()
    return EntryDate(
        year = calendar.get(Calendar.YEAR),
        month = calendar.get(Calendar.MONTH) + 1,
        day = calendar.get(Calendar.DAY_OF_MONTH),
    )
}

actual fun nowTime(): EntryTime {
    val calendar = Calendar.getInstance()
    return EntryTime(calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE))
}

actual fun nowMillis(): Long = System.currentTimeMillis()
