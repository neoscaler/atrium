package app.atrium.feature.player

import android.text.format.DateFormat as AndroidDateFormat
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.atrium.core.model.ClockFormat
import app.atrium.core.model.CalendarEvent
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaSourceKind
import app.atrium.core.model.TemperatureUnit
import app.atrium.core.model.WeatherNow
import app.atrium.core.model.allDayEnd
import app.atrium.core.model.allDayStart
import app.atrium.core.model.clockSuffixPattern
import app.atrium.core.model.clockTimePattern
import app.atrium.core.model.formatTemperature
import app.atrium.core.model.priorityTimedEvents
import app.atrium.core.model.resolvesTo24Hour
import app.atrium.core.model.upcomingEvents
import com.composables.icons.lucide.R as LucideR
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.delay

// Inset-/Abstands-Padding liegt in den Overlay-Reihen in PlayerScreen, nicht hier.
// Overlay-Text immer weiß + Schatten: Fotos sind beliebig hell/dunkel, Theme-Farben reichen nicht.
// Die Scrims in PlayerScreen tragen den Großteil der Lesbarkeit; der Schatten deckt helle Bildstellen ab.

/** Drei Stufen, damit große Tablets (Expanded) eine Stufe über Duo-Zellen und Medium liegen. */
enum class OverlaySize { Compact, Regular, Large }

private const val LARGE_CLOCK_SCALE = 1.25f

// 12:08 ist in beiden Mustern (HH:mm wie h:mm) die breiteste Uhrzeit.
private val WIDEST_CLOCK_INSTANT: LocalDateTime = LocalDateTime.of(2000, 1, 1, 12, 8)

private fun TextStyle.onPhoto() = copy(shadow = Shadow(color = Color.Black.copy(alpha = 0.8f), blurRadius = 12f))

private fun TextStyle.scaled(factor: Float): TextStyle = copy(
    fontSize = fontSize * factor,
    lineHeight = if (lineHeight != TextUnit.Unspecified) lineHeight * factor else lineHeight,
)

// Tabellenziffern auf allen Stufen: gleich breite Ziffern halten die Uhr beim
// Minutenwechsel still und machen den Vorhalteplatz vor dem Wetter exakt.
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OverlaySize.clockStyle(): TextStyle = when (this) {
    OverlaySize.Compact -> MaterialTheme.typography.displaySmallEmphasized
    OverlaySize.Regular -> MaterialTheme.typography.displayLargeEmphasized
    OverlaySize.Large -> MaterialTheme.typography.displayLargeEmphasized.scaled(LARGE_CLOCK_SCALE)
}.copy(fontFeatureSettings = "tnum").onPhoto()

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OverlaySize.clockSuffixStyle(): TextStyle = when (this) {
    OverlaySize.Compact -> MaterialTheme.typography.titleMediumEmphasized
    OverlaySize.Regular -> MaterialTheme.typography.headlineSmallEmphasized
    OverlaySize.Large -> MaterialTheme.typography.headlineMediumEmphasized
}.onPhoto()

// Wetter ist ein Wert, kein Zeit-Suffix: halbe Uhrhöhe statt AM/PM-Niveau. Die
// nicht-emphasized Rollen lassen die leichte Uhr die schwerste Schrift behalten.
@Composable
private fun OverlaySize.weatherStyle(): TextStyle = when (this) {
    OverlaySize.Compact -> MaterialTheme.typography.titleMedium
    OverlaySize.Regular -> MaterialTheme.typography.displaySmall
    OverlaySize.Large -> MaterialTheme.typography.displayMedium
}.onPhoto()

@Composable
private fun OverlaySize.metaStyle(): TextStyle = when (this) {
    OverlaySize.Compact, OverlaySize.Regular -> MaterialTheme.typography.bodyMedium
    OverlaySize.Large -> MaterialTheme.typography.bodyLarge
}.copy(fontWeight = FontWeight.Normal).onPhoto()

