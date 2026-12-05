package app.atrium.core.model

/**
 * Ist [minuteOfDay] im Schlafffenster? Start inklusive, Ende exklusiv.
 * Start == Ende schaltet das Fenster ab; über Mitternacht gilt der Bereich
 * bis zum Ende am nächsten Tag.
 */
fun isSleepMinute(minuteOfDay: Int, startMinute: Int, endMinute: Int): Boolean {
    val minute = minuteOfDay.coerceIn(0, MINUTES_PER_DAY - 1)
    val start = startMinute.coerceIn(0, MINUTES_PER_DAY - 1)
    val end = endMinute.coerceIn(0, MINUTES_PER_DAY - 1)
    if (start == end) return false
    return if (start < end) {
        minute >= start && minute < end
    } else {
        minute >= start || minute < end
    }
}

const val MINUTES_PER_DAY = 24 * 60
