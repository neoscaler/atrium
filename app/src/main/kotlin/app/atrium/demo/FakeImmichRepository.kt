package app.atrium.demo

import android.content.Context
import app.atrium.core.model.Album
import app.atrium.core.model.AssetOrdering
import app.atrium.core.model.AssetPage
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.FaceBox
import app.atrium.core.model.LibraryStats
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaFilter
import app.atrium.core.model.MediaKind
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.Person
import app.atrium.core.model.Tag
import app.atrium.core.model.captureInstant
import app.atrium.core.model.toAssetQuery
import app.atrium.domain.ImmichRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Serviert lokale Beispielfotos (app/src/debug/res/drawable-nodpi) als android.resource-URIs.
 * Funktioniert komplett ohne Immich-Instanz/Netzwerk; Bilder liegen nur im Debug-APK.
 */
@Singleton
class FakeImmichRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : ImmichRepository {

    // Coil 3 only accepts numeric resource ids ("android.resource://pkg/123"), not type/name.
    private fun res(name: String): String {
        val id = context.resources.getIdentifier(name, "drawable", context.packageName)
        return "android.resource://${context.packageName}/$id"
    }

    private fun asset(
        id: String,
        drawable: String,
        width: Int,
        height: Int,
        takenAt: String,
        favorite: Boolean = false,
        city: String? = null,
        country: String? = null,
        lat: Double? = null,
        lon: Double? = null,
        faces: List<FaceBox> = emptyList(),
        memoryYears: Int? = null,
        personNames: List<String> = emptyList(),
        rating: Int? = null,
        description: String? = null,
        camera: String? = null,
    ) = MediaAsset(
        id = id,
        kind = MediaKind.IMAGE,
        width = width,
        height = height,
        takenAt = takenAt,
        isFavorite = favorite,
        city = city,
        country = country,
        latitude = lat,
        longitude = lon,
        faces = faces,
        memoryYears = memoryYears,
        personNames = personNames,
        rating = rating,
        description = description,
        camera = camera,
        thumbnailUrl = res(drawable),
        originalUrl = res(drawable),
        videoUrl = null,
    )

    private val assets = listOf(
        asset(
            id = "demo-1", drawable = "demo_1", width = 1920, height = 1080,
            takenAt = "2023-08-14T17:32:00.000Z", favorite = true,
            city = "Berchtesgaden", country = "Deutschland", lat = 47.5548, lon = 12.9788,
            memoryYears = 3, personNames = listOf("Demo Person"),
            rating = 5, description = "Alpenglühen am Watzmann",
        ),
        asset(
            id = "demo-2", drawable = "demo_2", width = 1920, height = 1080,
            takenAt = "2024-12-02T21:05:00.000Z", city = "Berlin", country = "Deutschland",
            lat = 52.52, lon = 13.405, camera = "Sony Alpha 7 IV",
        ),
        asset(
            id = "demo-3", drawable = "demo_3", width = 1920, height = 1080,
            takenAt = "2022-06-20T11:47:00.000Z", favorite = true,
            city = "Schwarzwald", country = "Deutschland", lat = 48.3, lon = 8.2,
            rating = 3, description = "Wanderung im Schwarzwald",
        ),
        asset(
            id = "demo-4", drawable = "demo_4", width = 1920, height = 1080,
            takenAt = "2025-07-08T15:20:00.000Z",
            city = "Sylt", country = "Deutschland", lat = 54.9, lon = 8.3,
            rating = 4, camera = "Apple iPhone 15 Pro",
        ),
        asset(
            id = "demo-5", drawable = "demo_5", width = 1080, height = 1920,
            takenAt = "2024-03-15T09:12:00.000Z",
            city = "München", country = "Deutschland", lat = 48.1351, lon = 11.582,
        ),
        asset(
            id = "demo-6", drawable = "demo_6", width = 1080, height = 1920,
            takenAt = "2022-10-01T16:40:00.000Z", favorite = true,
            city = "Hamburg", country = "Deutschland", lat = 53.5511, lon = 9.9937,
            faces = listOf(FaceBox(0.40f, 0.18f, 0.60f, 0.42f)),
            rating = 5, camera = "Fujifilm X-T5",
        ),
    )