private val OverlaySize.metaIconSize: Dp
    get() = when (this) {
        OverlaySize.Compact -> 16.dp
        OverlaySize.Regular -> 18.dp
        OverlaySize.Large -> 22.dp
    }

/**
 * Unterkante der letzten EXIF-Zeile an die Uhr-Baseline ziehen. Beide Schriften
 * haben unterschiedliche Unterlängen; reines Bottom-Alignment lässt die
 * kleinere Zeile tiefer hängen.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun exifBottomLift(clockSize: OverlaySize, exifSize: OverlaySize): Dp {
    val measurer = rememberTextMeasurer()
    val clock = measurer.measure(AnnotatedString("0"), style = clockSize.clockStyle())
    val meta = measurer.measure(AnnotatedString("0"), style = exifSize.metaStyle())
    val clockDrop = clock.size.height - clock.firstBaseline
    val metaDrop = meta.size.height - meta.firstBaseline
    return with(LocalDensity.current) { (clockDrop - metaDrop).coerceAtLeast(0f).toDp() }
}

/**
 * Wall clock for the overlay. Screenshots pin it to a fixed instant so goldens
 * do not change every minute. Bewusst neben dem Wetter: die obere rechte Ecke
 * gehört der Terminkarte und System-Overlays (z. B. dem Cast-Symbol im Pixel-Tablet-Hub-Modus).
 */
val LocalClock = staticCompositionLocalOf<() -> LocalDateTime> { { LocalDateTime.now() } }

@Composable
fun ClockOverlay(
    size: OverlaySize,
    weather: WeatherNow?,
    showClock: Boolean,
    temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    clockFormat: ClockFormat = ClockFormat.AUTO,
    dateSize: OverlaySize = size,
    modifier: Modifier = Modifier,
) {
    val clock: () -> LocalDateTime = LocalClock.current
    var now by remember { mutableStateOf(clock()) }
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val use24Hour = remember(clockFormat, locale) {
        clockFormat.resolvesTo24Hour(AndroidDateFormat.is24HourFormat(context))
    }
    val timeFormatter = remember(use24Hour, locale) {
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
    val clockStyle = size.clockStyle()
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    // 12h "h:mm" ist für 1–9 Uhr eine Ziffer schmaler als "12:08"; ohne Ausgleich
    // wandert das Wetter zur vollen Stunde. Der Suffix bleibt an der Uhr, die
    // Lücke wächst stattdessen hinter ihm.
    val widestTime = measurer.measure(
        AnnotatedString(WIDEST_CLOCK_INSTANT.format(timeFormatter)),
        style = clockStyle,
    ).size.width
    // Die Ziffern tragen links eine Vorbreite; ohne Ausgleich beginnt das Datum
    // sichtbar vor der Zeit. Rund 4,5 % der Zifferngröße entspricht ihr.
    val dateInset = with(density) { clockStyle.fontSize.toDp() } * 0.045f
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(
            if (size == OverlaySize.Large) 4.dp else 2.dp,
        ),
    ) {
        if (showClock) {
            Text(
                // Kurzformat: der Wochentag bleibt schmaler als die Uhr darunter.
                text = now.format(
                    DateTimeFormatter.ofPattern("EEE, d. MMM", Locale.getDefault()),
                ),
                style = dateSize.metaStyle(),
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = dateInset),
            )
        }
        // Grundlinie statt Unterkante: kleinere Wetter-Schrift muss auf der Uhr-Baseline sitzen,
        // sonst rutscht sie durch die unterschiedlichen Zeilenhöhen optisch nach unten.
        // Der AM/PM-Suffix klebt an der Uhr, nur das Wetter bekommt Luft.
        Row(
            modifier = Modifier.semantics(mergeDescendants = true) {},
        ) {
            if (showClock) {
                val timeText = now.format(timeFormatter)
                Text(
                    text = timeText,
                    style = clockStyle,
                    color = Color.White,
                    maxLines = 1,
                    modifier = Modifier.alignByBaseline(),
                )
                suffixFormatter?.let { formatter ->
                    Text(
                        text = now.format(formatter),
                        style = size.clockSuffixStyle(),
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier
                            .alignByBaseline()
                            .padding(
                                start = when (size) {
                                    OverlaySize.Compact -> 2.dp
                                    OverlaySize.Regular -> 3.dp
                                    OverlaySize.Large -> 4.dp
                                },
                            ),
                    )
                }
                val reserve = (
                    widestTime -
                        measurer.measure(AnnotatedString(timeText), style = clockStyle).size.width
                    ).coerceAtLeast(0)
                if (reserve > 0) {
                    Spacer(Modifier.width(with(density) { reserve.toDp() }))
                }
            }
            if (weather != null) {
                WeatherOverlay(
                    weather = weather,
                    size = size,
                    temperatureUnit = temperatureUnit,
                    modifier = Modifier
                        .alignByBaseline()
                        .padding(
                            start = when (size) {
                                OverlaySize.Compact -> 16.dp
                                OverlaySize.Regular -> 24.dp
                                OverlaySize.Large -> 32.dp
                            },
                        ),
                )
            }
        }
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
    size: OverlaySize,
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
            badge.chips.forEach { chip -> BadgeSurface(chip, size) }
        }
    }
}

