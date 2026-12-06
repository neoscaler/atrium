package app.atrium.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockFormatTest {

    @Test
    fun autoFollowsDeviceSetting() {
        assertTrue(ClockFormat.AUTO.resolvesTo24Hour(deviceUses24Hour = true))
        assertFalse(ClockFormat.AUTO.resolvesTo24Hour(deviceUses24Hour = false))
    }

    @Test
    fun explicitFormatsIgnoreDeviceSetting() {
        assertTrue(ClockFormat.H24.resolvesTo24Hour(deviceUses24Hour = false))
        assertFalse(ClockFormat.H12.resolvesTo24Hour(deviceUses24Hour = true))
    }

    @Test
    fun patternsMatchResolvedFormat() {
        assertEquals("HH:mm", clockTimePattern(use24Hour = true))
        assertEquals("h:mm", clockTimePattern(use24Hour = false))
        assertNull(clockSuffixPattern(use24Hour = true))
        assertEquals("a", clockSuffixPattern(use24Hour = false))
    }
}
