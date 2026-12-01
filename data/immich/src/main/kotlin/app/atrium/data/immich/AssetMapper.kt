package app.atrium.data.immich

import app.atrium.core.model.FaceBox
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import app.atrium.data.immich.api.model.AssetFaceResponseDto
import app.atrium.data.immich.api.model.AssetResponseDto
import app.atrium.data.immich.api.model.AssetTypeEnum
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object AssetMapper {

    fun toMediaAsset(dto: AssetResponseDto, baseUrl: String, memoryBadge: String? = null): MediaAsset? {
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
            memoryBadge = memoryBadge,
            thumbnailUrl = "$api/thumbnail?size=preview",
            originalUrl = "$api/original",
            videoUrl = if (kind == MediaKind.VIDEO) "$api/video/playback" else null,
        )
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

    /** "Vor N Jahren" aus einem ISO-Datum (memoryAt), null wenn < 1 Jahr. */
    fun memoryBadge(memoryAt: String, now: LocalDate = LocalDate.now()): String? {
        val date = runCatching {
            LocalDate.parse(memoryAt.take(10), DateTimeFormatter.ISO_LOCAL_DATE)
        }.getOrNull() ?: return null
        val years = now.year - date.year - if (now.dayOfYear < date.dayOfYear) 1 else 0
        return if (years >= 1) "Vor $years ${if (years == 1) "Jahr" else "Jahren"}" else null
    }
}
