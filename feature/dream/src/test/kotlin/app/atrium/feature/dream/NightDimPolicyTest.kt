package app.atrium.feature.dream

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
    fun brightOnlyAfterTheHoldTime() {
        policy.onLux(25f, 0)
        assertFalse(policy.isBright)
        policy.onLux(25f, 9_999)
        assertFalse(policy.isBright)
        policy.onLux(25f, 10_000)
        assertTrue(policy.isBright)
    }

    @Test
    fun darknessClearsBrightImmediately() {
        policy.onLux(25f, 0)
        policy.onLux(25f, 10_000)
        assertTrue(policy.isBright)
        policy.onLux(2f, 11_000)
        assertFalse(policy.isBright)
    }
}
