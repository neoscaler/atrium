package app.atrium.feature.player

object PreloadWindow {

    /**
     * Indizes für das Vorladen: [ahead] Slides vorwärts, [behind] zurück.
     * Beim schnellen Wischen wächst das Fenster in Wischrichtung, damit auch
     * der übernächste Slide schon dekodiert ist; danach fällt es wieder auf
     * die Nachbarn zurück.
     */
    fun indices(index: Int, size: Int, ahead: Int = 1, behind: Int = 1): List<Int> {
        if (size == 0) return emptyList()
        val forward = (1..ahead).map { index + it }
        val backward = (1..behind).map { index - it }
        return (forward + backward).distinct().filter { it in 0 until size }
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
 * Hält die Vorlade-Anfragen der zuletzt besuchten Slides. Anfragen, die das Fenster
 * verlassen, laufen weiter und werden erst nach [retainSlides] weiteren Wechseln
 * abgebrochen: beim schnellen Hin- und Herwischen würde ein sofortiger Abbruch die
 * gerade benötigte Anfrage töten und der Slide bliebe schwarz.
 */
class PreloadController(
    private val sink: PreloadSink,
    private val retainSlides: Int = 3,
) {

    private data class Entry(
        val requests: List<PreloadRequest>,
        val handles: List<PreloadHandle>,
        var slide: Long,
    )

    private val active = LinkedHashMap<String, Entry>()
    private var slide = 0L

    fun sync(targets: List<PreloadTarget>) {
        slide++
        targets.forEach { target ->
            val existing = active[target.assetId]
            when {
                existing == null -> active[target.assetId] = enqueue(target)
                existing.requests != target.requests -> {
                    existing.cancel()
                    active[target.assetId] = enqueue(target)
                }
                // Wieder im Fenster: die Anfrage kann inzwischen aus dem Memory-Cache
                // verdrängt worden sein, also neu anfordern.
                existing.slide != slide - 1 -> {
                    existing.cancel()
                    active[target.assetId] = enqueue(target)
                }
                else -> existing.slide = slide
            }
        }
        val wanted = targets.mapTo(HashSet(targets.size)) { it.assetId }
        active.entries
            .filter { it.key !in wanted && slide - it.value.slide > retainSlides }
            .forEach { active.remove(it.key)?.cancel() }
    }

    fun clear() {
        active.values.forEach { it.cancel() }
        active.clear()
    }

    private fun enqueue(target: PreloadTarget): Entry = Entry(
        requests = target.requests,
        handles = target.requests.map { sink.enqueue(it.url, it.width, it.height) },
        slide = slide,
    )

    private fun Entry.cancel() = handles.forEach { it.cancel() }
}
