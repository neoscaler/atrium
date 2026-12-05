package app.atrium.feature.player

import android.text.format.DateFormat as AndroidDateFormat
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.isSpecified
import app.atrium.core.model.ClockFormat
import app.atrium.core.model.clockTimePattern
import app.atrium.core.model.resolvesTo24Hour
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

private const val NIGHT_CLOCK_ALPHA = 0.5f
private const val NIGHT_CLOCK_SCALE = 1.6f

/** Nur die Uhrzeit, stark gedimmt, mittig auf Schwarz (Nachtmodus des Screensavers). */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NightClock(clockFormat: ClockFormat, modifier: Modifier = Modifier) {
    val clock: () -> LocalDateTime = LocalClock.current
    var now by remember { mutableStateOf(clock()) }
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val formatter = remember(clockFormat, locale) {
        val use24Hour = clockFormat.resolvesTo24Hour(AndroidDateFormat.is24HourFormat(context))
        DateTimeFormatter.ofPattern(clockTimePattern(use24Hour), locale)
    }
    LaunchedEffect(Unit) {
        while (true) {
            now = clock()
            delay(1_000)
        }
    }
    val baseStyle = MaterialTheme.typography.displayLargeEmphasized
    Text(
        text = now.format(formatter),
        style = baseStyle.copy(
            fontSize = baseStyle.fontSize * NIGHT_CLOCK_SCALE,
            lineHeight = if (baseStyle.lineHeight.isSpecified) {
                baseStyle.lineHeight * NIGHT_CLOCK_SCALE
            } else {
                baseStyle.lineHeight
            },
        ),
        color = Color.White.copy(alpha = NIGHT_CLOCK_ALPHA),
        modifier = modifier,
    )
}