    private data class DemoAlbum(val id: String, val name: String, val assetIds: Set<String>)

    private val demoAlbums = listOf(
        DemoAlbum("demo-album-alpen", "Alpen 2023", setOf("demo-1", "demo-3", "demo-6")),
        DemoAlbum("demo-album-staedte", "Städte", setOf("demo-2", "demo-4", "demo-5")),
    )

    private fun members(album: DemoAlbum): List<MediaAsset> =
        assets.filter { it.id in album.assetIds }

    override suspend fun albums(): List<Album> = demoAlbums
        .map { album ->
            val members = members(album)
            Album(
                id = album.id,
                name = album.name,
                assetCount = members.size.toLong(),
                coverUrl = members.firstOrNull()?.thumbnailUrl,
                latestAssetAt = members.maxOfOrNull { it.takenAt.orEmpty() },
            )
        }
        .sortedWith(
            compareByDescending<Album> { it.latestAssetAt.orEmpty() }
                .thenBy { it.name.lowercase() },
        )

    override suspend fun people(): List<Person> = listOf(
        Person(id = "demo-person-1", name = "Demo Person"),
    )

    override suspend fun tags(): List<Tag> = listOf(
        Tag(id = "demo-tag-urlaub", name = "Urlaub"),
        Tag(id = "demo-tag-familie", name = "Familie"),
        Tag(id = "demo-tag-natur", name = "Natur"),
    )

    override suspend fun searchAssets(query: AssetQuery): AssetPage {
        val takenAfter = captureInstant(query.takenAfter)
        val albumIds = query.albumIds?.flatMapTo(HashSet()) { id ->
            demoAlbums.firstOrNull { it.id == id }?.assetIds.orEmpty()
        }
        // Ausschlüsse bleiben im Demo-Modus ohne Wirkung; die Mindestbewertung lässt sich zeigen.
        val items = assets.filter { asset ->
            val taken = captureInstant(asset.takenAt)
            (query.mediaKind == null || asset.kind == query.mediaKind) &&
                (query.isFavorite == null || asset.isFavorite == query.isFavorite) &&
                (takenAfter == null || (taken != null && !taken.isBefore(takenAfter))) &&
                (query.minRating?.let { (asset.rating ?: -1) >= it } ?: true) &&
                (albumIds == null || asset.id in albumIds)
        }
        val ordered = when (query.order) {
            AssetOrdering.NEWEST_FIRST -> items.sortedByDescending { it.takenAt.orEmpty() }
            AssetOrdering.OLDEST_FIRST -> items.sortedBy { it.takenAt.orEmpty() }
        }
        return AssetPage(items = ordered, nextCursor = null)
    }

    override suspend fun randomAssets(query: AssetQuery): List<MediaAsset> =
        searchAssets(query).items.shuffled().take(query.size.toInt())

    override suspend fun facesFor(assetId: String): List<FaceBox> =
        assets.firstOrNull { it.id == assetId }?.faces ?: emptyList()

    override suspend fun memories(types: Set<MemoryKind>): List<MediaAsset> =
        if (types.isEmpty()) emptyList() else assets.filter { it.memoryYears != null }

    override suspend fun statistics(filter: MediaFilter): LibraryStats {
        val pool = searchAssets(filter.toAssetQuery()).items
        return LibraryStats(
            total = assets.size.toLong(),
            images = assets.count { it.kind == MediaKind.IMAGE }.toLong(),
            videos = assets.count { it.kind == MediaKind.VIDEO }.toLong(),
            poolTotal = pool.size.toLong(),
        )
    }
}
