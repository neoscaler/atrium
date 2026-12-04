package app.atrium.core.designsystem

import android.content.res.Configuration
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Einzige Breakpoint-Quelle der App. Wird einmal im Host gesetzt (Activity, Dream-Service);
 * Screens lesen nur diesen Wert, nie eigene `screenWidthDp`-Schwellen.
 */
val LocalWindowWidthSizeClass = staticCompositionLocalOf { WindowWidthSizeClass.Compact }

fun widthSizeClassOf(configuration: Configuration): WindowWidthSizeClass =
    when {
        configuration.screenWidthDp < 600 -> WindowWidthSizeClass.Compact
        configuration.screenWidthDp < 840 -> WindowWidthSizeClass.Medium
        else -> WindowWidthSizeClass.Expanded
    }
