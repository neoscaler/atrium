package app.atrium.domain

import app.atrium.core.model.CalendarEvent
import app.atrium.core.model.CalendarRef
import java.time.Instant

interface CalendarRepository {
    /** Sichtbare Kalender des Geräts; ohne Leserecht leer. */
    suspend fun calendars(): List<CalendarRef>

    suspend fun upcoming(
        from: Instant,
        to: Instant,
        calendarIds: Set<Long>,
    ): Result<List<CalendarEvent>>
}
