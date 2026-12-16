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
 * Wie viele Videos dem Fotopool beigemischt werden. [sharePercent] ist der
 * gespeicherte Anteil; [oneIn] ist die Anzeigeform "1 von N Slides".
 */
enum class VideoMix(val sharePercent: Int) {
    OFF(0),
    ONE_IN_100(1),
    ONE_IN_50(2),
    ONE_IN_20(5),
    ONE_IN_10(10),
    ONE_IN_4(25),
    ONLY(100),
    ;

    val videosEnabled: Boolean get() = this != OFF
    val videoOnly: Boolean get() = this == ONLY
    val oneIn: Int get() = if (sharePercent == 0) 0 else 100 / sharePercent
}

/** Anzahl der Erinnerungsbilder pro Block. */
const val MEMORY_BLOCK_SIZE = 3

/** Wie oft ein Block aus [MEMORY_BLOCK_SIZE] Erinnerungen eingestreut wird. */
enum class MemoryCadence(val minutes: Int) {
    OFF(0),
    EVERY_30(30),
    EVERY_60(60),
    EVERY_120(120),
    EVERY_240(240),
    ;

    val enabled: Boolean get() = this != OFF
}

/** Detailtiefe der Foto-Overlays; jede Zeile ist unabhängig wählbar. */
data class PhotoInfo(
    val placeDate: Boolean = false,
    val people: Boolean = false,
    val camera: Boolean = false,
    val description: Boolean = false,
) {
    val isOff: Boolean get() = !placeDate && !people && !camera && !description

    companion object {
        val OFF = PhotoInfo()
        val MINIMAL = PhotoInfo(placeDate = true)
    }
}

/** Schnellstart für Intervall und Mischung; Quellen und Ausschlüsse bleiben unberührt. */
enum class Preset {
    CALM,
    BALANCED,
    LIVELY,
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
    val excludedAlbumIds: Set<String> = emptySet(),
    val excludedPersonIds: Set<String> = emptySet(),
    val excludedTagIds: Set<String> = emptySet(),
    /** null = aus, 1..5. */
    val minRating: Int? = null,
) {
    val isActive: Boolean
        get() = albumIds.isNotEmpty() || personIds.isNotEmpty() || tagIds.isNotEmpty() ||
            favoritesOnly || takenFromYear != null || excludedAlbumIds.isNotEmpty() ||
            excludedPersonIds.isNotEmpty() || excludedTagIds.isNotEmpty() || minRating != null
}

/** Ausgeschlossene Einträge, gesammelt für Anzeige und Zusammenfassung. */
data class MediaExclusions(
    val albumIds: Set<String> = emptySet(),
    val personIds: Set<String> = emptySet(),
    val tagIds: Set<String> = emptySet(),
    val beforeYear: Int? = null,
    val minRating: Int? = null,
) {
    val isActive: Boolean
        get() = albumIds.isNotEmpty() || personIds.isNotEmpty() || tagIds.isNotEmpty() ||
            beforeYear != null || minRating != null

    val entryCount: Int
        get() = albumIds.size + personIds.size + tagIds.size
}

