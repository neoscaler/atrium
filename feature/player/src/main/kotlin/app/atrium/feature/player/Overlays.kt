package app.atrium.feature.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaSourceKind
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

/**
 * Wall clock for the overlay. Screenshots pin it to a fixed instant so goldens
 * do not change every minute.
 */
val LocalClock = staticCompositionLocalOf<() -> LocalDateTime> { { LocalDateTime.now() } }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ClockOverlay(
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val clock: () -> LocalDateTime = LocalClock.current
    var now by remember { mutableStateOf(clock()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = clock()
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
            style = (if (compact) MaterialTheme.typography.displaySmallEmphasized else MaterialTheme.typography.displayLargeEmphasized).onPhoto(),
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
            style = MaterialTheme.typography.bodyMedium
                .copy(fontWeight = FontWeight.Normal)
                .onPhoto(),
            color = Color.White.copy(alpha = 0.8f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Badge für die Herkunft des Assets (Album, Person, Tag, Favorit, Memory, Video).
 * POOL und Memories ohne aktives Memory-Badge rendern nichts. Assets aus den
 * letzten vier Wochen tragen zusätzlich das Aktuelles-Badge.
 */
@Composable
fun SourceBadgeOverlay(
    asset: MediaAsset,
    compact: Boolean,
    showMemory: Boolean,
    showRecent: Boolean,
    modifier: Modifier = Modifier,
) {
    val chips = buildList {
        sourceChip(asset, showMemory)?.let(::add)
        if (showRecent && asset.isRecent) {
            add(BadgeChip(LucideR.drawable.lucide_ic_calendar_clock, stringResource(R.string.source_badge_recent)))
        }
    }
    if (chips.isEmpty()) return

    AnimatedContent(
        targetState = SourceBadgeState(assetId = asset.id, chips = chips),
        transitionSpec = {
            (fadeIn(tween(220)) + slideInVertically { -it / 4 }) togetherWith fadeOut(tween(120))
        },
        label = "sourceBadge",
        modifier = modifier,
    ) { badge ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            badge.chips.forEach { chip -> BadgeSurface(chip, compact) }
        }
    }
}

@Composable
private fun BadgeSurface(chip: BadgeChip, compact: Boolean) {
    // Dezent: transluzentes Schwarz statt gefüllter Theme-Container
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Black.copy(alpha = 0.4f),
        contentColor = Color.White,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(chip.icon),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = chip.text,
                style = MaterialTheme.typography.labelLarge.onPhoto(),
                modifier = Modifier.widthIn(max = if (compact) 200.dp else 300.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun sourceChip(asset: MediaAsset, showMemory: Boolean): BadgeChip? {
    val source = asset.source ?: return null
    val kind = source.kind
    if (kind == MediaSourceKind.POOL) return null
    if (kind == MediaSourceKind.MEMORY && !showMemory) return null

    val text = when (kind) {
        MediaSourceKind.MEMORY -> {
            val years = asset.memoryYears ?: return null
            val yearsText = pluralStringResource(R.plurals.memory_years_ago, years, years)
            val name = asset.personNames.firstOrNull()
            if (name != null) "$yearsText · $name" else yearsText
        }
        MediaSourceKind.FAVORITE -> stringResource(R.string.source_badge_favorite)
        MediaSourceKind.ALBUM -> source.label ?: stringResource(R.string.source_badge_album)
        MediaSourceKind.PERSON -> source.label ?: stringResource(R.string.source_badge_person)
        MediaSourceKind.TAG -> source.label ?: stringResource(R.string.source_badge_tag)
        MediaSourceKind.VIDEO -> stringResource(R.string.source_badge_video)
        MediaSourceKind.POOL -> return null
    }
    return BadgeChip(kind.badgeIcon(), text)
}

internal fun MediaAsset.hasVisibleSourceBadge(showMemory: Boolean, showRecent: Boolean): Boolean {
    if (showRecent && isRecent) return true
    val kind = source?.kind ?: return false
    return when (kind) {
        MediaSourceKind.POOL -> false
        MediaSourceKind.MEMORY -> showMemory && memoryYears != null
        else -> true
    }
}

private data class BadgeChip(val icon: Int, val text: String)

private data class SourceBadgeState(
    val assetId: String,
    val chips: List<BadgeChip>,
)

private fun MediaSourceKind.badgeIcon(): Int = when (this) {
    MediaSourceKind.FAVORITE -> LucideR.drawable.lucide_ic_heart
    MediaSourceKind.ALBUM -> LucideR.drawable.lucide_ic_images
    MediaSourceKind.PERSON -> LucideR.drawable.lucide_ic_user
    MediaSourceKind.TAG -> LucideR.drawable.lucide_ic_tag
    MediaSourceKind.MEMORY -> LucideR.drawable.lucide_ic_sparkles
    MediaSourceKind.VIDEO -> LucideR.drawable.lucide_ic_play
    MediaSourceKind.POOL -> LucideR.drawable.lucide_ic_images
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
    val date = asset.takenAt?.take(10)?.let { raw ->
        runCatching {
            LocalDate.parse(raw).format(DateTimeFormatter.ofPattern("d. MMM yyyy", Locale.getDefault()))
        }.getOrDefault(raw)
    }
    if (location.isBlank() && date == null) return
    // Ort und Datum teilen sich Stil und Deckkraft: keine Zeile wirkt durch
    // Größe oder volles Weiß kräftiger als die andere. Gleiches Maß wie die
    // Uhr-Datumszeile, damit beide Blöcke unten auf derselben Linie enden.
    val metaStyle = MaterialTheme.typography.bodyMedium
        .copy(fontWeight = FontWeight.Normal)
        .onPhoto()
    val metaColor = Color.White.copy(alpha = 0.8f)
    val metaIconSize = if (compact) 16.dp else 18.dp
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.End,
    ) {
        if (location.isNotBlank()) {
            MetadataLine(
                icon = LucideR.drawable.lucide_ic_map_pin,
                text = location,
                style = metaStyle,
                color = metaColor,
                iconSize = metaIconSize,
            )
        }
        if (date != null) {
            MetadataLine(
                icon = LucideR.drawable.lucide_ic_calendar_days,
                text = date,
                style = metaStyle,
                color = metaColor,
                iconSize = metaIconSize,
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
