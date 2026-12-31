package wtf.lampe.timetrackr_app.model

data class YearMonth(val year: Int, val month: Int) : Comparable<YearMonth> {

    fun displayName(): String = "${monthName(month)} $year"

    fun previous(): YearMonth = if (month == 1) YearMonth(year - 1, 12) else YearMonth(year, month - 1)

    fun next(): YearMonth = if (month == 12) YearMonth(year + 1, 1) else YearMonth(year, month + 1)

    override fun compareTo(other: YearMonth): Int =
        if (year != other.year) year - other.year else month - other.month

    companion object {
        private val monthNames = listOf(
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December",
        )

        fun monthName(month: Int): String = monthNames.getOrElse(month - 1) { "?" }
    }
}