@Composable
private fun BadgeSurface(chip: BadgeChip, size: OverlaySize) {
    // Dezent: transluzentes Schwarz statt gefüllter Theme-Container
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Black.copy(alpha = 0.4f),
        contentColor = Color.White,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (size == OverlaySize.Large) 18.dp else 14.dp,
                vertical = if (size == OverlaySize.Large) 12.dp else 9.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(chip.icon),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(if (size == OverlaySize.Large) 20.dp else 16.dp),
            )
            Text(
                text = chip.text,
                style = when (size) {
                    OverlaySize.Compact, OverlaySize.Regular -> MaterialTheme.typography.labelLarge
                    OverlaySize.Large -> MaterialTheme.typography.bodyLarge
                }.onPhoto(),
                modifier = Modifier.widthIn(
                    max = when (size) {
                        OverlaySize.Compact -> 200.dp
                        OverlaySize.Regular -> 300.dp
                        OverlaySize.Large -> 380.dp
                    },
                ),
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
    size: OverlaySize,
    showLocationDate: Boolean = true,
    showPeople: Boolean = false,
    showCamera: Boolean = false,
    showDescription: Boolean = false,
    modifier: Modifier = Modifier,
) {
    // Kompakt nur die Stadt: "Stadt, Land" würde in der halben Spaltenbreite mittendrin ellipsisieren
    val location = if (size == OverlaySize.Compact) {
        asset.city ?: asset.country.orEmpty()
    } else {
        listOfNotNull(asset.city, asset.country).joinToString(", ")
    }
    val date = asset.takenAt?.take(10)?.let { raw ->
        runCatching {
            LocalDate.parse(raw).format(DateTimeFormatter.ofPattern("d. MMM yyyy", Locale.getDefault()))
        }.getOrDefault(raw)
    }
    val people = asset.personNames.takeIf { it.isNotEmpty() }?.let { names ->
        if (names.size <= MAX_PEOPLE_NAMES) {
            names.joinToString(", ")
        } else {
            names.take(MAX_PEOPLE_NAMES).joinToString(", ") +
                " " + stringResource(R.string.player_people_more, names.size - MAX_PEOPLE_NAMES)
        }
    }
    // Beschreibung gewinnt gegen die Kamera; beide teilen sich eine Zeile.
    val description = asset.description
    val camera = asset.camera
    val detail = if (showDescription && description != null) {
        description
    } else if (showCamera) {
        camera
    } else {
        null
    }
    val detailIcon = if (showDescription && description != null) {
        LucideR.drawable.lucide_ic_text_quote
    } else {
        LucideR.drawable.lucide_ic_camera
    }
    val lines = buildList {
        if (showLocationDate && location.isNotBlank()) {
            add(OverlayLine(LucideR.drawable.lucide_ic_map_pin, location))
        }
        if (showLocationDate && date != null) {
            add(OverlayLine(LucideR.drawable.lucide_ic_calendar_days, date))
        }
        if (size == OverlaySize.Compact) {
            // Duo-Zellen und Phone: höchstens eine Zusatzzeile.
            val extra = when {
                detail != null -> OverlayLine(detailIcon, detail)
                showPeople -> people?.let { OverlayLine(LucideR.drawable.lucide_ic_user, it) }
                else -> null
            }
            if (extra != null) add(extra)
        } else {
            if (showPeople && people != null) {
                add(OverlayLine(LucideR.drawable.lucide_ic_user, people))
            }
            if (detail != null) {
                add(OverlayLine(detailIcon, detail))
            }
        }
    }
    if (lines.isEmpty()) return
    // Ort und Datum teilen sich Stil und Deckkraft: keine Zeile wirkt durch
    // Größe oder volles Weiß kräftiger als die andere. Gleiches Maß wie die
    // Uhr-Datumszeile; die Grundlinie der letzten Zeile gleicht der Player an.
    val metaStyle = size.metaStyle()
    val metaColor = Color.White.copy(alpha = 0.9f)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.End,
    ) {
        lines.forEach { line ->
            MetadataLine(
                icon = line.icon,
                text = line.text,
                style = metaStyle,
                color = metaColor,
                iconSize = size.metaIconSize,
            )
        }
    }
}

