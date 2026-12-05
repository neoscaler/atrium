package app.atrium.data.immich

import app.atrium.core.model.MediaKind
import app.atrium.data.immich.api.model.AssetFaceResponseDto
import app.atrium.data.immich.api.model.AssetResponseDto
import app.atrium.data.immich.api.model.AssetTypeEnum
import app.atrium.data.immich.api.model.AssetVisibility
import app.atrium.data.immich.api.model.ExifResponseDto
import app.atrium.data.immich.api.model.PersonResponseDto
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AssetMapperTest {

    private fun dto(type: AssetTypeEnum = AssetTypeEnum.IMAGE) = AssetResponseDto(
        checksum = "abc",
        createdAt = "2026-01-01T00:00:00Z",
        fileCreatedAt = "2026-01-01T00:00:00Z",
        fileModifiedAt = "2026-01-01T00:00:00Z",
        hasMetadata = true,
        id = "asset-1",
        isArchived = false,
        isEdited = false,
        isFavorite = true,
        isOffline = false,
        isTrashed = false,
        localDateTime = "2024-06-15T10:30:00",
        originalFileName = "foto.jpg",
        originalPath = "/data/foto.jpg",
        ownerId = "user-1",
        type = type,
        updatedAt = "2026-01-01T00:00:00Z",
        visibility = AssetVisibility.TIMELINE,
        width = 4000,
        height = 3000,
        exifInfo = ExifResponseDto(
            city = "Berlin",
            country = "Deutschland",
            latitude = 52.52,
            longitude = 13.405,
            dateTimeOriginal = "2024-06-15T10:30:00",
        ),
    )

    @Test
    fun mapsImageAssetWithUrlsAndExif() {
        val asset = AssetMapper.toMediaAsset(dto(), "http://immich.local:2283")!!
        assertEquals(MediaKind.IMAGE, asset.kind)
        assertEquals("http://immich.local:2283/api/assets/asset-1/thumbnail?size=preview", asset.thumbnailUrl)
        assertEquals("http://immich.local:2283/api/assets/asset-1/original", asset.originalUrl)
        assertNull(asset.videoUrl)
        assertEquals("Berlin", asset.city)
        assertEquals(52.52, asset.latitude!!, 0.0001)
        assertTrue(asset.isFavorite)
        assertEquals(false, asset.isPortrait)
    }

    @Test
    fun mapsVideoAssetWithPlaybackUrl() {
        val asset = AssetMapper.toMediaAsset(dto(AssetTypeEnum.VIDEO), "http://x")!!
        assertEquals(MediaKind.VIDEO, asset.kind)
        assertEquals("http://x/api/assets/asset-1/video/playback", asset.videoUrl)
    }

    @Test
    fun mapsRatingFromExifAndNullWhenMissing() {
        val rated = AssetMapper.toMediaAsset(
            dto().copy(exifInfo = ExifResponseDto(rating = 4)),
            "http://x",
        )!!
        assertEquals(4, rated.rating)

        val noExif = AssetMapper.toMediaAsset(dto().copy(exifInfo = null), "http://x")!!
        assertNull(noExif.rating)
    }

    @Test
    fun mapsDescriptionAndPeopleWithoutBlankDuplicates() {
        val asset = AssetMapper.toMediaAsset(
            dto().copy(
                exifInfo = ExifResponseDto(description = "  Am See  "),
                people = listOf(
                    person("p1", "Anna"),
                    person("p2", "Anna "),
                    person("p3", "   "),
                    person("p4", null),
                ),
            ),
            "http://x",
        )!!

        assertEquals("Am See", asset.description)
        assertEquals(listOf("Anna"), asset.personNames)
    }

    @Test
    fun mapsCameraNameWithoutDuplicatingTheMake() {
        val asset = AssetMapper.toMediaAsset(
            dto().copy(exifInfo = ExifResponseDto(make = "Apple", model = "Apple iPhone 15 Pro")),
            "http://x",
        )!!

        assertEquals("Apple iPhone 15 Pro", asset.camera)
        assertNull(AssetMapper.cameraName(null, null))
        assertEquals("Canon", AssetMapper.cameraName("Canon", null))
        assertEquals("X100V", AssetMapper.cameraName("  ", " X100V "))
        assertEquals("Canon EOS R6", AssetMapper.cameraName("Canon", "EOS R6"))
        assertEquals("Canon EOS R6", AssetMapper.cameraName("Canon", "EOS  R6"))
    }

    @Test
    fun mapsAbsentMetadataToNulls() {
        val asset = AssetMapper.toMediaAsset(dto().copy(exifInfo = null, people = null), "http://x")!!

        assertNull(asset.rating)
        assertNull(asset.description)
        assertNull(asset.camera)
        assertTrue(asset.personNames.isEmpty())
    }

    private fun person(id: String, name: String?) = PersonResponseDto(
        id = id,
        isHidden = false,
        name = name,
        otherPeople = emptyList(),
        sharedBy = emptyList(),
        sharedWith = emptyList(),
    )

    @Test
    fun skipsTrashedAsset() {
        assertNull(AssetMapper.toMediaAsset(dto().copy(isTrashed = true), "http://x"))
    }

    @Test
    fun skipsArchivedAsset() {
        assertNull(AssetMapper.toMediaAsset(dto().copy(isArchived = true), "http://x"))
    }

    @Test
    fun skipsAssetOutsideTimeline() {
        listOf(AssetVisibility.ARCHIVE, AssetVisibility.HIDDEN, AssetVisibility.LOCKED).forEach { visibility ->
            assertNull(AssetMapper.toMediaAsset(dto().copy(visibility = visibility), "http://x"))
        }
    }

    @Test
    fun faceBoxIsNormalizedByImageSize() {
        val face = AssetFaceResponseDto(
            boundingBoxX1 = 1000, boundingBoxY1 = 500,
            boundingBoxX2 = 2000, boundingBoxY2 = 1500,
            id = "face-1", imageWidth = 4000, imageHeight = 3000,
            person = kotlinx.serialization.json.JsonNull,
        )
        val box = AssetMapper.toFaceBox(face)!!
        assertEquals(0.25f, box.x1, 0.0001f)
        assertEquals(0.5f, box.x2, 0.0001f)
        assertEquals(1f / 3f, box.centerY, 0.0001f)
    }

    @Test
    fun memoryYearsCountsYears() {
        val now = LocalDate.of(2026, 12, 1)
        assertEquals(2, AssetMapper.memoryYears("2024-06-15T10:30:00Z", now))
        assertEquals(1, AssetMapper.memoryYears("2025-12-01T08:00:00Z", now))
        assertNull(AssetMapper.memoryYears("2026-11-30T08:00:00Z", now))
        assertNull(AssetMapper.memoryYears("kaputt", now))
    }
}
