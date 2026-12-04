package app.atrium.data.immich

import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.Album
import app.atrium.core.model.AssetPage
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.FaceBox
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import app.atrium.core.model.MemoryKind
import app.atrium.core.model.Person
import app.atrium.core.model.Tag
import app.atrium.data.immich.api.client.OperationResponse
import app.atrium.data.immich.api.client.OperationResponseSuccess
import app.atrium.data.immich.api.model.AssetOrder
import app.atrium.data.immich.api.model.AssetTypeEnum
import app.atrium.data.immich.api.model.AssetVisibility
import app.atrium.data.immich.api.model.BoolFilter
import app.atrium.data.immich.api.model.DateFilter
import app.atrium.data.immich.api.model.EnumFilterAssetType
import app.atrium.data.immich.api.model.EnumFilterAssetVisibility
import app.atrium.data.immich.api.model.IdsFilter
import app.atrium.data.immich.api.model.MemoryType
import app.atrium.data.immich.api.model.MetadataSearchDto
import app.atrium.data.immich.api.model.RandomSearchDto
import app.atrium.data.immich.api.model.SearchFilter
import app.atrium.data.immich.api.model.SearchOrder
import app.atrium.data.immich.api.model.SearchOrderField
import app.atrium.domain.ImmichRepository
import javax.inject.Inject
import kotlinx.coroutines.withContext

class ImmichRepositoryImpl @Inject constructor(
    private val clients: ImmichClients,
    private val dispatchers: AppDispatchers,
) : ImmichRepository {

    override suspend fun albums(): List<Album> = withContext(dispatchers.io) {
        clients.current().albums.getAllAlbums().unwrap().map { dto ->
            Album(id = dto.id, name = dto.albumName, assetCount = dto.assetCount)
        }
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
            orderBy = SearchOrder(field = SearchOrderField.LOCAL_DATE_TIME, direction = AssetOrder.DESC),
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

    private fun AssetQuery.toSearchFilter(): SearchFilter = SearchFilter(
        albumIds = albumIds?.let { IdsFilter(any = it) },
        personIds = personIds?.let { IdsFilter(any = it) },
        tagIds = tagIds?.let { IdsFilter(any = it) },
        hasAlbums = hasAlbums?.let { BoolFilter(eq = it) },
        hasPeople = hasPeople?.let { BoolFilter(eq = it) },
        hasTags = hasTags?.let { BoolFilter(eq = it) },
        type = mediaKind?.let { kind ->
            EnumFilterAssetType(
                eq = when (kind) {
                    MediaKind.IMAGE -> AssetTypeEnum.IMAGE
                    MediaKind.VIDEO -> AssetTypeEnum.VIDEO
                },
            )
        },
        isFavorite = isFavorite?.let { BoolFilter(eq = it) },
        visibility = EnumFilterAssetVisibility(eq = AssetVisibility.TIMELINE),
        takenAt = if (takenAfter != null || takenBefore != null) {
            DateFilter(gte = takenAfter, lt = takenBefore)
        } else {
            null
        },
    )

    override suspend fun facesFor(assetId: String): List<FaceBox> = withContext(dispatchers.io) {
        clients.current().faces.getFaces(assetId).unwrap().mapNotNull(AssetMapper::toFaceBox)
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