private data class OverlayLine(val icon: Int, val text: String)

private const val MAX_PEOPLE_NAMES = 3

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
    weather: WeatherNow,
    size: OverlaySize,
    temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    modifier: Modifier = Modifier,
) {
    val kind = app.atrium.core.model.wmoToKind(weather.weatherCode)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(
            when (size) {
                OverlaySize.Compact -> 6.dp
                OverlaySize.Regular -> 10.dp
                OverlaySize.Large -> 12.dp
            },
        ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(kind.iconRes(weather.isDay)),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(
                when (size) {
                    OverlaySize.Compact -> 18.dp
                    OverlaySize.Regular -> 30.dp
                    OverlaySize.Large -> 36.dp
                },
            ),
        )
        Text(
            // Nur Gradzahl + Gradzeichen, Einheit kommt aus der Geräteregion (Auto) oder Settings
            text = formatTemperature(weather.temperatureC, temperatureUnit),
            style = size.weatherStyle(),
            color = Color.White,
        )
    }
}

/**
 * Terminkarte: der nächste Termin steht offen, weitere Karten aus den nächsten
 * 24 Stunden stecken gestapelt dahinter und lassen sich per Wischen durchblättern.
 * Der Takt liegt hier, damit eine Karte von selbst verschwindet, wenn ihr Termin
 * endet; die Auswahl selbst bleibt reine Logik in [upcomingEvents].
 */
