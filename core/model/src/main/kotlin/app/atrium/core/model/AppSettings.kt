package app.atrium.core.model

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
 * Einschränkung des Pools. Leer heißt: die gesamte Bibliothek.
 * Mehrere aktive Filter werden geschnitten (UND), nicht gemischt.
 */
data class MediaFilter(
    val albumIds: Set<String> = emptySet(),
    val personIds: Set<String> = emptySet(),
    val tagIds: Set<String> = emptySet(),
    val favoritesOnly: Boolean = false,
) {
    val isActive: Boolean
        get() = albumIds.isNotEmpty() || personIds.isNotEmpty() || tagIds.isNotEmpty() || favoritesOnly
}

data class AppSettings(
    val displayIntervalSeconds: Int = 15,
    val shuffle: Boolean = true,
    val kenBurnsEnabled: Boolean = true,
    val crossfadeEnabled: Boolean = true,
    val showVideos: Boolean = true,
    val showClock: Boolean = true,
    val showWeather: Boolean = false,
    val showExif: Boolean = false,
    val showMemoryBadge: Boolean = true,
    val albumIds: Set<String> = emptySet(),
    val personIds: Set<String> = emptySet(),
    val tagIds: Set<String> = emptySet(),
    val favoritesOnly: Boolean = false,
    /** Leer = Memories sind aus. */
    val memoryTypes: Set<MemoryKind> = setOf(MemoryKind.ON_THIS_DAY),
    /** Anteil Videos an den Slides, wenn [showVideos] an ist (100 = nur Videos). */
    val videoSharePercent: Int = 5,
    /** Anteil Memories, die dem Zufallspool beigemischt werden. */
    val memorySharePercent: Int = 10,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** Nur in Debug-Builds nutzbar: serviert lokale Beispieldaten statt Immich. */
    val demoMode: Boolean = false,
) {
    val filter: MediaFilter
        get() = MediaFilter(albumIds, personIds, tagIds, favoritesOnly)
}

fun AppSettings.withMemoryKindToggled(kind: MemoryKind, enabled: Boolean): AppSettings {
    val types = if (enabled) memoryTypes + kind else memoryTypes - kind
    return copy(memoryTypes = types)
}