data class AppSettings(
    val displayIntervalSeconds: Int = DEFAULT_DISPLAY_INTERVAL_SECONDS,
    val kenBurnsEnabled: Boolean = true,
    val crossfadeEnabled: Boolean = true,
    val videoMix: VideoMix = VideoMix.ONE_IN_50,
    val showClock: Boolean = true,
    val clockFormat: ClockFormat = ClockFormat.AUTO,
    val showWeather: Boolean = false,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.AUTO,
    /** Termine des Geräte-Kalenders als Karte über der Uhr. */
    val showCalendar: Boolean = false,
    /** Leer = alle sichtbaren Kalender des Geräts. */
    val calendarIds: Set<Long> = emptySet(),
    val calendarMaxEvents: Int = DEFAULT_CALENDAR_MAX_EVENTS,
    /** Nur Uhrzeiten, keine Titel — das Gerät hängt im Wohnzimmer. */
    val calendarHideTitles: Boolean = false,
    val photoInfo: PhotoInfo = PhotoInfo(),
    val showMemoryBadge: Boolean = true,
    /** Aktuelles-Badge für Aufnahmen der letzten vier Wochen. */
    val showRecentBadge: Boolean = false,
    /** Im Bildschirmschoner bei Dunkelheit auf Schwarz + gedimmte Uhr wechseln. */
    val nightDimEnabled: Boolean = true,
    val sleepWindowEnabled: Boolean = false,
    /** Minuten seit Mitternacht; 22:00. */
    val sleepStartMinute: Int = 22 * 60,
    /** Minuten seit Mitternacht; 07:00. */
    val sleepEndMinute: Int = 7 * 60,
    /**
     * Im Bildschirmschoner das Display abschalten lassen, sobald die Nacht ansteht:
     * der Dream beendet sich, danach darf das System schlafen.
     */
    val screenOffWhenDark: Boolean = false,
    val burnInProtectionEnabled: Boolean = true,
    val albumIds: Set<String> = emptySet(),
    val personIds: Set<String> = emptySet(),
    val tagIds: Set<String> = emptySet(),
    val favoritesOnly: Boolean = false,
    /** Nur Aufnahmen ab diesem Jahr; null = gesamte Bibliothek. */
    val takenFromYear: Int? = null,
    val excludedAlbumIds: Set<String> = emptySet(),
    val excludedPersonIds: Set<String> = emptySet(),
    val excludedTagIds: Set<String> = emptySet(),
    /** null = aus, 1..5; unbenotete Aufnahmen bleiben dann verborgen. */
    val minRating: Int? = null,
    /** Leer = Memories sind aus. */
    val memoryTypes: Set<MemoryKind> = setOf(MemoryKind.ON_THIS_DAY),
    /** Wie oft ein Block Erinnerungen eingeschoben wird. */
    val memoryCadence: MemoryCadence = MemoryCadence.EVERY_60,
    /** Reichweite des Bilderpools: nur neueste Assets oder mit älteren gemischt. */
    val poolMix: PoolMix = PoolMix.BALANCED,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    /** Wallpaper-derived M3 colors (Android 12+). Off keeps the atrium palette. */
    val dynamicColor: Boolean = false,
    /** Nur in Debug-Builds nutzbar: serviert lokale Beispieldaten statt Immich. */
    val demoMode: Boolean = false,
) {
    val filter: MediaFilter
        get() = MediaFilter(
            albumIds = albumIds,
            personIds = personIds,
            tagIds = tagIds,
            favoritesOnly = favoritesOnly,
            takenFromYear = takenFromYear,
            excludedAlbumIds = excludedAlbumIds,
            excludedPersonIds = excludedPersonIds,
            excludedTagIds = excludedTagIds,
            minRating = minRating,
        )

    val exclusions: MediaExclusions
        get() = MediaExclusions(
            albumIds = excludedAlbumIds,
            personIds = excludedPersonIds,
            tagIds = excludedTagIds,
            beforeYear = takenFromYear,
            minRating = minRating,
        )

    val showExif: Boolean get() = photoInfo.placeDate
    val showPeople: Boolean get() = photoInfo.people
    val showCamera: Boolean get() = photoInfo.camera
    val showDescription: Boolean get() = photoInfo.description

    /** Memories laufen nur mit aktivierter Kadenz und mindestens einem Typ. */
    val memoriesEnabled: Boolean get() = memoryCadence.enabled && memoryTypes.isNotEmpty()

    companion object {
        const val DEFAULT_DISPLAY_INTERVAL_SECONDS = 30
        const val DEFAULT_CALENDAR_MAX_EVENTS = 2

        /** Erlaubte Kartenzahl der Kalender-Karte. */
        val calendarMaxEventsChoices = listOf(1, 2, 3, 4, 5)

        /** Erlaubte Stufen für die Anzeigedauer: 5 s bis 10 min. */
        val displayIntervalChoices = listOf(5, 10, 20, 30, 60, 120, 300, 600)

        /** Nächstgelegene Stufe, damit ältere freie Werte auf der Leiter landen. */
        fun nearestDisplayInterval(seconds: Int): Int =
            displayIntervalChoices.minByOrNull { abs(it - seconds) } ?: DEFAULT_DISPLAY_INTERVAL_SECONDS
    }
}

