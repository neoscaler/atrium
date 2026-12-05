package app.atrium.data.immich

import app.atrium.core.model.FaceBox
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import app.atrium.data.immich.api.model.AssetFaceResponseDto
import app.atrium.data.immich.api.model.AssetResponseDto
import app.atrium.data.immich.api.model.AssetTypeEnum
import app.atrium.data.immich.api.model.AssetVisibility
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object AssetMapper {

    fun toMediaAsset(dto: AssetResponseDto, baseUrl: String, memoryYears: Int? = null): MediaAsset? {
        if (dto.isTrashed || dto.isArchived || dto.visibility != AssetVisibility.TIMELINE) return null
        val kind = when (dto.type) {
            AssetTypeEnum.IMAGE -> MediaKind.IMAGE
            AssetTypeEnum.VIDEO -> MediaKind.VIDEO
            else -> return null
        }
        val api = "$baseUrl/api/assets/${dto.id}"
        return MediaAsset(
            id = dto.id,
            kind = kind,
            width = dto.width?.toInt(),
            height = dto.height?.toInt(),
            takenAt = dto.exifInfo?.dateTimeOriginal ?: dto.localDateTime,
            isFavorite = dto.isFavorite,
            city = dto.exifInfo?.city,
            country = dto.exifInfo?.country,
            latitude = dto.exifInfo?.latitude,
            longitude = dto.exifInfo?.longitude,
            memoryYears = memoryYears,
            personNames = dto.people
                ?.mapNotNull { it.name?.trim()?.takeIf(String::isNotEmpty) }
                ?.distinct()
                .orEmpty(),
            rating = dto.exifInfo?.rating?.toInt(),
            description = dto.exifInfo?.description?.trim()?.takeIf { it.isNotEmpty() },
            camera = cameraName(dto.exifInfo?.make, dto.exifInfo?.model),
            thumbnailUrl = "$api/thumbnail?size=preview",
            originalUrl = "$api/original",
            videoUrl = if (kind == MediaKind.VIDEO) "$api/video/playback" else null,
        )
    }

    /**
     * "Hersteller Modell", aber ohne Doppelung, wenn das Modell den Hersteller
     * schon enthält ("Apple iPhone 15", nicht "Apple Apple iPhone 15").
     */
    fun cameraName(make: String?, model: String?): String? {
        val maker = make?.trim()?.takeIf { it.isNotEmpty() }
        val body = model?.trim()?.takeIf { it.isNotEmpty() }
        val combined = when {
            maker == null -> body
            body == null -> maker
            body.startsWith(maker, ignoreCase = true) -> body
            else -> "$maker $body"
        }
        return combined?.replace(Regex("\\s+"), " ")
    }

    fun toFaceBox(dto: AssetFaceResponseDto): FaceBox? {
        val w = dto.imageWidth.toFloat()
        val h = dto.imageHeight.toFloat()
        if (w <= 0f || h <= 0f) return null
        return FaceBox(
            x1 = dto.boundingBoxX1 / w,
            y1 = dto.boundingBoxY1 / h,
            x2 = dto.boundingBoxX2 / w,
            y2 = dto.boundingBoxY2 / h,
        )
    }

    /** Years since an ISO date (memoryAt), null if < 1 year. Locale-neutral; UI formats it. */
    fun memoryYears(memoryAt: String, now: LocalDate = LocalDate.now()): Int? {
        val date = runCatching {
            LocalDate.parse(memoryAt.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
        }.getOrNull() ?: return null
        val years = now.year - date.year - if (now.dayOfYear < date.dayOfYear) 1 else 0
        return if (years >= 1) years else null
    }
}
