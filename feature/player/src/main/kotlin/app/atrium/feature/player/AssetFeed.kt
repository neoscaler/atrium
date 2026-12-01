package app.atrium.feature.player

import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.AppSettings
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.DisplaySource
import app.atrium.core.model.MediaAsset
import app.atrium.domain.ImmichRepository
import javax.inject.Inject
import kotlinx.coroutines.withContext

/**
 * Lädt die Asset-Liste passend zu den Settings aus den aktivierten Quellen.
 */
class AssetFeed @Inject constructor(
    private val repository: ImmichRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend fun load(settings: AppSettings): Result<List<MediaAsset>> =
        withContext(dispatchers.io) {
            runCatching {
                val queries = mutableListOf<AssetQuery>()
                for (source in settings.sources) {
                    when (source) {
                        DisplaySource.ALL -> queries += AssetQuery(size = PAGE_SIZE)
                        DisplaySource.ALBUMS -> queries += AssetQuery(
                            albumIds = settings.albumIds.takeIf { it.isNotEmpty() }?.toList(),
                            size = PAGE_SIZE,
                        )
                        DisplaySource.PEOPLE -> {
                            if (settings.personIds.isNotEmpty()) {
                                queries += AssetQuery(personIds = settings.personIds.toList(), size = PAGE_SIZE)
                            }
                        }
                        DisplaySource.FAVORITES -> queries += AssetQuery(isFavorite = true, size = PAGE_SIZE)
                        DisplaySource.MEMORIES -> Unit // separat geladen
                    }
                }
                val searched = queries.flatMap { repository.searchAssets(it).items }
                val memories = if (DisplaySource.MEMORIES in settings.sources) {
                    repository.memoriesOnThisDay()
                } else {
                    emptyList()
                }
                val combined = (searched + memories)
                    .distinctBy { it.id }
                    .let { if (settings.shuffle) it.shuffled() else it }
                combined
            }
        }

    companion object {
        const val PAGE_SIZE = 250L
    }
}
