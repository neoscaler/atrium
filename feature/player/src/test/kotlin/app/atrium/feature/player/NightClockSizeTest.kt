package app.atrium.feature.player

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NightClockSizeTest {

    @Test
    fun narrowScreenKeepsTheMinimumSize() {
        assertEquals(NIGHT_CLOCK_MIN_SIZE, nightClockSize(320.dp))
    }

    @Test
    fun tabletGetsAboutAThirdOfTheWidth() {
        val size = nightClockSize(1280.dp)
        // Fünf Ziffern laufen rund 2,75 em breit.
        val ink = size.value * 2.75f
        assertTrue(ink / 1280f in 0.28f..0.36f)
    }

    @Test
    fun veryWideScreensAreCapped() {
        assertEquals(NIGHT_CLOCK_MAX_SIZE, nightClockSize(10_000.dp))
    }
}
