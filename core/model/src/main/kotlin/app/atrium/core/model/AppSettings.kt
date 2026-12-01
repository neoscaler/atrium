package app.atrium.core.model

enum class DisplaySource {
    ALL,
    ALBUMS,
    PEOPLE,
    FAVORITES,
    MEMORIES,
}

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT,
}

data class AppSettings(
    val displayIntervalSeconds: Int = 15,
    val shuffle: Boolean = true,
    val kenBurnsEnabled: Boolean = true,
    val crossfadeEnabled: Boolean = true,
    val showClock: Boolean = true,
    val showWeather: Boolean = false,
    val showExif: Boolean = false,
    val showMemoryBadge: Boolean = true,
    val sources: Set<DisplaySource> = setOf(DisplaySource.ALL),
    val albumIds: Set<String> = emptySet(),
    val personIds: Set<String> = emptySet(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val weatherLatitude: Double? = null,
    val weatherLongitude: Double? = null,
    /** Nur in Debug-Builds nutzbar: serviert lokale Beispieldaten statt Immich. */
    val demoMode: Boolean = false,
)