@Composable
fun CalendarOverlay(
    events: List<CalendarEvent>,
    size: OverlaySize,
    maxEvents: Int,
    hideTitles: Boolean,
    clockFormat: ClockFormat = ClockFormat.AUTO,
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val clock: () -> LocalDateTime = LocalClock.current
    var now by remember { mutableStateOf(clock()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = clock()
            delay(30_000)
        }
    }
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val use24Hour = remember(clockFormat, locale) {
        clockFormat.resolvesTo24Hour(AndroidDateFormat.is24HourFormat(context))
    }
    val timeFormatter = remember(use24Hour, locale) {
        DateTimeFormatter.ofPattern(clockTimePattern(use24Hour), locale)
    }
    val dateFormatter = remember(locale) {
        DateTimeFormatter.ofPattern("EEE, d. MMM", locale)
    }
    val weekdayFormatter = remember(locale) {
        DateTimeFormatter.ofPattern("EEE", locale)
    }
    val zone = remember { ZoneId.systemDefault() }
    val instant = now.atZone(zone).toInstant()
    val upcoming = upcomingEvents(
        events = events,
        now = instant,
        until = instant.plus(Duration.ofHours(CALENDAR_CARD_WINDOW_HOURS)),
        zone = zone,
        max = maxEvents,
    )
    if (upcoming.isEmpty()) return

    val allDayText = stringResource(R.string.calendar_all_day)
    val allDayUntilFormat = stringResource(R.string.calendar_all_day_until)
    val allDayRangeFormat = stringResource(R.string.calendar_all_day_range)
    val today = now.toLocalDate()
    val rows = upcoming.map { event ->
        val startDay = event.allDayStart
        val date = if (startDay != null) {
            val lastDay = (event.allDayEnd ?: startDay.plusDays(1)).minusDays(1)
            when {
                !startDay.isAfter(today) -> {
                    if (lastDay == today) {
                        today.format(dateFormatter)
                    } else {
                        allDayUntilFormat.format(lastDay.format(weekdayFormatter))
                    }
                }
                startDay == lastDay -> startDay.format(dateFormatter)
                else -> allDayRangeFormat.format(
                    startDay.format(weekdayFormatter),
                    lastDay.format(weekdayFormatter),
                )
            }
        } else {
            event.start.atZone(zone).toLocalDate().format(dateFormatter)
        }
        val time = if (startDay != null) {
            allDayText
        } else {
            event.start.atZone(zone).format(timeFormatter)
        }
        CalendarCardRow(
            id = event.id,
            date = date,
            time = time,
            title = if (hideTitles) null else event.title,
            allDay = startDay != null,
        )
    }

    var selectedId by remember { mutableStateOf(rows.first().id) }
    val selectedIndex = rows.indexOfFirst { it.id == selectedId }.takeIf { it >= 0 } ?: 0
    val rowIds = rows.map { it.id }
    val priorityIds = priorityTimedEvents(upcoming, instant).mapTo(HashSet()) { it.id }
    val rotatingIds = if (priorityIds.isEmpty()) {
        rowIds
    } else {
        rowIds.filter { it in priorityIds }
    }
    LaunchedEffect(rowIds) {
        if (selectedId !in rowIds) selectedId = rowIds.first()
    }
    LaunchedEffect(rowIds, selectedId) {
        if (rotatingIds.size <= 1) return@LaunchedEffect
        delay(CALENDAR_ROTATE_MS)
        val current = rotatingIds.indexOf(selectedId)
        if (current >= 0) {
            selectedId = rotatingIds[(current + 1) % rotatingIds.size]
        }
    }

    CalendarCardStack(
        current = rows[selectedIndex],
        position = selectedIndex,
        totalCount = rows.size,
        canPrevious = rows.size > 1,
        canNext = rows.size > 1,
        size = size,
        onNext = {
            if (rows.size > 1) {
                selectedId = rows[(selectedIndex + 1) % rows.size].id
            }
        },
        onPrevious = {
            if (rows.size > 1) {
                selectedId = rows[(selectedIndex - 1 + rows.size) % rows.size].id
            }
        },
        onDismiss = onDismiss,
        modifier = modifier,
    )
}

private data class CalendarCardRow(
    val id: Long,
    val date: String,
    val time: String,
    val title: String?,
    val allDay: Boolean,
)

private const val CALENDAR_CARD_WINDOW_HOURS = 24L
private const val CALENDAR_ROTATE_MS = 60 * 60 * 1000L
private val CALENDAR_SWIPE_THRESHOLD = 48.dp
private val CALENDAR_SWIPE_VELOCITY_THRESHOLD = 420.dp
private val CALENDAR_SWIPE_OUT = 140.dp
private val CALENDAR_DRAG_VISUAL = 24.dp
private val CALENDAR_PEEK_HINT = 4.dp
private val CALENDAR_DISMISS_MARGIN = 96.dp
private const val CALENDAR_DISMISS_ANIM_MS = 180

