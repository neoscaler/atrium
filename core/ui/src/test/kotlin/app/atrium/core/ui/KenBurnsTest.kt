package app.atrium.core.ui

import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KenBurnsTest {

    @Test
    fun `pan never leaves the overflow of the current scale`() {
        repeat(64) { i ->
            val move = KenBurns.move(i * 7919)
            repeat(101) { step ->
                val framing = KenBurns.framing(move, step / 100f)
                val room = (framing.scale - 1f) / 2f
                assertTrue(
                    "panX ${framing.panX} outside $room at scale ${framing.scale}",
                    abs(framing.panX) <= room + 1e-4f,
                )
                assertTrue(
                    "panY ${framing.panY} outside $room at scale ${framing.scale}",
                    abs(framing.panY) <= room + 1e-4f,
                )
            }
        }
    }

    @Test
    fun `every move stays above the minimum scale`() {
        repeat(64) { i ->
            val move = KenBurns.move(i)
            assertTrue(move.start.scale >= KenBurns.MIN_SCALE)
            assertTrue(move.end.scale >= KenBurns.MIN_SCALE)
            assertTrue(abs(move.start.panX) <= KenBurns.MAX_PAN)
            assertTrue(abs(move.start.panY) <= KenBurns.MAX_PAN)
            assertTrue(abs(move.end.panX) <= KenBurns.MAX_PAN)
            assertTrue(abs(move.end.panY) <= KenBurns.MAX_PAN)
        }
    }

    @Test
    fun `same asset always gets the same move`() {
        val id = "6f1a2b3c-4d5e-6f70-8192-a3b4c5d6e7f8"
        assertEquals(KenBurns.move(id.hashCode()), KenBurns.move(id.hashCode()))
    }

    @Test
    fun `neighbouring assets rotate through all moves`() {
        val moves = (0 until 64).map { KenBurns.move(it) }.toSet()
        assertEquals(8, moves.size)
    }

    @Test
    fun `framing clamps to the move endpoints`() {
        val move = KenBurns.move(3)
        val start = KenBurns.framing(move, -1f)
        val end = KenBurns.framing(move, 2f)
        assertEquals(move.start.scale, start.scale, 1e-6f)
        assertEquals(move.start.panX, start.panX, 1e-6f)
        assertEquals(move.start.panY, start.panY, 1e-6f)
        assertEquals(move.end.scale, end.scale, 1e-6f)
        assertEquals(move.end.panX, end.panX, 1e-6f)
        assertEquals(move.end.panY, end.panY, 1e-6f)
    }

    @Test
    fun `move ends before a long slide does`() {
        assertEquals(18_000L, KenBurns.durationMillis(30))
        assertEquals(20_000L, KenBurns.durationMillis(600))
        assertEquals(6_000L, KenBurns.durationMillis(10))
        assertEquals(4_000L, KenBurns.durationMillis(5))
    }

    @Test
    fun `move never outlasts the slide`() {
        for (seconds in 1..600) {
            assertTrue(
                "duration ${KenBurns.durationMillis(seconds)} > slide ${seconds}s",
                KenBurns.durationMillis(seconds) <= seconds * 1_000L,
            )
        }
    }
}
