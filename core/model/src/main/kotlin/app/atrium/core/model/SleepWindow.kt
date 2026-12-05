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

/** Nur ein eingeschaltetes Fenster mit zwei verschiedenen Zeiten ist wirklich aktiv. */
val AppSettings.sleepWindowActive: Boolean
    get() = sleepWindowEnabled && sleepStartMinute != sleepEndMinute

/** Dauer des Fensters in Minuten; 0 wenn Start und Ende gleich sind. */
fun AppSettings.sleepWindowDurationMinutes(): Int {
    if (sleepStartMinute == sleepEndMinute) return 0
    return if (sleepStartMinute < sleepEndMinute) {
        sleepEndMinute - sleepStartMinute
    } else {
        MINUTES_PER_DAY - sleepStartMinute + sleepEndMinute
    }
}

const val MINUTES_PER_DAY = 24 * 60
