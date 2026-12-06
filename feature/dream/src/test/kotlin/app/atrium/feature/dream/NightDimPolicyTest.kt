package app.atrium.feature.dream

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NightDimPolicyTest {

    private val policy = NightDimPolicy(enterLux = 5f, exitLux = 20f, enterHoldMs = 30_000, exitHoldMs = 10_000)

    @Test
    fun staysBrightAboveEnterThreshold() {
        assertFalse(policy.onLux(50f, 0))
        assertFalse(policy.onLux(6f, 1_000))
    }

    @Test
    fun dimsOnlyAfterTheHoldTime() {
        assertFalse(policy.onLux(4f, 0))
        assertFalse(policy.onLux(4f, 29_000))
        assertTrue(policy.onLux(4f, 30_000))
    }

    @Test
    fun singleBrightFlashDoesNotWake() {
        policy.onLux(2f, 0)
        assertTrue(policy.onLux(2f, 30_000))
        assertTrue(policy.onLux(30f, 31_000))
        assertTrue(policy.onLux(2f, 35_000))
        assertTrue(policy.isDim)
    }

    @Test
    fun wakesOnlyAfterTheHoldTime() {
        policy.onLux(2f, 0)
        assertTrue(policy.onLux(2f, 30_000))
        assertTrue(policy.onLux(25f, 31_000))
        assertTrue(policy.onLux(25f, 40_000))
        assertFalse(policy.onLux(25f, 41_000))
    }

    @Test
    fun flickerAroundThresholdKeepsState() {
        policy.onLux(4f, 0)
        assertTrue(policy.onLux(4f, 30_000))
        // Zwischen den Schwellen zählt weder als dunkel noch als hell.
        assertTrue(policy.onLux(10f, 60_000))
        assertTrue(policy.onLux(10f, 120_000))
        assertTrue(policy.onLux(4f, 180_000))
    }

    @Test
    fun litRoomEndsTheDimWithTheDefaultThresholds() {
        // 10–19 lux is what a normally lit room reads on the tablet sensor.
        val defaults = NightDimPolicy()
        assertFalse(defaults.onLux(3f, 0))
        assertTrue(defaults.onLux(3f, 30_000))
        assertTrue(defaults.onLux(12f, 31_000))
        assertTrue(defaults.onLux(12f, 40_000))
        assertFalse(defaults.onLux(12f, 41_000))
    }

    @Test
    fun brightnessStaysAtTheFloorWithoutLight() {
        assertEquals(NIGHT_BRIGHTNESS_FLOOR, nightBrightness(null), 0.001f)
        assertEquals(NIGHT_BRIGHTNESS_FLOOR, nightBrightness(0f), 0.001f)
        assertEquals(NIGHT_BRIGHTNESS_FLOOR, nightBrightness(1f), 0.001f)
    }

    @Test
    fun brightnessRisesWithAmbientLight() {
        val nightlight = nightBrightness(5f)
        val bedroom = nightBrightness(30f)
        val litRoom = nightBrightness(120f)
        assertTrue(nightlight > NIGHT_BRIGHTNESS_FLOOR)
        assertTrue(bedroom > nightlight)
        assertTrue(litRoom > bedroom)
        assertEquals(NIGHT_BRIGHTNESS_CEILING, nightBrightness(200f), 0.001f)
        assertEquals(NIGHT_BRIGHTNESS_CEILING, nightBrightness(20_000f), 0.001f)
    }
}