fun AppSettings.withMemoryKindToggled(kind: MemoryKind, enabled: Boolean): AppSettings {
    val types = if (enabled) memoryTypes + kind else memoryTypes - kind
    return copy(
        memoryTypes = types,
        memoryCadence = when {
            types.isEmpty() -> MemoryCadence.OFF
            enabled && !memoryCadence.enabled -> MemoryCadence.EVERY_60
            else -> memoryCadence
        },
    )
}

/** Schnellstart setzt nur Tempo und Mischung, nie Quellen, Ausschlüsse oder Nacht. */
fun AppSettings.withPreset(preset: Preset): AppSettings = when (preset) {
    Preset.CALM -> copy(
        displayIntervalSeconds = 60,
        videoMix = VideoMix.ONE_IN_100,
        memoryCadence = MemoryCadence.EVERY_120,
    )
    Preset.BALANCED -> copy(
        displayIntervalSeconds = 30,
        videoMix = VideoMix.ONE_IN_50,
        memoryCadence = MemoryCadence.EVERY_60,
    )
    Preset.LIVELY -> copy(
        displayIntervalSeconds = 20,
        videoMix = VideoMix.ONE_IN_10,
        memoryCadence = MemoryCadence.EVERY_30,
    )
}

/** Das Preset, das exakt zu den aktuellen Werten passt; null = eigene Mischung. */
fun AppSettings.presetOrNull(): Preset? = Preset.entries.firstOrNull { candidate ->
    withPreset(candidate).let {
        it.displayIntervalSeconds == displayIntervalSeconds &&
            it.videoMix == videoMix &&
            it.memoryCadence == memoryCadence
    }
}

/**
 * Die Oberfläche erlaubt genau eine Quellengruppe (Alben, Personen, Tags oder Favoriten).
 * Innerhalb der Gruppe bleiben alle Auswahlen erhalten; fremde Gruppen fallen weg, damit
 * die Anzeige die Wahrheit zeigt und alte Mehrfachauswahlen nicht stillschweigend schneiden.
 */
fun AppSettings.collapseSources(): AppSettings = when {
    albumIds.isNotEmpty() -> copy(personIds = emptySet(), tagIds = emptySet(), favoritesOnly = false)
    personIds.isNotEmpty() -> copy(albumIds = emptySet(), tagIds = emptySet(), favoritesOnly = false)
    tagIds.isNotEmpty() -> copy(albumIds = emptySet(), personIds = emptySet(), favoritesOnly = false)
    else -> copy(albumIds = emptySet(), personIds = emptySet(), tagIds = emptySet())
}

/** Wahr, wenn jede gewählte Quelle zusätzlich ausgeschlossen ist. */
fun AppSettings.sourceFullyExcluded(): Boolean = when {
    albumIds.isNotEmpty() -> albumIds.all { it in excludedAlbumIds }
    personIds.isNotEmpty() -> personIds.all { it in excludedPersonIds }
    tagIds.isNotEmpty() -> tagIds.all { it in excludedTagIds }
    else -> false
}

/** Löscht Jahr, Mindestbewertung und alle drei Ausschlussgruppen, nicht die Quellen. */
fun AppSettings.resetExclusions(): AppSettings = copy(
    takenFromYear = null,
    minRating = null,
    excludedAlbumIds = emptySet(),
    excludedPersonIds = emptySet(),
    excludedTagIds = emptySet(),
)

/** Setzt nur die Mischung zurück, nicht Quellen oder Ausschlüsse. */
fun AppSettings.resetMix(): AppSettings = copy(
    poolMix = PoolMix.BALANCED,
    videoMix = VideoMix.ONE_IN_50,
    memoryTypes = setOf(MemoryKind.ON_THIS_DAY),
    memoryCadence = MemoryCadence.EVERY_60,
)
