package app.atrium.core.model

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalendarEventTest {

    private val zone = ZoneId.of("Europe/Berlin")

    /** 09:41 in Berlin, damit "läuft gerade" und "heute" eindeutig sind. */
    private val now = Instant.parse("2024-11-21T08:41:00Z")
    private val until = now.plus(Duration.ofHours(24))

    private fun timed(
        id: Long,
        startIso: String,
        minutes: Long = 60,
    ): CalendarEvent {
        val start = Instant.parse(startIso)
        return CalendarEvent(
            id = id,
            title = "event-$id",
            start = start,
            end = start.plus(Duration.ofMinutes(minutes)),
            allDay = false,
        )
    }

    private fun allDay(id: Long, day: String, days: Long = 1): CalendarEvent {
        val start = LocalDate.parse(day).atStartOfDay(ZoneId.of("UTC")).toInstant()
        return CalendarEvent(
            id = id,
            title = "all-day-$id",
            start = start,
            end = start.plus(Duration.ofDays(days)),
            allDay = true,
        )
    }

    @Test
    fun `ended events drop, running events stay`() {
        val ended = timed(1, "2024-11-21T07:00:00Z")
        val running = timed(2, "2024-11-21T08:15:00Z")

        val visible = upcomingEvents(listOf(ended, running), now, until, zone, max = 2)

        assertEquals(listOf(2L), visible.map { it.id })
    }

    @Test
    fun `all day rows lead, spanning days survive, ended days drop`() {
        val spanning = allDay(1, "2024-11-20", days = 3)
        val endedToday = allDay(2, "2024-11-20", days = 1)
        val appointment = timed(3, "2024-11-21T16:00:00Z")

        val visible = upcomingEvents(
            listOf(appointment, endedToday, spanning),
            now,
            until,
            zone,
            max = 2,
        )

        assertEquals(listOf(1L, 3L), visible.map { it.id })
        assertTrue(visible.first().allDay)
    }

    @Test
    fun `events beyond the window and past the cap do not show`() {
        val soon = timed(1, "2024-11-21T09:00:00Z")
        val tomorrow = timed(2, "2024-11-21T18:00:00Z")
        val tooLate = timed(3, "2024-11-22T12:00:00Z")

        assertEquals(
            listOf(1L),
            upcomingEvents(listOf(tooLate, soon, tomorrow), now, until, zone, max = 1)
                .map { it.id },
        )
    }

    @Test
    fun `recurring instances stay distinct rows`() {
        val first = timed(11, "2024-11-21T09:00:00Z", minutes = 30)
        val second = timed(12, "2024-11-21T10:00:00Z", minutes = 30)

        val visible = upcomingEvents(listOf(first, second), now, until, zone, max = 5)

        assertEquals(listOf(11L, 12L), visible.map { it.id })
    }

    @Test
    fun `max of zero renders nothing`() {
        val event = timed(1, "2024-11-21T09:00:00Z")

        assertTrue(upcomingEvents(listOf(event), now, until, zone, max = 0).isEmpty())
    }

    @Test
    fun `timed events within six hours lead, all-day and later rows stay visible`() {
        val allDayToday = allDay(1, "2024-11-21")
        val soon = timed(2, "2024-11-21T09:30:00Z")
        val laterNear = timed(3, "2024-11-21T14:00:00Z")
        val later = timed(4, "2024-11-21T16:00:00Z")

        val visible = upcomingEvents(
            listOf(allDayToday, soon, laterNear, later),
            now,
            until,
            zone,
            max = 5,
        )

        assertEquals(listOf(2L, 3L, 1L, 4L), visible.map { it.id })
    }

    @Test
    fun `priority timed events still respect the cap`() {
        val soon = timed(1, "2024-11-21T09:30:00Z")
        val laterNear = timed(2, "2024-11-21T14:00:00Z")

        assertEquals(
            listOf(1L),
            upcomingEvents(listOf(soon, laterNear), now, until, zone, max = 1).map { it.id },
        )
    }

    @Test
    fun `timed event later than six hours keeps the all-day lead`() {
        val allDayToday = allDay(1, "2024-11-21")
        val later = timed(2, "2024-11-21T16:00:00Z")

        val visible = upcomingEvents(listOf(allDayToday, later), now, until, zone, max = 2)

        assertEquals(listOf(1L, 2L), visible.map { it.id })
    }

    @Test
    fun `running timed event is a priority event`() {
        val running = timed(1, "2024-11-21T08:30:00Z", minutes = 60)
        val later = timed(2, "2024-11-21T16:00:00Z")

        assertEquals(listOf(1L), priorityTimedEvents(listOf(later, running), now).map { it.id })
    }
}
