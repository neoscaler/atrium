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
}
