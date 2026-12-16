package app.atrium.demo

import app.atrium.core.model.CalendarEvent
import app.atrium.core.model.CalendarRef
import app.atrium.domain.CalendarRepository
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/**
 * Demo-Termine, verankert an der echten Uhrzeit: der Demo-Modus zeigt damit
 * unabhängig vom Startzeitpunkt eine gefüllte Karte.
 */
class FakeCalendarRepository @Inject constructor() : CalendarRepository {

    override suspend fun calendars(): List<CalendarRef> = listOf(
        CalendarRef(id = 1L, displayName = "Familie", accountName = DEMO_ACCOUNT),
        CalendarRef(id = 2L, displayName = "Arbeit", accountName = DEMO_ACCOUNT),
    )

    override suspend fun upcoming(
        from: Instant,
        to: Instant,
        calendarIds: Set<Long>,
    ): Result<List<CalendarEvent>> {
        val zone = ZoneId.systemDefault()
        val midnight = LocalDate.now(zone).atStartOfDay(zone).toInstant()
        val nextHour = Instant.ofEpochMilli((from.toEpochMilli() / HOUR_MS + 1) * HOUR_MS)
        return Result.success(
            listOf(
                CalendarEvent(
                    id = 1L,
                    title = "Reinigung",
                    start = midnight,
                    end = midnight.plus(Duration.ofDays(1)),
                    allDay = true,
                ),
                CalendarEvent(
                    id = 2L,
                    title = "Zahnarzt",
                    start = nextHour.plus(Duration.ofMinutes(30)),
                    end = nextHour.plus(Duration.ofMinutes(75)),
                    allDay = false,
                ),
                CalendarEvent(
                    id = 3L,
                    title = "Abendessen mit Anna",
                    start = nextHour.plus(Duration.ofHours(5)),
                    end = nextHour.plus(Duration.ofHours(7)),
                    allDay = false,
                ),
            ),
        )
    }

    private companion object {
        const val DEMO_ACCOUNT = "demo@atrium.local"
        const val HOUR_MS = 3_600_000L
    }
}
