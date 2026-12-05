package app.atrium.feature.player

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Acht Positionen, betragsmäßig höchstens 6 dp; nur die Overlays wandern. */
internal val BURN_IN_OFFSETS: List<Pair<Int, Int>> = listOf(
    0 to 0,
    3 to -2,
    6 to 0,
    3 to 2,
    0 to 4,
    -3 to 2,
    -6 to 0,
    -3 to -2,
)

internal const val BURN_IN_MAX_DP = 6
internal const val BURN_IN_STEP_MS = 5 * 60 * 1000L
private const val BURN_IN_TWEEN_MS = 1_200

internal fun burnInOffset(step: Int): Pair<Int, Int> =
    BURN_IN_OFFSETS[Math.floorMod(step, BURN_IN_OFFSETS.size)]

/**
 * Verschiebt nur das Compositing, nie das Layout: Fotos, Ken Burns und Swipe
 * bleiben unberührt. Ausgeschaltet bleibt der Modifier unverändert.
 */
@Composable
fun Modifier.burnInDrift(enabled: Boolean): Modifier {
    if (!enabled) return this
    var step by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(BURN_IN_STEP_MS)
            step++
        }
    }
    val density = LocalDensity.current
    val offset = burnInOffset(step)
    val targetX = with(density) { offset.first.dp.toPx() }
    val targetY = with(density) { offset.second.dp.toPx() }
    val x by animateFloatAsState(targetX, tween(BURN_IN_TWEEN_MS), label = "burnInX")
    val y by animateFloatAsState(targetY, tween(BURN_IN_TWEEN_MS), label = "burnInY")
    return graphicsLayer {
        translationX = x
        translationY = y
    }
}
