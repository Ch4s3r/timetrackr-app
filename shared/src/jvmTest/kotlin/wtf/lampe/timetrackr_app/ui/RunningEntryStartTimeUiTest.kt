package wtf.lampe.timetrackr_app.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import wtf.lampe.timetrackr_app.data.InMemoryTimeEntryRepository
import wtf.lampe.timetrackr_app.model.EntryDate
import wtf.lampe.timetrackr_app.model.EntryTime
import wtf.lampe.timetrackr_app.model.RunningEntry
import wtf.lampe.timetrackr_app.ui.theme.TimetrackerTheme
import kotlin.test.Test

class RunningEntryStartTimeUiTest {

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun tapping_a_freshly_started_entrys_start_time_opens_the_time_picker() = runComposeUiTest {
        val repository = InMemoryTimeEntryRepository()
        val viewModel = TimetrackerViewModel(repository)

        setContent {
            TimetrackerTheme {
                TimetrackerScreen(viewModel)
            }
        }

        repository.startRunning(RunningEntry(EntryDate(2026, 7, 27), EntryTime(13, 0), "Present", 0L))
        waitForIdle()

        onNodeWithText("13:00–now").performClick()

        onNodeWithText("OK").assertIsDisplayed()
    }
}
