package wtf.lampe.timetrackr_app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.FileProvider
import wtf.lampe.timetrackr_app.platform.TimetrackrAndroid
import java.io.File

class MainActivity : ComponentActivity() {

    private var pendingImport: ((String?) -> Unit)? = null

    private val openDocument = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        val callback = pendingImport
        pendingImport = null
        if (uri == null) {
            callback?.invoke(null)
        } else {
            val text = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            callback?.invoke(text)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        TimetrackrAndroid.appContext = applicationContext
        TimetrackrAndroid.shareHandler = { fileName, content ->
            val exportsDir = File(cacheDir, "exports").apply { mkdirs() }
            val file = File(exportsDir, fileName).apply { writeText(content) }
            val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, fileName)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Share $fileName"))
        }
        TimetrackrAndroid.importHandler = { onResult ->
            pendingImport = onResult
            openDocument.launch(arrayOf("text/*", "text/csv", "text/comma-separated-values"))
        }

        setContent {
            App()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
