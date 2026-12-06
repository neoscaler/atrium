package app.atrium.feature.player

import android.text.format.DateFormat as AndroidDateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.atrium.core.model.ClockFormat
import app.atrium.core.model.clockSuffixPattern
import app.atrium.core.model.clockTimePattern
import app.atrium.core.model.resolvesTo24Hour
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

private const val NIGHT_CLOCK_ALPHA = 0.7f
/** Breite des Ziffernblocks; hält die Uhr bei rund einem Drittel der Fläche. */
private const val NIGHT_CLOCK_WIDTH_SHARE = 0.125f
private const val NIGHT_CLOCK_LINE_HEIGHT = 1.1f
private const val NIGHT_SUFFIX_SHARE = 0.28f
internal val NIGHT_CLOCK_MIN_SIZE = 48.dp
internal val NIGHT_CLOCK_MAX_SIZE = 210.dp

/** Schriftgröße der Nachtuhr aus der Fensterbreite: groß, aber nie über die Fläche hinaus. */
internal fun nightClockSize(width: Dp): Dp =
    (width * NIGHT_CLOCK_WIDTH_SHARE).coerceIn(NIGHT_CLOCK_MIN_SIZE, NIGHT_CLOCK_MAX_SIZE)

/** Nur die Uhrzeit, stark gedimmt, mittig auf Schwarz (Nachtmodus des Screensavers). */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun NightClock(clockFormat: ClockFormat, modifier: Modifier = Modifier) {
    val clock: () -> LocalDateTime = LocalClock.current
    var now by remember { mutableStateOf(clock()) }
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val use24Hour = remember(clockFormat, locale) {
        clockFormat.resolvesTo24Hour(AndroidDateFormat.is24HourFormat(context))
    }
    val formatter = remember(use24Hour, locale) {
        DateTimeFormatter.ofPattern(clockTimePattern(use24Hour), locale)
    }
    val suffixFormatter = remember(use24Hour, locale) {
        clockSuffixPattern(use24Hour)?.let { DateTimeFormatter.ofPattern(it, locale) }
    }
    LaunchedEffect(Unit) {
        while (true) {
            now = clock()
            delay(1_000)
        }
    }
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        // Font scale ausschalten: die Uhr richtet sich nach der Fläche, nicht nach der
        // Systemschriftgröße — sonst schiebt ein großer Accessibility-Wert sie aus dem Bild.
        val density = LocalDensity.current
        val timeSize = with(density) { nightClockSize(maxWidth).toSp() }
        val timeStyle = MaterialTheme.typography.displayLargeEmphasized.copy(
            fontSize = timeSize,
            lineHeight = timeSize * NIGHT_CLOCK_LINE_HEIGHT,
        )
        val suffixStyle = MaterialTheme.typography.headlineLargeEmphasized.copy(
            fontSize = timeSize * NIGHT_SUFFIX_SHARE,
            lineHeight = timeSize * NIGHT_SUFFIX_SHARE * NIGHT_CLOCK_LINE_HEIGHT,
        )
        Row(
            modifier = Modifier.semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = now.format(formatter),
                style = timeStyle,
                color = Color.White.copy(alpha = NIGHT_CLOCK_ALPHA),
                maxLines = 1,
                modifier = Modifier.alignByBaseline(),
            )
            suffixFormatter?.let { suffix ->
                Text(
                    text = now.format(suffix),
                    style = suffixStyle,
                    color = Color.White.copy(alpha = NIGHT_CLOCK_ALPHA),
                    maxLines = 1,
                    modifier = Modifier.alignByBaseline(),
                )
            }
        }
    }
}
