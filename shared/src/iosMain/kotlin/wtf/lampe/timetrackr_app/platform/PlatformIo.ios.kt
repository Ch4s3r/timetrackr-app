package wtf.lampe.timetrackr_app.platform

import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.fileURLWithPath
import platform.Foundation.stringWithContentsOfFile
import platform.Foundation.writeToFile
import platform.UIKit.UIActivityViewController
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.darwin.NSObject
import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryTime

@OptIn(ExperimentalForeignApi::class)
private fun documentsPath(fileName: String): String {
    val paths = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true)
    val dir = paths.firstOrNull() as? String ?: ""
    return "$dir/$fileName"
}

@OptIn(ExperimentalForeignApi::class)
private class IosEntryStore(private val path: String) : EntryStore {
    override fun load(): String? =
        NSString.stringWithContentsOfFile(path, encoding = NSUTF8StringEncoding, error = null)

    @Suppress("CAST_NEVER_SUCCEEDS")
    override fun save(content: String) {
        (content as NSString).writeToFile(path, atomically = true, encoding = NSUTF8StringEncoding, error = null)
    }
}

actual fun provideEntryStore(): EntryStore = IosEntryStore(documentsPath("entries.csv"))

@OptIn(ExperimentalForeignApi::class)
actual fun shareCsv(fileName: String, content: String) {
    val controller = UIApplication.sharedApplication.keyWindow?.rootViewController ?: return
    val path = documentsPath(fileName)
    (content as NSString).writeToFile(path, atomically = true, encoding = NSUTF8StringEncoding, error = null)
    val fileUrl = NSURL.fileURLWithPath(path)
    val activity = UIActivityViewController(activityItems = listOf(fileUrl), applicationActivities = null)
    controller.presentViewController(activity, animated = true, completion = null)
}

@OptIn(ExperimentalForeignApi::class)
private class DocumentPickerDelegate(
    private val onResult: (String?) -> Unit,
) : NSObject(), UIDocumentPickerDelegateProtocol {
    override fun documentPicker(controller: UIDocumentPickerViewController, didPickDocumentsAtURLs: List<*>) {
        val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL
        val path = url?.path
        val content = path?.let { NSString.stringWithContentsOfFile(it, encoding = NSUTF8StringEncoding, error = null) }
        onResult(content)
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        onResult(null)
    }
}

@OptIn(ExperimentalForeignApi::class)
actual fun pickCsvContent(onResult: (String?) -> Unit) {
    val controller = UIApplication.sharedApplication.keyWindow?.rootViewController ?: run {
        onResult(null)
        return
    }
    val picker = UIDocumentPickerViewController(
        documentTypes = listOf("public.comma-separated-values-text", "public.plain-text"),
        asCopy = true,
    )
    val delegate = DocumentPickerDelegate(onResult)
    picker.delegate = delegate
    IosDocumentPickerDelegateHolder.current = delegate
    controller.presentViewController(picker, animated = true, completion = null)
}

private object IosDocumentPickerDelegateHolder {
    var current: DocumentPickerDelegate? = null
}

@OptIn(ExperimentalForeignApi::class)
actual fun today(): EntryDate {
    val units = NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay
    val components = NSCalendar.currentCalendar.components(units, fromDate = NSDate())
    return EntryDate(
        year = components.year.toInt(),
        month = components.month.toInt(),
        day = components.day.toInt(),
    )
}

@OptIn(ExperimentalForeignApi::class)
actual fun nowTime(): EntryTime {
    val units = NSCalendarUnitHour or NSCalendarUnitMinute
    val components = NSCalendar.currentCalendar.components(units, fromDate = NSDate())
    return EntryTime(components.hour.toInt(), components.minute.toInt())
}

actual fun nowMillis(): Long = (NSDate().timeIntervalSince1970 * 1000.0).toLong()
