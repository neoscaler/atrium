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
    val sources: Set<DisplaySource> = setOf(DisplaySource.ALL),
    val showClock: Boolean = true,
    val showWeather: Boolean = false,
    val showExif: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)
