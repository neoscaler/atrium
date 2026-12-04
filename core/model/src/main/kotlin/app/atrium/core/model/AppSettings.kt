package app.atrium.core.model

import kotlin.math.abs

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT,
}

enum class MemoryKind {
    ON_THIS_DAY,
    BIRTHDAY,
}

/**
 * Auswahl des Bilderpools. [RECENT] nimmt nur die neuesten Assets, [BALANCED]
 * mischt Zufallsfunde aus der ganzen Bibliothek bei, [RANDOM] zieht den Pool
 * komplett zufällig.
 */
enum class PoolMix {
    RECENT,
    BALANCED,
    RANDOM,
}

/**
 * Einschränkung des Pools. Leer heißt: die gesamte Bibliothek.
 * Mehrere aktive Filter werden geschnitten (UND), nicht gemischt.
 */
data class MediaFilter(
    val albumIds: Set<String> = emptySet(),
    val personIds: Set<String> = emptySet(),
    val tagIds: Set<String> = emptySet(),
    val favoritesOnly: Boolean = false,
    /** Ältere Aufnahmen ausblenden; null = kein Zeitschnitt. */
    val takenFromYear: Int? = null,
) {
    val isActive: Boolean
        get() = albumIds.isNotEmpty() || personIds.isNotEmpty() || tagIds.isNotEmpty() ||
            favoritesOnly || takenFromYear != null
}

data class AppSettings(
    val displayIntervalSeconds: Int = DEFAULT_DISPLAY_INTERVAL_SECONDS,
    val kenBurnsEnabled: Boolean = true,
    val crossfadeEnabled: Boolean = true,
    val showVideos: Boolean = true,
    val showClock: Boolean = true,
    val showWeather: Boolean = false,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.AUTO,
    val showExif: Boolean = false,
    val showMemoryBadge: Boolean = true,
    /** Aktuelles-Badge für Aufnahmen der letzten vier Wochen. */
    val showRecentBadge: Boolean = true,
    val albumIds: Set<String> = emptySet(),
    val personIds: Set<String> = emptySet(),
    val tagIds: Set<String> = emptySet(),
    val favoritesOnly: Boolean = false,
    /** Nur Aufnahmen ab diesem Jahr; null = gesamte Bibliothek. */
    val takenFromYear: Int? = null,
    /** Leer = Memories sind aus. */
    val memoryTypes: Set<MemoryKind> = setOf(MemoryKind.ON_THIS_DAY),
    /** Anteil Videos an den Slides, wenn [showVideos] an ist (100 = nur Videos). */
    val videoSharePercent: Int = 5,
    /** Anteil Memories, die dem Zufallspool beigemischt werden. */
    val memorySharePercent: Int = 10,
    /** Reichweite des Bilderpools: nur neueste Assets oder mit älteren gemischt. */
    val poolMix: PoolMix = PoolMix.BALANCED,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** Wallpaper-derived M3 colors (Android 12+). Off keeps the atrium palette. */
    val dynamicColor: Boolean = false,
    /** Nur in Debug-Builds nutzbar: serviert lokale Beispieldaten statt Immich. */
    val demoMode: Boolean = false,
) {
    val filter: MediaFilter
        get() = MediaFilter(albumIds, personIds, tagIds, favoritesOnly, takenFromYear)

    companion object {
        const val DEFAULT_DISPLAY_INTERVAL_SECONDS = 20

        /** Erlaubte Stufen für die Anzeigedauer: 5 s bis 10 min. */
        val displayIntervalChoices = listOf(5, 10, 20, 30, 60, 120, 300, 600)

        /** Nächstgelegene Stufe, damit ältere freie Werte auf der Leiter landen. */
        fun nearestDisplayInterval(seconds: Int): Int =
            displayIntervalChoices.minByOrNull { abs(it - seconds) } ?: DEFAULT_DISPLAY_INTERVAL_SECONDS
    }
}

fun AppSettings.withMemoryKindToggled(kind: MemoryKind, enabled: Boolean): AppSettings {
    val types = if (enabled) memoryTypes + kind else memoryTypes - kind
    return copy(memoryTypes = types)
}

/**
 * Die Oberfläche kennt nur eine Quelle. Alte Mehrfachauswahlen (Album UND Person UND Tag)
 * schrumpfen beim Einlesen auf die erste Fundstelle, damit die Anzeige die Wahrheit zeigt.
 */
fun AppSettings.collapseSources(): AppSettings {
    val album = albumIds.firstOrNull()
    val person = personIds.firstOrNull()
    val tag = tagIds.firstOrNull()
    return when {
        album != null -> copy(albumIds = setOf(album), personIds = emptySet(), tagIds = emptySet(), favoritesOnly = false)
        person != null -> copy(albumIds = emptySet(), personIds = setOf(person), tagIds = emptySet(), favoritesOnly = false)
        tag != null -> copy(albumIds = emptySet(), personIds = emptySet(), tagIds = setOf(tag), favoritesOnly = false)
        else -> copy(albumIds = emptySet(), personIds = emptySet(), tagIds = emptySet())
    }
}
