package app.atrium.feature.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class BurnInTest {

    @Test
    fun `Offsets bleiben innerhalb von sechs dp`() {
        BURN_IN_OFFSETS.forEach { (x, y) ->
            assertTrue("x=$x", abs(x) <= BURN_IN_MAX_DP)
            assertTrue("y=$y", abs(y) <= BURN_IN_MAX_DP)
        }
    }

    @Test
    fun `acht Positionen sind eindeutig`() {
        assertEquals(8, BURN_IN_OFFSETS.size)
        assertEquals(8, BURN_IN_OFFSETS.toSet().size)
    }

    @Test
    fun `Schritt laeuft deterministisch im Kreis`() {
        assertEquals(BURN_IN_OFFSETS[0], burnInOffset(0))
        assertEquals(BURN_IN_OFFSETS[3], burnInOffset(3))
        assertEquals(BURN_IN_OFFSETS[0], burnInOffset(8))
        assertEquals(BURN_IN_OFFSETS[5], burnInOffset(13))
    }

    @Test
    fun `negative Schritte und grosse Zahlen werfen nicht`() {
        assertEquals(BURN_IN_OFFSETS[7], burnInOffset(-1))
        assertEquals(BURN_IN_OFFSETS[0], burnInOffset(Int.MIN_VALUE))
        assertEquals(BURN_IN_OFFSETS[7], burnInOffset(Int.MAX_VALUE))
    }
}
