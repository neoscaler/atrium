package app.atrium.core.model

enum class DisplaySource {
    ALL,
    ALBUMS,
    PEOPLE,
    FAVORITES,
    TAGS,
    MEMORIES,
}

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT,
}

enum class MemoryKind {
    ON_THIS_DAY,
    BIRTHDAY,
}

data class AppSettings(
    val displayIntervalSeconds: Int = 15,
    val shuffle: Boolean = true,
    val kenBurnsEnabled: Boolean = true,
    val crossfadeEnabled: Boolean = true,
    val showVideos: Boolean = false,
    val showClock: Boolean = true,
    val showWeather: Boolean = false,
    val showExif: Boolean = false,
    val showMemoryBadge: Boolean = true,
    val sources: Set<DisplaySource> = setOf(DisplaySource.ALL),
    val albumIds: Set<String> = emptySet(),
    val personIds: Set<String> = emptySet(),
    val tagIds: Set<String> = emptySet(),
    val memoryTypes: Set<MemoryKind> = setOf(MemoryKind.ON_THIS_DAY),
    /** Anteil Videos an den Slides, wenn [showVideos] an ist (100 = nur Videos). */
    val videoSharePercent: Int = 10,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** Nur in Debug-Builds nutzbar: serviert lokale Beispieldaten statt Immich. */
    val demoMode: Boolean = false,
)