@Composable
private fun CalendarCardStack(
    current: CalendarCardRow,
    position: Int,
    totalCount: Int,
    canPrevious: Boolean,
    canNext: Boolean,
    size: OverlaySize,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val shape = MaterialTheme.shapes.extraLarge
    val cardWidth = when (size) {
        OverlaySize.Compact -> 260.dp
        OverlaySize.Regular -> 300.dp
        OverlaySize.Large -> 352.dp
    }
    val peek = when (size) {
        OverlaySize.Compact -> 12.dp
        OverlaySize.Regular -> 15.dp
        OverlaySize.Large -> 18.dp
    }
    val layerInset = when (size) {
        OverlaySize.Compact -> 6.dp
        OverlaySize.Regular -> 8.dp
        OverlaySize.Large -> 10.dp
    }
    val behindCount = if (totalCount > 1) totalCount - 1 else 0
    var dismissing by remember { mutableStateOf(false) }
    val swipeEnabled = (canPrevious || canNext) && !dismissing
    val stackPeek by animateDpAsState(
        targetValue = peek * behindCount,
        label = "calendarStackPeek",
    )
    val thresholdPx = with(density) { CALENDAR_SWIPE_THRESHOLD.toPx() }
    val velocityThresholdPx = with(density) { CALENDAR_SWIPE_VELOCITY_THRESHOLD.toPx() }
    val swipeOutPx = with(density) { CALENDAR_SWIPE_OUT.toPx() }
    val peekPx = with(density) { peek.toPx() }
    val visualLimitPx = with(density) { CALENDAR_DRAG_VISUAL.toPx() }
    val hintPx = with(density) { CALENDAR_PEEK_HINT.toPx() }
    val dismissDistancePx = with(density) { (cardWidth + CALENDAR_DISMISS_MARGIN).toPx() }
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var dismissOffset by remember { mutableFloatStateOf(0f) }
    var cardHeightPx by remember { mutableIntStateOf(0) }
    var hasSwiped by remember { mutableStateOf(false) }
    var swipeDirection by remember { mutableIntStateOf(1) }
    val cardHeight = with(density) { cardHeightPx.toDp() }
    val hintLift = remember { Animatable(0f) }
    val settleSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()

    LaunchedEffect(swipeEnabled, hasSwiped) {
        if (swipeEnabled && !hasSwiped) {
            try {
                hintLift.animateTo(hintPx, tween(80))
                hintLift.animateTo(0f, tween(100))
            } finally {
                hintLift.snapTo(0f)
            }
        }
    }

    val dragState = rememberDraggableState { delta ->
        dragOffset = (dragOffset + delta).coerceIn(-swipeOutPx, swipeOutPx)
    }
    val dismissDragState = rememberDraggableState { delta ->
        if (!dismissing) {
            dismissOffset = (dismissOffset + delta).coerceAtLeast(0f)
        }
    }
    val dragFraction = (dragOffset / swipeOutPx).coerceIn(-1f, 1f)
    val visualOffset = dragFraction * visualLimitPx
    val upProgress = (-dragFraction).coerceIn(0f, 1f)
    val dragMagnitude = abs(dragFraction)

    val nextLabel = stringResource(R.string.calendar_next_event)
    val previousLabel = stringResource(R.string.calendar_previous_event)
    val cardSemantics = Modifier.semantics(mergeDescendants = true) {
        customActions = buildList {
            if (canNext) {
                add(
                    CustomAccessibilityAction(nextLabel) {
                        onNext()
                        true
                    },
                )
            }
            if (canPrevious) {
                add(
                    CustomAccessibilityAction(previousLabel) {
                        onPrevious()
                        true
                    },
                )
            }
        }
    }

    Box(
        modifier = modifier
            .width(cardWidth)
            .graphicsLayer { translationX = dismissOffset }
            .draggable(
                state = dismissDragState,
                orientation = Orientation.Horizontal,
                enabled = !dismissing,
                onDragStopped = { velocity ->
                    if (dismissOffset > thresholdPx || velocity > velocityThresholdPx) {
                        dismissing = true
                        animate(
                            initialValue = dismissOffset,
                            targetValue = dismissDistancePx,
                            animationSpec = tween(CALENDAR_DISMISS_ANIM_MS),
                        ) { value, _ -> dismissOffset = value }
                        onDismiss()
                    } else {
                        animate(
                            initialValue = dismissOffset,
                            targetValue = 0f,
                            animationSpec = settleSpec,
                        ) { value, _ -> dismissOffset = value }
                    }
                },
            ),
    ) {
        for (depth in behindCount downTo 1) {
            val inset = layerInset * depth
            Surface(
                shape = shape,
                color = Color.White.copy(
                    alpha = (0.86f - (depth - 1) * 0.08f).coerceAtLeast(0.5f),
                ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(y = stackPeek - peek * depth)
                    .width((cardWidth - inset).coerceAtLeast(0.dp))
                    .height(cardHeight)
                    .graphicsLayer {
                        val depthScale = 1f - depth * 0.015f
                        translationY = peekPx * upProgress - hintLift.value
                        scaleX = depthScale + (1f - depthScale) * upProgress
                        scaleY = scaleX
                        transformOrigin = TransformOrigin(1f, 0f)
                    },
            ) {}
        }
        Box(Modifier.fillMaxWidth().padding(top = stackPeek)) {
            Surface(
                shape = shape,
                color = Color.White.copy(alpha = 0.94f),
                contentColor = Color.Black,
                border = BorderStroke(1.dp, Color.Black.copy(alpha = 0.08f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = if (size == OverlaySize.Large) 16.dp else 10.dp, shape = shape, clip = false)
                    .onSizeChanged { cardHeightPx = it.height }
                    .then(cardSemantics)
                    .draggable(
                        state = dragState,
                        orientation = Orientation.Vertical,
                        enabled = swipeEnabled,
                        onDragStarted = { hasSwiped = true },
                        onDragStopped = { velocity ->
                            val advance = canNext &&
                                (dragOffset < -thresholdPx || velocity < -velocityThresholdPx)
                            val retreat = canPrevious &&
                                (dragOffset > thresholdPx || velocity > velocityThresholdPx)
                            when {
                                advance -> {
                                    swipeDirection = 1
                                    dragOffset = 0f
                                    onNext()
                                }
                                retreat -> {
                                    swipeDirection = -1
                                    dragOffset = 0f
                                    onPrevious()
                                }
                                else -> animate(
                                    initialValue = dragOffset,
                                    targetValue = 0f,
                                    animationSpec = settleSpec,
                                ) { value, _ -> dragOffset = value }
                            }
                        },
                    )
                    .graphicsLayer {
                        translationY = visualOffset
                        scaleX = 1f - dragMagnitude * 0.03f
                        scaleY = scaleX
                    },
            ) {
                AnimatedContent(
                    targetState = current,
                    transitionSpec = {
                        val direction = if (swipeDirection > 0) 1 else -1
                        val enter = fadeIn(tween(150)) +
                            slideInVertically(tween(210)) { height -> direction * height / 5 }
                        val exit = fadeOut(tween(90)) +
                            slideOutVertically(tween(170)) { height -> -direction * height / 5 }
                        enter togetherWith exit
                    },
                    label = "calendarCard",
                ) { row ->
                    CalendarCardContent(
                        row = row,
                        size = size,
                        position = position,
                        totalCount = totalCount,
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarCardContent(
    row: CalendarCardRow,
    size: OverlaySize,
    position: Int,
    totalCount: Int,
) {
    val large = size == OverlaySize.Large
    val title = row.title
    Column(
        modifier = Modifier.padding(
            horizontal = when (size) {
                OverlaySize.Compact -> 16.dp
                OverlaySize.Regular -> 18.dp
                OverlaySize.Large -> 22.dp
            },
            vertical = if (large) 20.dp else 14.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(if (large) 10.dp else 8.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(
                if (size == OverlaySize.Compact) 6.dp else 8.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(LucideR.drawable.lucide_ic_calendar_days),
                contentDescription = null,
                tint = Color.Black.copy(alpha = 0.55f),
                modifier = Modifier.size(if (large) 16.dp else 14.dp),
            )
            Text(
                text = row.date,
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 0.8.sp,
                    fontFeatureSettings = "tnum",
                ),
                color = Color.Black.copy(alpha = 0.62f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (totalCount > 1) {
                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = Color.Black.copy(alpha = 0.08f),
                    contentColor = Color.Black.copy(alpha = 0.78f),
                ) {
                    Text(
                        text = stringResource(R.string.calendar_position, position + 1, totalCount),
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                    )
                }
            }
            if (title != null) {
                if (row.allDay) {
                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        color = Color.Black.copy(alpha = 0.08f),
                        contentColor = Color.Black.copy(alpha = 0.82f),
                    ) {
                        Text(
                            text = row.time,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                } else {
                    Text(
                        text = row.time,
                        style = size.timeStyle().copy(fontFeatureSettings = "tnum"),
                        color = Color.Black.copy(alpha = 0.9f),
                        maxLines = 1,
                    )
                }
            }
        }
        if (title != null) {
            Text(
                text = title,
                style = size.primaryTitleStyle(),
                color = Color.Black.copy(alpha = 0.9f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        } else {
            Text(
                text = row.time,
                style = size.primaryTitleStyle().copy(fontFeatureSettings = "tnum"),
                color = Color.Black.copy(alpha = 0.9f),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun OverlaySize.timeStyle(): TextStyle = when (this) {
    OverlaySize.Compact, OverlaySize.Regular -> MaterialTheme.typography.titleMediumEmphasized
    OverlaySize.Large -> MaterialTheme.typography.titleLargeEmphasized
}

@Composable
private fun OverlaySize.primaryTitleStyle(): TextStyle = when (this) {
    OverlaySize.Compact -> MaterialTheme.typography.titleLargeEmphasized
    OverlaySize.Regular -> MaterialTheme.typography.headlineSmallEmphasized
    OverlaySize.Large -> MaterialTheme.typography.headlineMediumEmphasized
}

private fun app.atrium.core.model.WeatherKind.iconRes(isDay: Boolean): Int = when (this) {
    app.atrium.core.model.WeatherKind.CLEAR ->
        if (isDay) LucideR.drawable.lucide_ic_sun else LucideR.drawable.lucide_ic_moon
    app.atrium.core.model.WeatherKind.MAINLY_CLEAR ->
        if (isDay) LucideR.drawable.lucide_ic_cloud_sun else LucideR.drawable.lucide_ic_moon
    app.atrium.core.model.WeatherKind.PARTLY_CLOUDY ->
        if (isDay) LucideR.drawable.lucide_ic_cloud_sun else LucideR.drawable.lucide_ic_cloud_moon
    app.atrium.core.model.WeatherKind.OVERCAST -> LucideR.drawable.lucide_ic_cloud
    app.atrium.core.model.WeatherKind.FOG -> LucideR.drawable.lucide_ic_cloud_fog
    app.atrium.core.model.WeatherKind.DRIZZLE -> LucideR.drawable.lucide_ic_cloud_drizzle
    app.atrium.core.model.WeatherKind.RAIN -> LucideR.drawable.lucide_ic_cloud_rain
    app.atrium.core.model.WeatherKind.SNOW -> LucideR.drawable.lucide_ic_cloud_snow
    app.atrium.core.model.WeatherKind.SHOWERS -> LucideR.drawable.lucide_ic_cloud_rain_wind
    app.atrium.core.model.WeatherKind.THUNDERSTORM -> LucideR.drawable.lucide_ic_cloud_lightning
}
