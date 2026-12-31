package wtf.lampe.timetrackr_app.model

data class RunningEntry(
    val date: EntryDate,
    val start: EntryTime,
    val label: String,
    val startMillis: Long,
)
