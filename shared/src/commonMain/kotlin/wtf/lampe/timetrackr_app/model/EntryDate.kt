package wtf.lampe.timetrackr_app.model

data class EntryDate(val year: Int, val month: Int, val day: Int) : Comparable<EntryDate> {

    fun yearMonth(): YearMonth = YearMonth(year, month)

    /** Day of week, 1=Monday .. 7=Sunday (Zeller's congruence). */
    fun dayOfWeek(): Int {
        var m = month
        var y = year
        if (m < 3) {
            m += 12
            y -= 1
        }
        val k = y % 100
        val j = y / 100
        val h = (day + (13 * (m + 1)) / 5 + k + k / 4 + j / 4 + 5 * j) % 7
        // Zeller h: 0=Sat,1=Sun,2=Mon..6=Fri -> convert to 1=Mon..7=Sun
        return ((h + 5) % 7) + 1
    }

    fun format(): String = "${pad2(day)}.${pad2(month)}.${pad4(year)}"

    override fun compareTo(other: EntryDate): Int = when {
        year != other.year -> year - other.year
        month != other.month -> month - other.month
        else -> day - other.day
    }

    companion object {
        fun isValid(year: Int, month: Int, day: Int): Boolean =
            year > 0 && month in 1..12 && day in 1..daysInMonth(year, month)

        fun of(year: Int, month: Int, day: Int): EntryDate? =
            if (isValid(year, month, day)) EntryDate(year, month, day) else null

        fun parse(text: String): EntryDate? {
            val parts = text.trim().split(".")
            if (parts.size != 3) return null
            val day = parts[0].toIntOrNull() ?: return null
            val month = parts[1].toIntOrNull() ?: return null
            val year = parts[2].toIntOrNull() ?: return null
            return of(year, month, day)
        }

        fun daysInMonth(year: Int, month: Int): Int = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 0
        }

        private fun isLeapYear(year: Int): Boolean =
            (year % 4 == 0 && year % 100 != 0) || year % 400 == 0
    }
}

internal fun pad4(value: Int): String = value.toString().padStart(4, '0')
