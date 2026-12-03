package app.atrium.feature.player

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreloadControllerTest {

    private class FakeSink : PreloadSink {
        val enqueued = mutableListOf<PreloadRequest>()
        val cancelled = mutableListOf<String>()

        override fun enqueue(url: String, width: Int, height: Int): PreloadHandle {
            enqueued += PreloadRequest(url, width, height)
            return PreloadHandle { cancelled += url }
        }
    }

    private fun target(id: String, vararg requests: PreloadRequest) =
        PreloadTarget(id, requests.toList())

    @Test
    fun `Window nimmt beide direkten Nachbarn in der Liste`() {
        assertEquals(listOf(1), PreloadWindow.indices(index = 0, size = 3))
        assertEquals(listOf(2, 0), PreloadWindow.indices(index = 1, size = 3))
        assertEquals(listOf(1), PreloadWindow.indices(index = 2, size = 3))
    }

    @Test
    fun `Window im Paar-Modus springt bis drei nach vorn und eins zurueck`() {
        assertEquals(listOf(1, 2, 3), PreloadWindow.indices(index = 0, size = 10, ahead = 3))
        assertEquals(listOf(6, 7, 8, 4), PreloadWindow.indices(index = 5, size = 10, ahead = 3))
        assertEquals(listOf(8, 9, 6), PreloadWindow.indices(index = 7, size = 10, ahead = 3))
    }

    @Test
    fun `Window waechst beim schnellen Wischen nach vorn und hinten`() {
        assertEquals(
            listOf(6, 7, 8, 9, 4, 3),
            PreloadWindow.indices(index = 5, size = 10, ahead = 6, behind = 2),
        )
    }

    @Test
    fun `Window bleibt bei leerer oder einzelner Liste leer`() {
        assertEquals(emptyList<Int>(), PreloadWindow.indices(index = 0, size = 0))
        assertEquals(emptyList<Int>(), PreloadWindow.indices(index = 0, size = 0, ahead = 3))
        assertEquals(emptyList<Int>(), PreloadWindow.indices(index = 0, size = 1))
        assertEquals(emptyList<Int>(), PreloadWindow.indices(index = 0, size = 1, ahead = 3))
        assertTrue(PreloadWindow.indices(index = 3, size = 5).none { it == 3 })
    }

    @Test
    fun `sync laedt neue Ziele ohne die alten sofort abzubrechen`() {
        val sink = FakeSink()
        val controller = PreloadController(sink)
        val a = PreloadRequest("a", 100, 200)
        val b = PreloadRequest("b", 100, 200)

        controller.sync(listOf(target("A", a), target("B", b)))

        assertEquals(listOf(a, b), sink.enqueued)
        assertTrue(sink.cancelled.isEmpty())

        controller.sync(listOf(target("A", a)))

        assertEquals(listOf(a, b), sink.enqueued)
        assertTrue(sink.cancelled.isEmpty())
    }

    @Test
    fun `Ziel ausserhalb des Fensters wird erst nach der Karenz abgebrochen`() {
        val sink = FakeSink()
        val controller = PreloadController(sink, retainSlides = 1)
        val a = PreloadRequest("a", 100, 200)
        val b = PreloadRequest("b", 100, 200)

        controller.sync(listOf(target("A", a), target("B", b)))
        controller.sync(listOf(target("A", a)))
        assertTrue(sink.cancelled.isEmpty())

        controller.sync(listOf(target("A", a)))
        assertEquals(listOf("b"), sink.cancelled)
    }

    @Test
    fun `Wiedereinstieg ins Fenster fordert erneut an`() {
        val sink = FakeSink()
        val controller = PreloadController(sink)
        val a = PreloadRequest("a", 100, 200)
        val b = PreloadRequest("b", 100, 200)

        controller.sync(listOf(target("A", a), target("B", b)))
        controller.sync(listOf(target("A", a)))
        controller.sync(listOf(target("A", a), target("B", b)))

        assertEquals(listOf(a, b, b), sink.enqueued)
        assertEquals(listOf("b"), sink.cancelled)
    }

    @Test
    fun `sync laedt aktive Ziele mit gleichen Groessen nicht erneut`() {
        val sink = FakeSink()
        val controller = PreloadController(sink)

        controller.sync(listOf(target("A", PreloadRequest("a", 100, 200))))
        controller.sync(listOf(target("A", PreloadRequest("a", 100, 200))))

        assertEquals(listOf(PreloadRequest("a", 100, 200)), sink.enqueued)
        assertTrue(sink.cancelled.isEmpty())
    }

    @Test
    fun `sync laedt bei geaenderten Groessen neu und bricht die alten ab`() {
        val sink = FakeSink()
        val controller = PreloadController(sink)

        controller.sync(listOf(target("A", PreloadRequest("a", 100, 200))))
        controller.sync(
            listOf(
                target(
                    "A",
                    PreloadRequest("a", 200, 400),
                    PreloadRequest("a", 100, 400),
                ),
            ),
        )

        assertEquals(
            listOf(
                PreloadRequest("a", 100, 200),
                PreloadRequest("a", 200, 400),
                PreloadRequest("a", 100, 400),
            ),
            sink.enqueued,
        )
        assertEquals(listOf("a"), sink.cancelled)
    }

    @Test
    fun `clear bricht alle Anfragen ab`() {
        val sink = FakeSink()
        val controller = PreloadController(sink)

        controller.sync(
            listOf(
                target(
                    "A",
                    PreloadRequest("a", 100, 200),
                    PreloadRequest("a", 50, 200),
                ),
                target("B", PreloadRequest("b", 100, 200)),
            ),
        )
        controller.clear()

        assertEquals(listOf("a", "a", "b"), sink.cancelled)

        controller.clear()
        assertEquals(listOf("a", "a", "b"), sink.cancelled)
    }
}
