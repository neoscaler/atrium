package app.atrium.core.designsystem

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Einzige Breakpoint-Quelle der App. Wird einmal im Activity-Root gesetzt; Screens lesen
 * nur noch diesen Wert, nie eigene `screenWidthDp`-Schwellen.
 */
val LocalWindowWidthSizeClass = staticCompositionLocalOf { WindowWidthSizeClass.Compact }
