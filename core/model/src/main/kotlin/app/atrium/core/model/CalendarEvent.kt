package app.atrium.core.model

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * Termin, wie ihn die Kalender-Karte zeigt. Ganztägige Einträge führen ihren Tag in
 * UTC — so liefert der Provider sie, unabhängig von der Gerätezone.
 */
data class CalendarEvent(
    val id: Long,
    val title: String,
    val start: Instant,
    val end: Instant,
    val allDay: Boolean,
)

/** Ein auf dem Gerät sichtbarer Kalender (Google, lokal oder per CalDAV-Sync-Adapter). */
data class CalendarRef(
    val id: Long,
    val displayName: String,
    val accountName: String,
)

/** Erster Tag eines ganztägigen Eintrags; null bei Terminen mit Uhrzeit. */
val CalendarEvent.allDayStart: LocalDate?
    get() = if (allDay) start.atZone(ZoneOffset.UTC).toLocalDate() else null

/** Exklusives Enddatum: der Provider setzt ganztägige Einträge auf die Mitternacht danach. */
val CalendarEvent.allDayEnd: LocalDate?
    get() = if (allDay) end.atZone(ZoneOffset.UTC).toLocalDate() else null

/** Ab diesem Vorlauf gilt ein Termin mit Uhrzeit als nah und wird ohne Rotation gezeigt. */
const val CALENDAR_IMMINENT_WINDOW_MINUTES = 60L

/** Laufender oder in den nächsten [CALENDAR_IMMINENT_WINDOW_MINUTES] beginnender Termin mit Uhrzeit. */
fun imminentTimedEvent(events: List<CalendarEvent>, now: Instant): CalendarEvent? {
    val horizon = now.plus(Duration.ofMinutes(CALENDAR_IMMINENT_WINDOW_MINUTES))
    return events
        .filter { !it.allDay && it.end.isAfter(now) && !it.start.isAfter(horizon) }
        .minByOrNull { it.start }
}

/**
 * Auswahl für die Karte: laufende und kommende Einträge bis [until], ganztägige vor
 * den Terminen des Tages, danach nach Beginn. Ein naher Termin mit Uhrzeit rückt an
 * die Spitze und wird nicht vom Limit verdrängt. Höchstens [max] Zeilen.
 */
fun upcomingEvents(
    events: List<CalendarEvent>,
    now: Instant,
    until: Instant,
    zone: ZoneId,
    max: Int,
): List<CalendarEvent> {
    if (max <= 0) return emptyList()
    val today = now.atZone(zone).toLocalDate()
    val lastDay = until.atZone(zone).toLocalDate()
    val visible = events
        .filter { event ->
            val firstDay = event.allDayStart
            if (firstDay != null) {
                val endDay = event.allDayEnd ?: firstDay
                !firstDay.isAfter(lastDay) && endDay.isAfter(today)
            } else {
                event.end.isAfter(now) && event.start.isBefore(until)
            }
        }
        .sortedWith(compareBy({ !it.allDay }, { it.start }))
        .distinctBy { it.id }
    val imminent = imminentTimedEvent(visible, now) ?: return visible.take(max)
    return (listOf(imminent) + visible.filterNot { it.id == imminent.id }).take(max)
}
