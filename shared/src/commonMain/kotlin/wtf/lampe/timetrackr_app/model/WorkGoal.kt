package wtf.lampe.timetrackr_app.model

object WorkGoal {
    const val SINGLE_ENTRY_MINUTES: Int = 8 * 60 + 12 // 8:12 = 492
    const val MULTI_ENTRY_MINUTES: Int = 7 * 60 + 42  // 7:42 = 462

    fun goalMinutes(entryCount: Int): Int =
        if (entryCount <= 1) SINGLE_ENTRY_MINUTES else MULTI_ENTRY_MINUTES

    fun fraction(totalMinutes: Int, entryCount: Int): Float {
        val goal = goalMinutes(entryCount)
        if (goal <= 0) return 0f
        return (totalMinutes.toFloat() / goal).coerceIn(0f, 1f)
    }

    fun formatGoal(minutes: Int): String = "${minutes / 60}:${(minutes % 60).let { if (it < 10) "0$it" else "$it" }}"
}
