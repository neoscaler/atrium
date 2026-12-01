package app.atrium.feature.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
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
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import app.atrium.core.model.MediaAsset
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

@Composable
fun ClockOverlay(
    modifier: Modifier = Modifier,
) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1_000)
        }
    }
    Column(modifier = modifier.padding(24.dp), horizontalAlignment = Alignment.Start) {
        Text(
            text = now.format(DateTimeFormatter.ofPattern("HH:mm")),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = now.format(DateTimeFormatter.ofPattern("EEEE, d. MMMM yyyy", java.util.Locale.GERMANY)),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun MemoryBadgeOverlay(
    asset: MediaAsset,
    modifier: Modifier = Modifier,
) {
    val badge = asset.memoryBadge ?: return
    Surface(
        modifier = modifier.padding(24.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    ) {
        Text(
            text = badge,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}

@Composable
fun ExifOverlay(
    asset: MediaAsset,
    modifier: Modifier = Modifier,
) {
    val location = listOfNotNull(asset.city, asset.country).joinToString(", ")
    if (location.isBlank()) return
    Row(
        modifier = modifier.padding(24.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = location,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        asset.takenAt?.take(10)?.let { date ->
            Text(
                text = "· $date",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
fun WeatherOverlay(
    weather: app.atrium.core.model.WeatherNow,
    modifier: Modifier = Modifier,
) {
    val kind = app.atrium.core.model.wmoToKind(weather.weatherCode)
    Row(
        modifier = modifier.padding(24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = kind.icon(),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(36.dp),
        )
        Text(
            text = "${weather.temperatureC.toInt()}°C",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

private fun app.atrium.core.model.WeatherKind.icon(): androidx.compose.ui.graphics.vector.ImageVector {
    val icons = androidx.compose.material.icons.Icons.Filled
    return when (this) {
        app.atrium.core.model.WeatherKind.CLEAR -> icons.WbSunny
        app.atrium.core.model.WeatherKind.MAINLY_CLEAR -> icons.WbSunny
        app.atrium.core.model.WeatherKind.PARTLY_CLOUDY -> icons.WbCloudy
        app.atrium.core.model.WeatherKind.OVERCAST -> icons.Cloud
        app.atrium.core.model.WeatherKind.FOG -> icons.WbCloudy
        app.atrium.core.model.WeatherKind.DRIZZLE -> icons.Umbrella
        app.atrium.core.model.WeatherKind.RAIN -> icons.Umbrella
        app.atrium.core.model.WeatherKind.SNOW -> icons.AcUnit
        app.atrium.core.model.WeatherKind.SHOWERS -> icons.Umbrella
        app.atrium.core.model.WeatherKind.THUNDERSTORM -> icons.Thunderstorm
    }
}
