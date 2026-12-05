package app.atrium.core.model

/**
 * Übersetzt gespeicherte Prozentwerte der Vorgängerversion auf die neue Leiter.
 * Reihenfolge: aus, 1 von 100, 1 von 50, 1 von 20, 1 von 10, 1 von 4, nur Videos.
 */
fun legacyVideoMix(showVideos: Boolean, sharePercent: Int): VideoMix {
    if (!showVideos) return VideoMix.OFF
    return when (sharePercent.coerceIn(0, 100)) {
        0 -> VideoMix.OFF
        in 1..1 -> VideoMix.ONE_IN_100
        in 2..3 -> VideoMix.ONE_IN_50
        in 4..7 -> VideoMix.ONE_IN_20
        in 8..14 -> VideoMix.ONE_IN_10
        in 15..59 -> VideoMix.ONE_IN_4
        else -> VideoMix.ONLY
    }
}

/** Frühere Streuung 10 % wird zum stündlichen Block; 0 oder keine Typen bleiben aus. */
fun legacyMemoryCadence(types: Set<MemoryKind>, sharePercent: Int): MemoryCadence =
    if (types.isEmpty() || sharePercent <= 0) MemoryCadence.OFF else MemoryCadence.EVERY_60

/** Einzelne Overlay-Schalter bleiben unabhängig; Ort+Datum ist die kleinste Stufe. */
fun legacyPhotoInfo(
    showExif: Boolean,
    showPeople: Boolean,
    showCamera: Boolean,
    showDescription: Boolean,
): PhotoInfo = PhotoInfo(
    placeDate = showExif || showPeople || showCamera || showDescription,
    people = showPeople,
    camera = showCamera,
    description = showDescription,
)

/** Liest die kurzlebige Enum-Stufe der Zwischenversion, falls vorhanden. */
fun legacyPhotoInfoMode(name: String?): PhotoInfo? = when (name) {
    "OFF" -> PhotoInfo.OFF
    "MINIMAL" -> PhotoInfo.MINIMAL
    "FULL" -> PhotoInfo(placeDate = true, people = true, camera = true, description = true)
    else -> null
}
