package app.atrium.feature.player

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.unit.IntOffset
import app.atrium.core.model.MediaAsset
import kotlin.math.roundToInt

/**
 * Motion specs for the ambient player. Deliberately few and slow: this is a 24/7
 * wall display, so motion exists only to bridge photo changes (preventing a
 * jarring swap) and to fade the controls hint. Everything animates opacity /
 * translation only — compositor properties, no layout, no per-frame recomposition.
 */

/** Photo-to-photo dissolve: long enough to read as calm, short against the display interval (default 20 s). */
private const val ASSET_TRANSITION_MS = 1_000

/**
 * Lateral drift of the incoming photo, as a fraction of the screen width. Small on
 * purpose: gives manual prev/next a spatial cue without turning the dissolve back
 * into a slide. 0f would be a pure crossfade.
 */
private const val ASSET_DRIFT_FRACTION = 0.03f

/** Controls hint: appears promptly on tap (feedback), fades out gently on the auto-hide timer. */
private const val CONTROLS_ENTER_MS = 300
private const val CONTROLS_EXIT_MS = 500

/**
 * Transition between two assets. [direction]: 1 = forward (next), -1 = back (previous).
 *
 * crossfadeEnabled = false → instant swap, no animation (semantics unchanged).
 *
 * crossfadeEnabled = true → slow dissolve: the incoming photo fades in ON TOP of the
 * outgoing one, which is held at full opacity until the enter animation finishes
 * (ExitTransition.KeepUntilTransitionsFinished). The outgoing content never moves
 * and never fades, so the black root background cannot show through at any point of
 * the transition: a simultaneous fadeOut would let black bleed in wherever the two
 * alphas sum to < 1, and a moving exit would open a gap between the two photos on a
 * cache-miss. The small directional drift is safe for the same reason — the strip it
 * uncovers still shows the kept old photo.
 *
 * No scale-settle on enter: Ken Burns already owns the scale of the incoming photo
 * (see AssetImage); a second scale on the transition layer would multiply with it
 * and fight the organic pan.
 */
fun assetTransitionSpec(
    direction: Int,
    crossfadeEnabled: Boolean,
): AnimatedContentTransitionScope<MediaAsset>.() -> ContentTransform =
    if (!crossfadeEnabled) {
        { EnterTransition.None togetherWith ExitTransition.None }
    } else {
        {
            val fadeSpec = tween<Float>(ASSET_TRANSITION_MS, easing = FastOutSlowInEasing)
            val slideSpec = tween<IntOffset>(ASSET_TRANSITION_MS, easing = FastOutSlowInEasing)
            (
                fadeIn(fadeSpec) +
                    slideInHorizontally(slideSpec) { width ->
                        val sign = if (direction >= 0) 1f else -1f
                        (sign * width * ASSET_DRIFT_FRACTION).roundToInt()
                    }
                ) togetherWith ExitTransition.KeepUntilTransitionsFinished
        }
    }

/**
 * Error panel: short, with a small scale-up — the card is an interruption and gets weight.
 * Tween, not spring: a spring inside AnimatedContent made the headless render
 * unstable (native SIGABRT in the screenshot JVM).
 */
private const val ERROR_ENTER_MS = 260
private const val ERROR_EXIT_MS = 180

val errorPanelEnterTransition: EnterTransition =
    fadeIn(tween(ERROR_ENTER_MS, easing = FastOutSlowInEasing)) +
        scaleIn(
            animationSpec = tween(ERROR_ENTER_MS, easing = FastOutSlowInEasing),
            initialScale = 0.94f,
        )

val errorPanelExitTransition: ExitTransition =
    fadeOut(tween(ERROR_EXIT_MS, easing = FastOutSlowInEasing))

/** Controls hint enter: quick enough to answer a tap. Fade only — it is a hint, not content. */
val controlsEnterTransition: EnterTransition =
    fadeIn(tween(CONTROLS_ENTER_MS, easing = FastOutSlowInEasing))

/**
 * Controls hint exit: slower than enter on purpose — the hide is timer-driven
 * (ambient), not a user response, so a gentle linger reads calm instead of sluggish.
 */
val controlsExitTransition: ExitTransition =
    fadeOut(tween(CONTROLS_EXIT_MS, easing = FastOutSlowInEasing))
