package app.atrium.feature.player

import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.AppSettings
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.DisplaySource
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import app.atrium.domain.ImmichRepository
import javax.inject.Inject
import kotlinx.coroutines.withContext

/**
 * Loads the asset list matching the settings from the enabled sources.
 */
class AssetFeed @Inject constructor(
    private val repository: ImmichRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend fun load(settings: AppSettings): Result<List<MediaAsset>> =
        withContext(dispatchers.io) {
            runCatching {
                // ALL deckt Alben/Personen/Favoriten ab -> exklusiv; MEMORIES immer separat
                val sources = if (DisplaySource.ALL in settings.sources) {
                    settings.sources.filter { it == DisplaySource.ALL || it == DisplaySource.MEMORIES }.toSet()
                } else {
                    settings.sources
                }
                val searchSources = sources.filter { it != DisplaySource.MEMORIES }
                val weightSum = searchSources.sumOf { SOURCE_WEIGHTS.getValue(it) }
                val searched = searchSources.flatMap { source ->
                    val query = when (source) {
                        DisplaySource.ALL -> AssetQuery(size = pageSize(source, weightSum))
                        DisplaySource.ALBUMS -> settings.albumIds.takeIf { it.isNotEmpty() }
                            ?.let { AssetQuery(albumIds = it.toList(), size = pageSize(source, weightSum)) }
                        DisplaySource.PEOPLE -> settings.personIds.takeIf { it.isNotEmpty() }
                            ?.let { AssetQuery(personIds = it.toList(), size = pageSize(source, weightSum)) }
                        DisplaySource.FAVORITES -> AssetQuery(isFavorite = true, size = pageSize(source, weightSum))
                        DisplaySource.MEMORIES -> null
                    } ?: return@flatMap emptyList()
                    repository.searchAssets(query).items
                }
                val memories = if (DisplaySource.MEMORIES in sources) {
                    repository.memoriesOnThisDay()
                } else {
                    emptyList()
                }
                // Memories zuerst -> bei Duplikaten gewinnt die Version mit Badge
                val combined = (memories + searched).distinctBy { it.id }
                    .filter { settings.showVideos || it.kind == MediaKind.IMAGE }
                if (settings.shuffle) {
                    val memoryIds = memories.map { it.id }.toSet()
                    val opener = combined.filter { it.id in memoryIds }.take(MEMORY_LEAD)
                    val openerIds = opener.map { it.id }.toSet()
                    opener + combined.filter { it.id !in openerIds }.shuffled()
                } else {
                    combined.sortedByDescending { it.takenAt }
                }
            }
        }

    private fun pageSize(source: DisplaySource, weightSum: Int): Long =
        if (weightSum == 0) PAGE_SIZE else PAGE_SIZE * SOURCE_WEIGHTS.getValue(source) / weightSum

    companion object {
        const val PAGE_SIZE = 250L
        const val MEMORY_LEAD = 3
        val SOURCE_WEIGHTS = mapOf(
            DisplaySource.ALL to 100,
            DisplaySource.FAVORITES to 30,
            DisplaySource.ALBUMS to 40,
            DisplaySource.PEOPLE to 30,
        )
    }
}
