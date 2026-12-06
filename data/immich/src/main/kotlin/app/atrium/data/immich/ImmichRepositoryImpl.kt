package app.atrium.data.immich

import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.Album
import app.atrium.core.model.AssetOrdering
import app.atrium.core.model.AssetPage
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.FaceBox
import app.atrium.core.model.LibraryStats
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaFilter
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.Person
import app.atrium.core.model.Tag
import app.atrium.core.model.toAssetQuery
import app.atrium.data.immich.api.client.OperationResponse
import app.atrium.data.immich.api.client.OperationResponseSuccess
import app.atrium.data.immich.api.model.AssetOrder
import app.atrium.data.immich.api.model.AssetVisibility
import app.atrium.data.immich.api.model.MemoryType
import app.atrium.data.immich.api.model.MetadataSearchDto
import app.atrium.data.immich.api.model.RandomSearchDto
import app.atrium.data.immich.api.model.SearchOrder
import app.atrium.data.immich.api.model.SearchOrderField
import app.atrium.data.immich.api.model.StatisticsSearchDto
import app.atrium.domain.ImmichRepository
import javax.inject.Inject
import kotlinx.coroutines.withContext

class ImmichRepositoryImpl @Inject constructor(
    private val clients: ImmichClients,
    private val dispatchers: AppDispatchers,
) : ImmichRepository {

    override suspend fun albums(): List<Album> = withContext(dispatchers.io) {
        val c = clients.current()
        c.albums.getAllAlbums().unwrap()
            .map { dto ->
                Album(
                    id = dto.id,
                    name = dto.albumName,
                    assetCount = dto.assetCount,
                    coverUrl = dto.albumThumbnailAssetId?.let { assetId ->
                        "${c.baseUrl}/api/assets/$assetId/thumbnail?size=preview"
                    },
                    latestAssetAt = dto.endDate,
                )
            }
            // Newest album first; albums without assets stay at the end.
            .sortedWith(
                compareByDescending<Album> { it.latestAssetAt.orEmpty() }
                    .thenBy { it.name.lowercase() },
            )
    }

    override suspend fun people(): List<Person> = withContext(dispatchers.io) {
        clients.current().people.getAllPeople(withHidden = false).unwrap()
            .people.map { dto -> Person(id = dto.id, name = dto.name) }
    }

    override suspend fun tags(): List<Tag> = withContext(dispatchers.io) {
        clients.current().tags.getAllTags().unwrap()
            .map { dto -> Tag(id = dto.id, name = dto.name) }
    }

    override suspend fun searchAssets(query: AssetQuery): AssetPage = withContext(dispatchers.io) {
        val c = clients.current()
        val request = MetadataSearchDto(
            filter = query.toSearchFilter(),
            orderBy = SearchOrder(
                field = SearchOrderField.LOCAL_DATE_TIME,
                direction = when (query.order) {
                    AssetOrdering.NEWEST_FIRST -> AssetOrder.DESC
                    AssetOrdering.OLDEST_FIRST -> AssetOrder.ASC
                },
            ),
            size = query.size,
            cursor = query.cursor,
            withExif = query.withExif,
            withPeople = query.withPeople,
        )
        val body = c.search.searchAssets(request).unwrap()
        AssetPage(
            items = body.assets.items.mapNotNull { AssetMapper.toMediaAsset(it, c.baseUrl) },
            nextCursor = body.assets.nextCursor,
        )
    }

    override suspend fun randomAssets(query: AssetQuery): List<MediaAsset> = withContext(dispatchers.io) {
        val c = clients.current()
        val request = RandomSearchDto(
            filter = query.toSearchFilter(),
            size = query.size,
            withExif = query.withExif,
            withPeople = query.withPeople,
        )
        c.search.searchRandom(request).unwrap()
            .mapNotNull { AssetMapper.toMediaAsset(it, c.baseUrl) }
    }

    override suspend fun facesFor(assetId: String): List<FaceBox> = withContext(dispatchers.io) {
        clients.current().faces.getFaces(assetId).unwrap().mapNotNull(AssetMapper::toFaceBox)
    }

    override suspend fun statistics(filter: MediaFilter): LibraryStats = withContext(dispatchers.io) {
        val c = clients.current()
        val assets = c.assets.getAssetStatistics(
            isTrashed = false,
            visibility = AssetVisibility.TIMELINE,
        ).unwrap()
        val pool = c.search.searchAssetStatistics(
            StatisticsSearchDto(filter = filter.toAssetQuery().toSearchFilter()),
        ).unwrap()
        LibraryStats(
            total = assets.total,
            images = assets.images,
            videos = assets.videos,
            poolTotal = pool.total,
        )
    }

    override suspend fun memories(types: Set<MemoryKind>): List<MediaAsset> = withContext(dispatchers.io) {
        if (types.isEmpty()) return@withContext emptyList()
        val c = clients.current()
        types.flatMap { kind ->
            c.memories.searchMemories(type = kind.toApiMemoryType(), size = 100).unwrap()
                .flatMap { memory ->
                    val years = AssetMapper.memoryYears(memory.memoryAt)
                    memory.assets.mapNotNull { AssetMapper.toMediaAsset(it, c.baseUrl, memoryYears = years) }
                }
        }.distinctBy { it.id }
    }

    private fun MemoryKind.toApiMemoryType(): MemoryType = when (this) {
        MemoryKind.ON_THIS_DAY -> MemoryType.ON_THIS_DAY
        MemoryKind.BIRTHDAY -> MemoryType.BIRTHDAY
    }

    private fun <T, R : OperationResponse<T>> R.unwrap(): T = when (this) {
        is OperationResponseSuccess<*> -> @Suppress("UNCHECKED_CAST") (this as OperationResponseSuccess<T>).body
        else -> throw toAppError(clients.transportErrorOrNull())
    }
}
