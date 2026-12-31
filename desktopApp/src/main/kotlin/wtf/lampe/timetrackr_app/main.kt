package wtf.lampe.timetrackr_app

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "timetrackr-app",
    ) {
        App()
    }
}