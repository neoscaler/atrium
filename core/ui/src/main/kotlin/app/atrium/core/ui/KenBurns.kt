package app.atrium.core.ui

/**
 * One end of a Ken Burns move. [scale] is applied around the frame center,
 * [panX]/[panY] shift the scaled frame by a fraction of its own size.
 */
data class KenBurnsFraming(
    val scale: Float,
    val panX: Float,
    val panY: Float,
)

data class KenBurnsMove(
    val start: KenBurnsFraming,
    val end: KenBurnsFraming,
)

/**
 * Deterministic camera moves for stills: two framing windows (start and end)
 * that a push, a pull or a drift travels between. The move is chosen from the
 * asset id, so neighbours alternate instead of repeating one template and a
 * returning photo always restarts from the same state.
 *
 * Invariant: at every progress the pan stays inside the overflow the scale
 * creates, so the image can never expose an edge. [MAX_PAN] is that bound at
 * the lowest scale, and no move exceeds it.
 */
object KenBurns {

    /** Lowest scale of any move; also the source of the safe pan bound. */
    const val MIN_SCALE = 1.08f

    /** Half the overflow at [MIN_SCALE]: the largest pan that cannot show an edge. */
    const val MAX_PAN = (MIN_SCALE - 1f) / 2f

    /** Cap: a move stretched over a long display interval reads as a still image. */
    private const val MAX_MOVE_MS = 20_000L

    /** Share of the display interval the move covers before the photo holds. */
    private const val MOVE_SHARE = 0.6f

    private const val MIN_MOVE_MS = 4_000L

    private val MOVES = listOf(
        move(1.08f, 1.28f, 0f, 0.01f, 0.012f, -0.012f),
        move(1.28f, 1.08f, 0.012f, -0.012f, 0f, 0.01f),
        move(1.14f, 1.26f, -0.03f, 0.012f, 0.03f, -0.012f),
        move(1.14f, 1.26f, 0.03f, -0.012f, -0.03f, 0.012f),
        move(1.08f, 1.26f, -0.025f, 0.02f, 0.025f, -0.02f),
        move(1.26f, 1.08f, 0.025f, -0.02f, -0.025f, 0.02f),
        move(1.16f, 1.22f, 0f, 0.03f, 0.014f, -0.03f),
        move(1.16f, 1.22f, 0f, -0.03f, -0.014f, 0.03f),
    )

    fun move(seed: Int): KenBurnsMove = MOVES[(seed and Int.MAX_VALUE) % MOVES.size]

    fun framing(move: KenBurnsMove, progress: Float): KenBurnsFraming {
        val p = progress.coerceIn(0f, 1f)
        return KenBurnsFraming(
            scale = lerp(move.start.scale, move.end.scale, p),
            panX = lerp(move.start.panX, move.end.panX, p),
            panY = lerp(move.start.panY, move.end.panY, p),
        )
    }

    /**
     * How long the camera keeps moving inside a slide. The move finishes early
     * so it stays fast enough to read at the default 30 s interval; at 5 s it
     * fills almost the whole slide.
     */
    fun durationMillis(intervalSeconds: Int): Long {
        val interval = intervalSeconds.coerceAtLeast(1) * 1_000L
        return (interval * MOVE_SHARE).toLong()
            .coerceAtMost(MAX_MOVE_MS)
            .coerceAtLeast(minOf(MIN_MOVE_MS, interval))
    }

    private fun lerp(from: Float, to: Float, fraction: Float) = from + (to - from) * fraction

    private fun move(
        fromScale: Float,
        toScale: Float,
        fromX: Float,
        fromY: Float,
        toX: Float,
        toY: Float,
    ) = KenBurnsMove(
        start = KenBurnsFraming(fromScale, fromX, fromY),
        end = KenBurnsFraming(toScale, toX, toY),
    )
}
