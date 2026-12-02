package app.atrium.data.immich

import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.Album
import app.atrium.core.model.AssetPage
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.FaceBox
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.Person
import app.atrium.data.immich.api.client.OperationResponse
import app.atrium.data.immich.api.client.OperationResponseFailure
import app.atrium.data.immich.api.client.OperationResponseSuccess
import app.atrium.data.immich.api.client.OperationResponseUnknownFailure
import app.atrium.data.immich.api.model.BoolFilter
import app.atrium.data.immich.api.model.DateFilter
import app.atrium.data.immich.api.model.IdsFilter
import app.atrium.data.immich.api.model.MemoryType
import app.atrium.data.immich.api.model.MetadataSearchDto
import app.atrium.data.immich.api.model.SearchFilter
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

    override suspend fun searchAssets(query: AssetQuery): AssetPage = withContext(dispatchers.io) {
        val c = clients.current()
        val filter = SearchFilter(
            albumIds = query.albumIds?.let { IdsFilter(any = it) },
            personIds = query.personIds?.let { IdsFilter(any = it) },
            isFavorite = query.isFavorite?.let { BoolFilter(eq = it) },
            takenAt = if (query.takenAfter != null || query.takenBefore != null) {
                DateFilter(gte = query.takenAfter, lt = query.takenBefore)
            } else {
                null
            },
        )
        val request = MetadataSearchDto(
            filter = filter,
            size = query.size,
            cursor = query.cursor,
            withExif = true,
            withPeople = true,
        )
        val body = c.search.searchAssets(request).unwrap()
        AssetPage(
            items = body.assets.items.mapNotNull { AssetMapper.toMediaAsset(it, c.baseUrl) },
            nextCursor = body.assets.nextCursor,
        )
    }

    override suspend fun facesFor(assetId: String): List<FaceBox> = withContext(dispatchers.io) {
        clients.current().faces.getFaces(assetId).unwrap().mapNotNull(AssetMapper::toFaceBox)
    }

    override suspend fun memoriesOnThisDay(): List<MediaAsset> = withContext(dispatchers.io) {
        val c = clients.current()
        c.memories.searchMemories(type = MemoryType.ON_THIS_DAY, size = 100).unwrap()
            .flatMap { memory ->
                val years = AssetMapper.memoryYears(memory.memoryAt)
                memory.assets.mapNotNull { AssetMapper.toMediaAsset(it, c.baseUrl, memoryYears = years) }
            }
    }

    private fun <T, R : OperationResponse<T>> R.unwrap(): T = when (this) {
        is OperationResponseSuccess<*> -> @Suppress("UNCHECKED_CAST") (this as OperationResponseSuccess<T>).body
        is OperationResponseUnknownFailure -> when (statusCode) {
            401, 403 -> error("Immich error: HTTP $statusCode — API key invalid or missing scopes " +
                "(asset.read, asset.view, asset.download, album.read, person.read, memory.read)")
            else -> error("Immich error: HTTP $statusCode")
        }
        is OperationResponseFailure<*> -> error("Immich error: $body")
        else -> error("Immich error: unknown response")
    }
}
