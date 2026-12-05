package app.atrium.feature.dream

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DreamNightModeTest {

    @Test
    fun lightWakesNightDim() {
        assertFalse(
            dreamNightMode(
                nightDimEnabled = true,
                dark = false,
                bright = true,
                sleeping = false,
                hasLightSensor = true,
                forceAwake = false,
            ),
        )
        assertTrue(
            dreamNightMode(
                nightDimEnabled = true,
                dark = true,
                bright = false,
                sleeping = false,
                hasLightSensor = true,
                forceAwake = false,
            ),
        )
    }

    @Test
    fun lightWakesSleepWindowWhenSensorExists() {
        assertFalse(
            dreamNightMode(
                nightDimEnabled = false,
                dark = false,
                bright = true,
                sleeping = true,
                hasLightSensor = true,
                forceAwake = false,
            ),
        )
        // Nach dem Abdunkeln steht die Uhr sofort wieder, ohne auf die Haltezeit zu warten.
        assertTrue(
            dreamNightMode(
                nightDimEnabled = false,
                dark = false,
                bright = false,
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
                bright = true,
                sleeping = true,
                hasLightSensor = false,
                forceAwake = false,
            ),
        )
        assertFalse(
            dreamNightMode(
                nightDimEnabled = true,
                dark = false,
                bright = true,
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
                bright = false,
                sleeping = true,
                hasLightSensor = true,
                forceAwake = true,
            ),
        )
    }
}
