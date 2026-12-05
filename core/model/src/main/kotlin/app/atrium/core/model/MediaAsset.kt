package app.atrium.core.model

enum class MediaKind {
    IMAGE,
    VIDEO,
}

enum class MediaSourceKind {
    POOL,
    ALBUM,
    PERSON,
    TAG,
    FAVORITE,
    MEMORY,
    VIDEO,
}

data class MediaSource(
    val kind: MediaSourceKind,
    val label: String? = null,
)

/**
 * Face bounding box, normalized to 0..1 relative to the original image size.
 */
data class FaceBox(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
) {
    val centerX: Float get() = (x1 + x2) / 2f
    val centerY: Float get() = (y1 + y2) / 2f
    val area: Float get() = (x2 - x1).coerceAtLeast(0f) * (y2 - y1).coerceAtLeast(0f)
}

data class MediaAsset(
    val id: String,
    val kind: MediaKind,
    val width: Int?,
    val height: Int?,
    val takenAt: String?,
    val isFavorite: Boolean,
    val city: String?,
    val country: String?,
    val latitude: Double?,
    val longitude: Double?,
    val faces: List<FaceBox> = emptyList(),
    /** Jahre seit der Erinnerung (On-this-day), null wenn < 1 Jahr. */
    val memoryYears: Int? = null,
    /** Aufnahme innerhalb des Aktuelles-Fensters (letzte 4 Wochen). */
    val isRecent: Boolean = false,
    /** Erkannte Personen auf dem Foto; Badge und People-Overlay. */
    val personNames: List<String> = emptyList(),
    /** EXIF-Bewertung 1..5, -1 oder null = unbenotet. */
    val rating: Int? = null,
    /** EXIF-Beschreibung, getrimmt; null wenn leer. */
    val description: String? = null,
    /** Kamera als "Hersteller Modell" bzw. nur das Modell, wenn es den Hersteller schon enthält. */
    val camera: String? = null,
    val thumbnailUrl: String,
    val originalUrl: String,
    val videoUrl: String?,
    val source: MediaSource? = null,
) {
    val isPortrait: Boolean
        get() = width != null && height != null && height > width
}
