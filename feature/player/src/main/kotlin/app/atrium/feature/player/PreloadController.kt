package app.atrium.feature.player

object PreloadWindow {

    /**
     * Nachbar-Indizes für das Vorladen. Im Paar-Modus (Hochkant-Paar im Querformat) wird
     * eine ganze Seite übersprungen, daher zusätzlich index+2/+3.
     */
    fun indices(index: Int, size: Int, duo: Boolean): List<Int> {
        if (size == 0) return emptyList()
        val candidates = if (duo) {
            listOf(index + 1, index + 2, index + 3, index - 1)
        } else {
            listOf(index - 1, index + 1)
        }
        return candidates.distinct().filter { it in 0 until size && it != index }
    }
}

interface PreloadSink {
    fun enqueue(url: String, width: Int, height: Int): PreloadHandle
}

fun interface PreloadHandle {
    fun cancel()
}

data class PreloadRequest(
    val url: String,
    val width: Int,
    val height: Int,
)

data class PreloadTarget(
    val assetId: String,
    val requests: List<PreloadRequest>,
)

/**
 * Hält genau die aktiven Vorlade-Anfragen der Ziel-Assets. Ein [sync] mit einer neuen
 * Asset-Liste bricht die nicht mehr benötigten Anfragen ab (z. B. nach Settings-Wechsel).
 */
class PreloadController(private val sink: PreloadSink) {

    private data class Entry(val requests: List<PreloadRequest>, val handles: List<PreloadHandle>)

    private val active = mutableMapOf<String, Entry>()

    fun sync(targets: List<PreloadTarget>) {
        val wanted = targets.associateBy { it.assetId }
        // Auch bei gleicher ID neu anfordern, wenn sich die Größen ändern (Rotation, Duo-Modus).
        active.keys
            .filter { id -> wanted[id]?.requests != active.getValue(id).requests }
            .forEach { id -> active.remove(id)?.handles?.cancelAll() }
        targets.forEach { target ->
            if (target.assetId in active) return@forEach
            active[target.assetId] = Entry(
                requests = target.requests,
                handles = target.requests.map { request ->
                    sink.enqueue(request.url, request.width, request.height)
                },
            )
        }
    }

    fun clear() {
        active.values.forEach { it.handles.cancelAll() }
        active.clear()
    }

    private fun List<PreloadHandle>.cancelAll() = forEach { it.cancel() }
}
