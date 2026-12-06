package app.atrium.core.designsystem

import android.content.res.Configuration
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.atrium.core.model.ThemeMode

// Palette taken from the launcher icon (atrium lightwell):
// slate ground #1E2630, cream frame #EFE9DC, amber light core #E2A93B.
private val SlateInk = Color(0xFF1E2630)
private val SlateDeep = Color(0xFF141A22)
private val Cream = Color(0xFFEFE9DC)
private val Amber = Color(0xFFE2A93B)
private val AmberInk = Color(0xFF8C5A00)

// Night scheme for the 10-foot display: slate ground, cream ink, amber light core.
private val NightDarkScheme = darkColorScheme(
    primary = Amber,
    onPrimary = Color(0xFF2A1E00),
    primaryContainer = Color(0xFF4A3712),
    onPrimaryContainer = Color(0xFFF6E2B8),
    inversePrimary = AmberInk,
    secondary = Color(0xFFD6C7A8),
    onSecondary = Color(0xFF2A2415),
    secondaryContainer = Color(0xFF3A3426),
    onSecondaryContainer = Cream,
    tertiary = Color(0xFFC3C8CF),
    onTertiary = SlateInk,
    tertiaryContainer = Color(0xFF2F3944),
    onTertiaryContainer = Color(0xFFDFE3E8),
    background = SlateDeep,
    onBackground = Cream,
    surface = SlateInk,
    onSurface = Cream,
    surfaceVariant = Color(0xFF2A3340),
    onSurfaceVariant = Color(0xFFB9B4A6),
    surfaceTint = Amber,
    surfaceContainerLowest = Color(0xFF10151B),
    surfaceContainerLow = Color(0xFF1A212A),
    surfaceContainer = SlateInk,
    surfaceContainerHigh = Color(0xFF28323D),
    surfaceContainerHighest = Color(0xFF333E4B),
    inverseSurface = Cream,
    inverseOnSurface = SlateInk,
    outline = Color(0xFF4E5A68),
    outlineVariant = Color(0xFF333E4B),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    scrim = Color(0xFF000000),
)

// Day scheme: cream ground, slate ink, amber as a darker ink accent so text stays readable.
private val DayLightScheme = lightColorScheme(
    primary = AmberInk,
    onPrimary = Color(0xFFFFF7E8),
    primaryContainer = Color(0xFFF6E2B8),
    onPrimaryContainer = Color(0xFF2A1E00),
    inversePrimary = Amber,
    secondary = Color(0xFF5C5342),
    onSecondary = Color(0xFFFFF7E8),
    secondaryContainer = Color(0xFFE6D7BC),
    onSecondaryContainer = SlateInk,
    tertiary = Color(0xFF4A5563),
    onTertiary = Color(0xFFFBF8F0),
    tertiaryContainer = Color(0xFFDDE2E8),
    onTertiaryContainer = SlateDeep,
    background = Color(0xFFFBF8F0),
    onBackground = SlateInk,
    surface = Color(0xFFFBF8F0),
    onSurface = SlateInk,
    surfaceVariant = Color(0xFFEFE7D7),
    onSurfaceVariant = Color(0xFF5C5749),
    surfaceTint = AmberInk,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F1E6),
    surfaceContainer = Color(0xFFF0E8D8),
    surfaceContainerHigh = Color(0xFFE9DECB),
    surfaceContainerHighest = Color(0xFFE2D5BE),
    inverseSurface = Color(0xFF2A3340),
    inverseOnSurface = Color(0xFFF6F1E4),
    outline = Color(0xFF8A8374),
    outlineVariant = Color(0xFFD2C7B2),
    error = Color(0xFFA8352C),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    scrim = Color(0xFF000000),
)

// M3 Expressive shape scale: the standard 28 dp extraLarge reads too tight next to
// the larger expressive type, so the top step goes to 32 dp.
private val AtriumShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

// Only the wall clock is overridden, in both display roles: the player sizes the
// clock from the emphasized variant. Every other role — including the remaining
// emphasized variants — comes from the M3 defaults.
private val WallClock = TextStyle(
    fontWeight = FontWeight.Light,
    fontSize = 72.sp,
    lineHeight = 80.sp,
    letterSpacing = (-1).sp,
    fontFeatureSettings = "tnum",
)

private val AtriumTypography = Typography(
    displayLarge = WallClock,
    displayLargeEmphasized = WallClock,
)

fun ThemeMode.isDark(systemDark: Boolean): Boolean = when (this) {
    ThemeMode.SYSTEM -> systemDark
    ThemeMode.DARK -> true
    ThemeMode.LIGHT -> false
}

fun Configuration.isDarkTheme(): Boolean =
    (uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

/**
 * Fensterhintergrund vor dem ersten Compose-Frame. Muss mit values/colors.xml und
 * values-night/colors.xml übereinstimmen.
 */
object AtriumWindowBackground {
    const val LIGHT = 0xFFFBF8F0.toInt()
    const val DARK = 0xFF141A22.toInt()

    fun of(darkTheme: Boolean): Int = if (darkTheme) DARK else LIGHT
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AtriumTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val useDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        useDynamic && darkTheme -> dynamicDarkColorScheme(context)
        useDynamic -> dynamicLightColorScheme(context)
        darkTheme -> NightDarkScheme
        else -> DayLightScheme
    }
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = AtriumShapes,
        typography = AtriumTypography,
        content = content,
    )
}
