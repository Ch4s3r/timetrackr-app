package wtf.lampe.timetrackr_app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import wtf.lampe.timetrackr_app.data.PersistentTimeEntryRepository
import wtf.lampe.timetrackr_app.platform.provideEntryStore
import wtf.lampe.timetrackr_app.ui.TimetrackerScreen
import wtf.lampe.timetrackr_app.ui.TimetrackerViewModel
import wtf.lampe.timetrackr_app.ui.theme.TimetrackerTheme

@Composable
@Preview
fun App() {
    TimetrackerTheme {
        val viewModel = remember { TimetrackerViewModel(PersistentTimeEntryRepository(provideEntryStore())) }
        TimetrackerScreen(viewModel)
    }
}
