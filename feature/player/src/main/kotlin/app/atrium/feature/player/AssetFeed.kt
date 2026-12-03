package app.atrium.feature.player

import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.AppSettings
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.DisplaySource
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import app.atrium.core.model.MediaSource
import app.atrium.core.model.MediaSourceKind
import app.atrium.domain.ImmichRepository
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.withContext

/**
 * Loads the asset list matching the settings from the enabled sources.
 */
class AssetFeed @Inject constructor(
    private val repository: ImmichRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend fun load(settings: AppSettings, random: Random = Random.Default): Result<List<MediaAsset>> =
        withContext(dispatchers.io) {
            runCatching {
                schedule(fetch(settings), settings, random).take(MAX_ASSETS)
            }
        }

    private data class QueryPlan(val kind: MediaSourceKind, val query: AssetQuery)

    private data class Feed(
        val assets: Map<String, MediaAsset>,
        val buckets: Map<MediaSourceKind, List<String>>,
        val videos: List<MediaAsset>,
        val distinct: Int,
    )

    private suspend fun fetch(settings: AppSettings): Feed {
        val plans = plans(settings)
        val videoOnly = settings.showVideos && settings.videoSharePercent >= VIDEO_ONLY_PERCENT
        val labeled = mutableListOf<Pair<MediaSourceKind, List<MediaAsset>>>()

        if (!videoOnly) {
            for (plan in plans) {
                val label = label(plan.kind, settings)
                val items = repository.searchAssets(plan.query.copy(mediaKind = MediaKind.IMAGE)).items
                labeled += plan.kind to items.map { it.copy(source = MediaSource(plan.kind, label)) }
            }
            if (DisplaySource.MEMORIES in settings.sources) {
                labeled += MediaSourceKind.MEMORY to repository.memories(settings.memoryTypes)
                    .map { it.copy(source = MediaSource(MediaSourceKind.MEMORY)) }
            }
            if (DisplaySource.ALL in settings.sources) {
                // ALL runs the pool query only; its favorites still recur as their own bucket.
                val favorites = labeled.firstOrNull { it.first == MediaSourceKind.POOL }
                    ?.second.orEmpty()
                    .filter { it.isFavorite }
                    .map { it.copy(source = MediaSource(MediaSourceKind.FAVORITE)) }
                if (favorites.isNotEmpty()) {
                    labeled += MediaSourceKind.FAVORITE to favorites
                }
            }
        }

        val videos = if (settings.showVideos && settings.videoSharePercent > 0) {
            plans.flatMap { repository.searchAssets(it.query.copy(mediaKind = MediaKind.VIDEO)).items }
                .distinctBy { it.id }
                .map { it.copy(source = MediaSource(MediaSourceKind.VIDEO)) }
        } else {
            emptyList()
        }
        return dedup(labeled, videos)
    }

    private fun dedup(
        labeled: List<Pair<MediaSourceKind, List<MediaAsset>>>,
        videos: List<MediaAsset>,
    ): Feed {
        val winners = linkedMapOf<String, MediaAsset>()
        for (kind in DEDUP_PRIORITY) {
            for ((bucketKind, items) in labeled) {
                if (bucketKind != kind) continue
                for (item in items) {
                    if (item.id !in winners) winners[item.id] = item
                }
            }
        }
        for (video in videos) {
            if (video.id !in winners) winners[video.id] = video
        }

        val buckets = linkedMapOf<MediaSourceKind, List<String>>()
        for (kind in BUCKET_ORDER) {
            val ids = labeled.filter { it.first == kind }.flatMap { (_, items) -> items.map { it.id } }
            if (ids.isNotEmpty()) buckets[kind] = ids
        }
        val videoIds = videos.map { it.id }
            .filter { winners[it]?.source?.kind == MediaSourceKind.VIDEO }
            .distinct()

        return Feed(
            assets = winners,
            buckets = buckets,
            videos = videoIds.mapNotNull(winners::get),
            distinct = buckets.values.flatten().toSet().size,
        )
    }

    private fun schedule(feed: Feed, settings: AppSettings, random: Random): List<MediaAsset> {
        if (settings.showVideos && settings.videoSharePercent >= VIDEO_ONLY_PERCENT) return feed.videos
        val base = if (settings.shuffle) lottery(feed, random) else chronological(feed)
        val merged = if (settings.showVideos && settings.videoSharePercent > 0 && feed.videos.isNotEmpty()) {
            insertVideos(base, feed.videos, settings.videoSharePercent, random)
        } else {
            base
        }
        return if (settings.showVideos) merged else merged.filter { it.kind == MediaKind.IMAGE }
    }

    private fun chronological(feed: Feed): List<MediaAsset> =
        feed.assets.values
            .filter { it.source?.kind != MediaSourceKind.VIDEO }
            .sortedWith(compareByDescending { it.takenAt })

    private fun lottery(feed: Feed, random: Random): List<MediaAsset> {
        val remaining = linkedMapOf<MediaSourceKind, MutableList<String>>()
        for (kind in BUCKET_ORDER) {
            feed.buckets[kind]?.let { remaining[kind] = it.toMutableList() }
        }
        val used = HashSet<String>(feed.distinct)
        val scheduled = ArrayList<MediaAsset>(feed.distinct)
        while (scheduled.size < feed.distinct) {
            val eligible = remaining.filterValues { ids -> ids.any { it !in used } }
            if (eligible.isEmpty()) break
            val kind = draw(eligible.keys, random) ?: break
            val ids = remaining.getValue(kind)
            val unseen = ids.indices.filter { ids[it] !in used }
            val id = ids.removeAt(unseen[random.nextInt(unseen.size)])
            used += id
            feed.assets[id]?.let { scheduled += it }
        }
        return scheduled
    }

    private fun draw(kinds: Set<MediaSourceKind>, random: Random): MediaSourceKind? {
        var ticket = random.nextInt(kinds.sumOf { SHUFFLE_WEIGHTS.getValue(it) })
        for (kind in kinds) {
            val weight = SHUFFLE_WEIGHTS.getValue(kind)
            if (ticket < weight) return kind
            ticket -= weight
        }
        return null
    }

    private fun insertVideos(
        base: List<MediaAsset>,
        videos: List<MediaAsset>,
        sharePercent: Int,
        random: Random,
    ): List<MediaAsset> {
        val order = videos.shuffled(random)
        if (base.isEmpty()) return order
        val interval = (100.0 / sharePercent.coerceAtLeast(1)).roundToInt().coerceAtLeast(1)
        val result = ArrayList<MediaAsset>(base.size + base.size / interval + 1)
        var drawn = 0
        var cursor = 0
        var sinceVideo = interval
        while (cursor < base.size) {
            if (sinceVideo >= interval) {
                result += order[drawn++ % order.size]
                sinceVideo = 1
            } else {
                result += base[cursor++]
                sinceVideo++
            }
        }
        return result
    }

    private fun plans(settings: AppSettings): List<QueryPlan> {
        if (DisplaySource.ALL in settings.sources) {
            return listOf(QueryPlan(MediaSourceKind.POOL, AssetQuery(size = QUERY_SIZE)))
        }
        return BUCKET_ORDER.mapNotNull { kind ->
            val source = SOURCE_OF[kind] ?: return@mapNotNull null
            if (source !in settings.sources) return@mapNotNull null
            QueryPlan(kind, query(source, settings))
        }
    }

    private fun query(source: DisplaySource, settings: AppSettings): AssetQuery = when (source) {
        DisplaySource.ALL -> AssetQuery(size = QUERY_SIZE)
        DisplaySource.ALBUMS -> AssetQuery(
            albumIds = settings.albumIds.toList().takeIf { it.isNotEmpty() },
            hasAlbums = if (settings.albumIds.isEmpty()) true else null,
            size = QUERY_SIZE,
        )
        DisplaySource.PEOPLE -> AssetQuery(
            personIds = settings.personIds.toList().takeIf { it.isNotEmpty() },
            hasPeople = if (settings.personIds.isEmpty()) true else null,
            size = QUERY_SIZE,
        )
        DisplaySource.TAGS -> AssetQuery(
            tagIds = settings.tagIds.toList().takeIf { it.isNotEmpty() },
            hasTags = if (settings.tagIds.isEmpty()) true else null,
            size = QUERY_SIZE,
        )
        DisplaySource.FAVORITES -> AssetQuery(isFavorite = true, size = QUERY_SIZE)
        DisplaySource.MEMORIES -> AssetQuery(size = QUERY_SIZE)
    }

    private suspend fun label(kind: MediaSourceKind, settings: AppSettings): String? = when (kind) {
        MediaSourceKind.ALBUM -> settings.albumIds.singleOrNull()
            ?.let { id -> repository.albums().firstOrNull { it.id == id }?.name }

        MediaSourceKind.PERSON -> settings.personIds.singleOrNull()
            ?.let { id -> repository.people().firstOrNull { it.id == id }?.name }

        MediaSourceKind.TAG -> settings.tagIds.singleOrNull()
            ?.let { id -> repository.tags().firstOrNull { it.id == id }?.name }

        else -> null
    }

    companion object {
        const val QUERY_SIZE = 250L
        const val MAX_ASSETS = 2000
        const val VIDEO_ONLY_PERCENT = 100

        private val BUCKET_ORDER = listOf(
            MediaSourceKind.POOL,
            MediaSourceKind.ALBUM,
            MediaSourceKind.PERSON,
            MediaSourceKind.TAG,
            MediaSourceKind.FAVORITE,
            MediaSourceKind.MEMORY,
        )

        private val DEDUP_PRIORITY = listOf(
            MediaSourceKind.MEMORY,
            MediaSourceKind.FAVORITE,
            MediaSourceKind.ALBUM,
            MediaSourceKind.PERSON,
            MediaSourceKind.TAG,
            MediaSourceKind.POOL,
        )

        private val SOURCE_OF = mapOf(
            MediaSourceKind.POOL to DisplaySource.ALL,
            MediaSourceKind.ALBUM to DisplaySource.ALBUMS,
            MediaSourceKind.PERSON to DisplaySource.PEOPLE,
            MediaSourceKind.TAG to DisplaySource.TAGS,
            MediaSourceKind.FAVORITE to DisplaySource.FAVORITES,
        )

        val SHUFFLE_WEIGHTS = mapOf(
            MediaSourceKind.POOL to 100,
            MediaSourceKind.ALBUM to 25,
            MediaSourceKind.PERSON to 20,
            MediaSourceKind.TAG to 15,
            MediaSourceKind.FAVORITE to 20,
            MediaSourceKind.MEMORY to 15,
        )
    }
}
