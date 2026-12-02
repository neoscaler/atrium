package app.atrium.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Night scheme for the 10-foot display: near black, neutral accents instead of default M3 purple.
private val NightDarkScheme = darkColorScheme(
    primary = Color(0xFFE8E8EA),
    onPrimary = Color(0xFF141416),
    primaryContainer = Color(0xFF2A2A2E),
    onPrimaryContainer = Color(0xFFE8E8EA),
    secondaryContainer = Color(0xFF2A2A2E),
    onSecondaryContainer = Color(0xFFE8E8EA),
    background = Color(0xFF0B0B0D),
    surface = Color(0xFF0B0B0D),
    surfaceVariant = Color(0xFF1C1C1F),
    onSurface = Color(0xFFF2F2F4),
    onSurfaceVariant = Color(0xFFB9B9C0),
    outline = Color(0xFF3A3A40),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
)

// Day scheme: the night scheme's grey family inverted — no stock M3 purple,
// the near-black ink stays primary. Composed for readability, not a mechanical invert.
private val DayLightScheme = lightColorScheme(
    primary = Color(0xFF141416),
    onPrimary = Color(0xFFF2F2F4),
    primaryContainer = Color(0xFFE4E4E8),
    onPrimaryContainer = Color(0xFF141416),
    secondaryContainer = Color(0xFFE4E4E8),
    onSecondaryContainer = Color(0xFF141416),
    background = Color(0xFFFBFBFC),
    surface = Color(0xFFFBFBFC),
    surfaceVariant = Color(0xFFECECEE),
    onSurface = Color(0xFF141416),
    onSurfaceVariant = Color(0xFF5F5F68),
    outline = Color(0xFFC6C6CC),
    error = Color(0xFFA8352C),
    onError = Color(0xFFFFFFFF),
)

private val AtriumTypography = Typography(
    displayLarge = TextStyle(
        fontWeight = FontWeight.Light,
        fontSize = 72.sp,
        lineHeight = 80.sp,
        letterSpacing = (-1).sp,
        fontFeatureSettings = "tnum",
    ),
)

@Composable
fun AtriumTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) NightDarkScheme else DayLightScheme,
        typography = AtriumTypography,
        content = content,
    )
}
