package app.atrium.data.immich

import app.atrium.data.immich.api.model.AlbumResponseDto
import app.atrium.data.immich.api.model.SearchResponseDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImmichResponseCompatibilityTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `v4 search response ohne albums und facets wird gelesen`() {
        val body = """{"assets":{"count":0,"items":[],"nextCursor":"cursor-1"}}"""

        val response = json.decodeFromString<SearchResponseDto>(body)

        assertEquals(0, response.assets.count)
        assertEquals("cursor-1", response.assets.nextCursor)
    }

    @Test
    fun `v3 search response mit albums und facets wird gelesen`() {
        val body = """
            {
              "albums": {"total": 0, "count": 0, "items": [], "facets": []},
              "assets": {"count": 0, "items": [], "facets": [], "nextCursor": null, "nextPage": null}
            }
        """.trimIndent()

        val response = json.decodeFromString<SearchResponseDto>(body)

        assertEquals(0, response.assets.count)
        assertNull(response.assets.nextCursor)
    }

    @Test
    fun `Album ohne isPinned aus v3 wird gelesen`() {
        val album = json.decodeFromString<AlbumResponseDto>(
            """{"albumName":"A","albumUsers":[],"assetCount":0,"createdAt":"2024","hasSharedLink":false,"id":"a1","isActivityEnabled":false,"shared":false,"updatedAt":"2024"}""",
        )

        assertFalse(album.isPinned)
    }

    @Test
    fun `Album mit isPinned aus v4 wird gelesen`() {
        val album = json.decodeFromString<AlbumResponseDto>(
            """{"albumName":"A","albumUsers":[],"assetCount":0,"createdAt":"2024","hasSharedLink":false,"id":"a1","isActivityEnabled":false,"isPinned":true,"shared":false,"updatedAt":"2024"}""",
        )

        assertTrue(album.isPinned)
    }
}
