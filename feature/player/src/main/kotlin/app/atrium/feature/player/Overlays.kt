package app.atrium.feature.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.atrium.core.model.MediaAsset
import com.composables.icons.lucide.R as LucideR
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

// Inset-/Abstands-Padding liegt in den Overlay-Reihen in PlayerScreen, nicht hier.
// Overlay-Text immer weiß + Schatten: Fotos sind beliebig hell/dunkel, Theme-Farben reichen nicht.
// Die Scrims in PlayerScreen tragen den Großteil der Lesbarkeit; der Schatten deckt helle Bildstellen ab.

private fun TextStyle.onPhoto() = copy(shadow = Shadow(color = Color.Black.copy(alpha = 0.8f), blurRadius = 12f))

@Composable
fun ClockOverlay(
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1_000)
        }
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = now.format(DateTimeFormatter.ofPattern("HH:mm")),
            style = (if (compact) MaterialTheme.typography.displaySmall else MaterialTheme.typography.displayLarge).onPhoto(),
            color = Color.White,
        )
        Text(
            // Kompakt gekürzt, damit das Datum in der halben Spaltenbreite auf eine Zeile passt
            text = now.format(
                DateTimeFormatter.ofPattern(
                    if (compact) "EEE, d. MMM yyyy" else "EEEE, d. MMMM yyyy",
                    Locale.getDefault(),
                ),
            ),
            style = (if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.titleMedium).onPhoto(),
            color = Color.White.copy(alpha = 0.8f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun MemoryBadgeOverlay(
    asset: MediaAsset,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val years = asset.memoryYears ?: return
    // Dezent: transluzentes Schwarz statt gefüllter Theme-Container, plus Personenname wenn bekannt
    val yearsText = pluralStringResource(R.plurals.memory_years_ago, years, years)
    val name = asset.personNames.firstOrNull()
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Black.copy(alpha = 0.4f),
        contentColor = Color.White,
    ) {
        Text(
            text = if (name != null) "$yearsText · $name" else yearsText,
            style = MaterialTheme.typography.labelLarge.onPhoto(),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ExifOverlay(
    asset: MediaAsset,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    // Kompakt nur die Stadt: "Stadt, Land" würde in der halben Spaltenbreite mittendrin ellipsisieren
    val location = if (compact) {
        asset.city ?: asset.country.orEmpty()
    } else {
        listOfNotNull(asset.city, asset.country).joinToString(", ")
    }
    // Datum nur ohne Memory-Badge — das Badge zeigt dieselbe Info als "vor N Jahren"
    val showDate = asset.memoryYears == null
    val date = asset.takenAt?.take(10)?.let { raw ->
        runCatching {
            LocalDate.parse(raw).format(DateTimeFormatter.ofPattern("d. MMM yyyy", Locale.getDefault()))
        }.getOrDefault(raw)
    }
    if (location.isBlank() && (date == null || !showDate)) return
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.End,
    ) {
        if (location.isNotBlank()) {
            MetadataLine(
                icon = LucideR.drawable.lucide_ic_map_pin,
                text = location,
                style = (if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge).onPhoto(),
                color = Color.White,
                iconSize = if (compact) 16.dp else 18.dp,
            )
        }
        if (date != null && showDate) {
            MetadataLine(
                icon = LucideR.drawable.lucide_ic_calendar_days,
                text = date,
                style = (if (compact) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium).onPhoto(),
                color = Color.White.copy(alpha = 0.8f),
                iconSize = if (compact) 16.dp else 18.dp,
            )
        }
    }
}

@Composable
private fun MetadataLine(
    icon: Int,
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    color: androidx.compose.ui.graphics.Color,
    iconSize: Dp,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(iconSize),
        )
        Text(
            text = text,
            style = style,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun WeatherOverlay(
    weather: app.atrium.core.model.WeatherNow,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val kind = app.atrium.core.model.wmoToKind(weather.weatherCode)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(kind.iconRes()),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(if (compact) 22.dp else 28.dp),
        )
        Text(
            text = "${weather.temperatureC.toInt()}°C",
            style = (if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall).onPhoto(),
            color = Color.White,
        )
    }
}

private fun app.atrium.core.model.WeatherKind.iconRes(): Int = when (this) {
    app.atrium.core.model.WeatherKind.CLEAR -> LucideR.drawable.lucide_ic_sun
    app.atrium.core.model.WeatherKind.MAINLY_CLEAR -> LucideR.drawable.lucide_ic_cloud_sun
    app.atrium.core.model.WeatherKind.PARTLY_CLOUDY -> LucideR.drawable.lucide_ic_cloud_sun
    app.atrium.core.model.WeatherKind.OVERCAST -> LucideR.drawable.lucide_ic_cloud
    app.atrium.core.model.WeatherKind.FOG -> LucideR.drawable.lucide_ic_cloud_fog
    app.atrium.core.model.WeatherKind.DRIZZLE -> LucideR.drawable.lucide_ic_cloud_drizzle
    app.atrium.core.model.WeatherKind.RAIN -> LucideR.drawable.lucide_ic_cloud_rain
    app.atrium.core.model.WeatherKind.SNOW -> LucideR.drawable.lucide_ic_cloud_snow
    app.atrium.core.model.WeatherKind.SHOWERS -> LucideR.drawable.lucide_ic_cloud_rain_wind
    app.atrium.core.model.WeatherKind.THUNDERSTORM -> LucideR.drawable.lucide_ic_cloud_lightning
}
