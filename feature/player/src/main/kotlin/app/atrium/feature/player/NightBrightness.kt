package app.atrium.feature.player

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.Window
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private const val NIGHT_WINDOW_BRIGHTNESS = 0.06f

/**
 * Dimmt das Fenster, solange die Nachtuhr sichtbar ist. Der Override gilt nur für
 * dieses Fenster und fällt beim Verlassen des Players (z. B. Settings) zurück.
 * Im Dream ist der Context ein Service, kein Activity-Fenster — dort regelt der
 * DreamService die Helligkeit selbst.
 */
@Composable
internal fun NightWindowBrightness(active: Boolean) {
    val context = LocalContext.current
    val window = remember(context) { context.findActivity()?.window } ?: return
    DisposableEffect(window) {
        onDispose { window.setScreenBrightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE) }
    }
    LaunchedEffect(window, active) {
        window.setScreenBrightness(
            if (active) {
                NIGHT_WINDOW_BRIGHTNESS
            } else {
                WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            },
        )
    }
}

private fun Window.setScreenBrightness(value: Float) {
    val attributes = attributes
    attributes.screenBrightness = value
    this.attributes = attributes
}

private fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}
