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

/** Vorlauf, in dem Termine mit Uhrzeit die anderen Einträge von der Karte verdrängen. */
const val CALENDAR_PRIORITY_WINDOW_HOURS = 6L

/** Laufende oder in den nächsten [CALENDAR_PRIORITY_WINDOW_HOURS] beginnende Termine mit Uhrzeit. */
fun priorityTimedEvents(events: List<CalendarEvent>, now: Instant): List<CalendarEvent> {
    val horizon = now.plus(Duration.ofHours(CALENDAR_PRIORITY_WINDOW_HOURS))
    return events
        .filter { !it.allDay && it.end.isAfter(now) && !it.start.isAfter(horizon) }
        .sortedBy { it.start }
}

/**
 * Auswahl für die Karte: laufende und kommende Einträge bis [until]. Gibt es Termine
 * mit Uhrzeit innerhalb von [CALENDAR_PRIORITY_WINDOW_HOURS], führen diese die Liste
 * an; ganztägige und spätere Termine bleiben dahinter sichtbar. Höchstens [max] Zeilen.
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
    val priority = priorityTimedEvents(visible, now)
    if (priority.isEmpty()) return visible.take(max)
    val priorityIds = priority.mapTo(HashSet()) { it.id }
    return (priority + visible.filterNot { it.id in priorityIds }).take(max)
}
