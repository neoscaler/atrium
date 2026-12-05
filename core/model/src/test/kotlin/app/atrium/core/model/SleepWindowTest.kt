package app.atrium.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepWindowTest {

    private fun at(hour: Int, minute: Int) = hour * 60 + minute

    @Test
    fun `Tagesfenster enthaelt Start und schliesst das Ende aus`() {
        val start = at(13, 0)
        val end = at(15, 0)

        assertFalse(isSleepMinute(at(12, 59), start, end))
        assertTrue(isSleepMinute(start, start, end))
        assertTrue(isSleepMinute(at(14, 59), start, end))
        assertFalse(isSleepMinute(end, start, end))
        assertFalse(isSleepMinute(at(23, 0), start, end))
    }

    @Test
    fun `Ueber-Mitternacht-Fenster umfasst beide Seiten`() {
        val start = at(22, 0)
        val end = at(7, 0)

        assertFalse(isSleepMinute(at(21, 59), start, end))
        assertTrue(isSleepMinute(start, start, end))
        assertTrue(isSleepMinute(at(23, 30), start, end))
        assertTrue(isSleepMinute(at(0, 0), start, end))
        assertTrue(isSleepMinute(at(6, 59), start, end))
        assertFalse(isSleepMinute(at(7, 0), start, end))
        assertFalse(isSleepMinute(at(15, 0), start, end))
    }

    @Test
    fun `gleicher Start und Ende bedeutet aus`() {
        assertFalse(isSleepMinute(at(23, 0), at(22, 0), at(22, 0)))
        assertFalse(isSleepMinute(at(0, 0), at(0, 0), at(0, 0)))
    }

    @Test
    fun `Minuten werden in den Tag geklemmt`() {
        assertTrue(isSleepMinute(-10, at(22, 0), at(7, 0)))
        assertTrue(isSleepMinute(2000, at(22, 0), at(7, 0)))
        assertFalse(isSleepMinute(at(12, 0), -10, -10))
        assertFalse(isSleepMinute(at(12, 0), 0, 0))
    }

    @Test
    fun `nur ein Fenster mit verschiedenen Zeiten ist aktiv`() {
        val off = AppSettings(sleepWindowEnabled = false)
        val invalid = AppSettings(
            sleepWindowEnabled = true,
            sleepStartMinute = at(22, 0),
            sleepEndMinute = at(22, 0),
        )
        val on = AppSettings(
            sleepWindowEnabled = true,
            sleepStartMinute = at(22, 0),
            sleepEndMinute = at(7, 0),
        )

        assertFalse(off.sleepWindowActive)
        assertFalse(invalid.sleepWindowActive)
        assertTrue(on.sleepWindowActive)
    }

    @Test
    fun `Dauer rechnet ueber Mitternacht`() {
        assertEquals(
            9 * 60,
            AppSettings(sleepStartMinute = at(22, 0), sleepEndMinute = at(7, 0))
                .sleepWindowDurationMinutes(),
        )
        assertEquals(
            2 * 60,
            AppSettings(sleepStartMinute = at(13, 0), sleepEndMinute = at(15, 0))
                .sleepWindowDurationMinutes(),
        )
        assertEquals(
            0,
            AppSettings(sleepStartMinute = at(22, 0), sleepEndMinute = at(22, 0))
                .sleepWindowDurationMinutes(),
        )
    }
}
