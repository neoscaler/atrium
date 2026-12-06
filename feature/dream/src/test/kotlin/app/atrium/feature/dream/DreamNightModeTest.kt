package app.atrium.feature.dream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DreamNightModeTest {

    @Test
    fun lightKeepsNightDimAwake() {
        assertFalse(
            dreamNightMode(
                nightDimEnabled = true,
                dark = false,
                sleeping = false,
                hasLightSensor = true,
                forceAwake = false,
            ),
        )
        assertTrue(
            dreamNightMode(
                nightDimEnabled = true,
                dark = true,
                sleeping = false,
                hasLightSensor = true,
                forceAwake = false,
            ),
        )
    }

    @Test
    fun sleepWindowShowsTheClockWhateverTheLight() {
        // Das Fenster zeigt die Uhr; das Umgebungslicht regelt nur deren Helligkeit.
        assertTrue(
            dreamNightMode(
                nightDimEnabled = false,
                dark = false,
                sleeping = true,
                hasLightSensor = true,
                forceAwake = false,
            ),
        )
        assertTrue(
            dreamNightMode(
                nightDimEnabled = false,
                dark = true,
                sleeping = true,
                hasLightSensor = true,
                forceAwake = false,
            ),
        )
    }

    @Test
    fun sleepWindowStaysTimeBasedWithoutSensor() {
        assertTrue(
            dreamNightMode(
                nightDimEnabled = false,
                dark = false,
                sleeping = true,
                hasLightSensor = false,
                forceAwake = false,
            ),
        )
        assertFalse(
            dreamNightMode(
                nightDimEnabled = true,
                dark = false,
                sleeping = false,
                hasLightSensor = false,
                forceAwake = false,
            ),
        )
    }

    @Test
    fun tapWakesForItsDuration() {
        assertFalse(
            dreamNightMode(
                nightDimEnabled = true,
                dark = true,
                sleeping = true,
                hasLightSensor = true,
                forceAwake = true,
            ),
        )
    }
}
