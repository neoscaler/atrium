package app.atrium.feature.player

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.abs

private val DotSize = 7.dp
private val PillWidth = 22.dp
private val DotStep = 20.dp
private val TrackWidth = 68.dp
private val TrackHeight = 12.dp

private const val ACTIVE_ALPHA = 0.85f
private const val IDLE_ALPHA = 0.4f

/**
 * Swipe hint shaped like a three-dot pager indicator: the centre dot is a
 * pill, the side dot in the swipe direction grows into the pill while the
 * centre one shrinks. [dragProgress] is the horizontal drag in page units
 * (-1 next, +1 previous); one full page lands the pill on the side dot, so
 * every swipe of the endless feed repeats the same motion. Releasing springs
 * the track back to rest. Drawn on a canvas, so no layout runs per frame.
 */
@Composable
fun SwipeHintIndicator(
    dragProgress: State<Float>,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val offset = animateFloatAsState(
        targetValue = dragProgress.value.coerceIn(-1f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "swipeHint",
    )
    val shiftPx = with(LocalDensity.current) { 10.dp.toPx() }

    Canvas(
        modifier = modifier
            .size(TrackWidth, TrackHeight)
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                },
            ),
    ) {
        val dot = DotSize.toPx()
        val pill = PillWidth.toPx()
        val progress = offset.value
        val magnitude = abs(progress).coerceIn(0f, 1f)
        val dragShift = progress * shiftPx
        val targetSide = if (progress < 0f) 2 else 0
        val radius = CornerRadius(dot / 2f)

        for (i in 0..2) {
            val x = center.x + (i - 1) * DotStep.toPx() + dragShift
            val width = when (i) {
                1 -> lerp(pill, dot, magnitude)
                targetSide -> lerp(dot, pill, magnitude)
                else -> lerp(dot, dot * 0.6f, magnitude)
            }
            val alpha = when (i) {
                1 -> lerp(ACTIVE_ALPHA, IDLE_ALPHA, magnitude)
                targetSide -> lerp(IDLE_ALPHA, ACTIVE_ALPHA, magnitude)
                else -> lerp(IDLE_ALPHA, IDLE_ALPHA * 0.5f, magnitude)
            }
            drawRoundRect(
                color = Color.White.copy(alpha = alpha),
                topLeft = Offset(x - width / 2f, center.y - dot / 2f),
                size = Size(width, dot),
                cornerRadius = radius,
            )
        }
    }
}
