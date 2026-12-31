package wtf.lampe.timetrackr_app.model

data class EntryTime(val hour: Int, val minute: Int) : Comparable<EntryTime> {

    val minutesOfDay: Int get() = hour * 60 + minute

    override fun compareTo(other: EntryTime): Int = minutesOfDay - other.minutesOfDay

    fun format(): String = "${pad2(hour)}:${pad2(minute)}"

    companion object {
        fun isValid(hour: Int, minute: Int): Boolean = hour in 0..23 && minute in 0..59

        fun of(hour: Int, minute: Int): EntryTime? =
            if (isValid(hour, minute)) EntryTime(hour, minute) else null

        fun parse(text: String): EntryTime? {
            val parts = text.trim().split(":")
            if (parts.size != 2) return null
            val hour = parts[0].toIntOrNull() ?: return null
            val minute = parts[1].toIntOrNull() ?: return null
            return of(hour, minute)
        }
    }
}

internal fun pad2(value: Int): String = if (value < 10) "0$value" else value.toString()
