package app.atrium.data.calendar

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InstanceSelectionTest {

    @Test
    fun `drops cancelled and declined instances`() {
        val selection = instanceSelection(emptySet())

        assertTrue(selection.contains("eventStatus != 2"))
        assertTrue(selection.contains("selfAttendeeStatus != 2"))
        assertFalse(selection.contains("calendar_id"))
    }

    @Test
    fun `selected calendars narrow the query`() {
        val selection = instanceSelection(setOf(1L, 4L))

        assertTrue(selection.contains("calendar_id IN (1,4)"))
    }
}
