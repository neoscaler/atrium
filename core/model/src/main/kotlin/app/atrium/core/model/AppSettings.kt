package app.atrium.core.model

enum class DisplaySource {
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

/** Quellen, die zusammen die komplette Bibliothek abdecken. */
val POOL_SOURCES: Set<DisplaySource> = setOf(
    DisplaySource.ALBUMS,
    DisplaySource.PEOPLE,
    DisplaySource.FAVORITES,
    DisplaySource.TAGS,
)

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
    val sources: Set<DisplaySource> = POOL_SOURCES,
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

val AppSettings.showsEverything: Boolean
    get() = sources.containsAll(POOL_SOURCES)

/** [DisplaySource.MEMORIES] läuft unabhängig von den Pool-Quellen. */
fun AppSettings.withSourceToggled(source: DisplaySource, enabled: Boolean): AppSettings {
    if (source == DisplaySource.MEMORIES) {
        return if (enabled) {
            copy(
                sources = sources + source,
                memoryTypes = memoryTypes.ifEmpty { setOf(MemoryKind.ON_THIS_DAY) },
            )
        } else {
            val next = sources - source
            copy(sources = next.ifEmpty { setOf(DisplaySource.FAVORITES) })
        }
    }

    val pool = sources - DisplaySource.MEMORIES
    val next = if (enabled) pool + source else pool - source
    val memories = sources - pool
    return copy(sources = next.ifEmpty { setOf(DisplaySource.FAVORITES) } + memories)
}

fun AppSettings.withMemoryKindToggled(kind: MemoryKind, enabled: Boolean): AppSettings {
    val types = if (enabled) memoryTypes + kind else memoryTypes - kind
    return if (types.isEmpty()) {
        copy(memoryTypes = types, sources = sources - DisplaySource.MEMORIES)
    } else {
        copy(memoryTypes = types)
    }
}
