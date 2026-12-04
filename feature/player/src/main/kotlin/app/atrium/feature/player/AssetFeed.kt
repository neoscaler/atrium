package app.atrium.feature.player

import app.atrium.core.common.AppDispatchers
import app.atrium.core.common.AppLogger
import app.atrium.core.model.AppSettings
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import app.atrium.core.model.MediaSource
import app.atrium.core.model.MediaSourceKind
import app.atrium.core.model.MediaFilter
import app.atrium.core.model.PoolMix
import app.atrium.domain.ImmichRepository
import java.time.LocalDateTime
import java.time.OffsetDateTime
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.withContext

/**
 * Loads the asset pool matching the settings. No filter active means the whole
 * library; every active filter narrows that one query instead of adding
 * another bucket.
 */
class AssetFeed @Inject constructor(
    private val repository: ImmichRepository,
    private val dispatchers: AppDispatchers,
) {
    suspend fun load(
        settings: AppSettings,
        random: Random = Random.Default,
        now: LocalDateTime = LocalDateTime.now(),
    ): Result<List<MediaAsset>> =
        withContext(dispatchers.io) {
            try {
                Result.success(order(fetch(settings).map { it.withFreshness(now) }, settings, random).take(MAX_ASSETS))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    private fun MediaAsset.withFreshness(now: LocalDateTime): MediaAsset {
        val taken = takenAtInstant() ?: return this
        if (taken.isBefore(now.minusWeeks(RECENT_WEEKS))) return this
        return if (isRecent) this else copy(isRecent = true)
    }

    private fun MediaAsset.takenAtInstant(): LocalDateTime? = takenAt?.let { raw ->
        runCatching { OffsetDateTime.parse(raw).toLocalDateTime() }
            .recoverCatching { LocalDateTime.parse(raw) }
            .getOrNull()
    }

    private suspend fun fetch(settings: AppSettings): List<MediaAsset> {
        val videoOnly = settings.videoOnly

        val images = if (videoOnly) {
            emptyList()
        } else {
            val source = imageSource(settings)
            pool(settings, MediaKind.IMAGE).map { it.copy(source = source) }
        }

        val videos = if (settings.videosEnabled) {
            pool(settings, MediaKind.VIDEO)
                .map { it.copy(source = MediaSource(MediaSourceKind.VIDEO)) }
        } else {
            emptyList()
        }

        val memories = if (!videoOnly && settings.memoryTypes.isNotEmpty()) {
            repository.memories(settings.memoryTypes)
                .filter { settings.videosEnabled || it.kind != MediaKind.VIDEO }
                .map { it.copy(source = MediaSource(MediaSourceKind.MEMORY)) }
        } else {
            emptyList()
        }

        // Memories first: the badge is the more specific information on a duplicate.
        return (memories + images + videos).distinctBy { it.id }
    }

    /**
     * Bilderpool einer Medienart nach eingestellter Reichweite. [PoolMix.BALANCED]
     * nimmt die neuesten Assets und ergänzt Zufallsfunde aus der ganzen Bibliothek;
     * Duplikate der Zufallsprobe fallen über die ID weg.
     */
    private suspend fun pool(settings: AppSettings, kind: MediaKind): List<MediaAsset> {
        val query = settings.filter.query(kind)
        suspend fun recent() = repository.searchAssets(query).items
        suspend fun sampled(): List<MediaAsset> = try {
            repository.randomAssets(query.copy(size = RANDOM_SIZE))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLogger.e("AssetFeed", "random sample failed, using the recent pool", e)
            emptyList()
        }
        return when (settings.poolMix) {
            PoolMix.RECENT -> recent()
            // Ohne Random-Endpoint (Immich < 3.2) bleibt die neueste Auswahl statt eines leeren Pools.
            PoolMix.RANDOM -> sampled().ifEmpty { recent() }
            PoolMix.BALANCED -> (recent() + sampled()).distinctBy { it.id }
        }
    }

    private suspend fun imageSource(settings: AppSettings): MediaSource {
        val filter = settings.filter
        filter.albumIds.singleOrNull()?.let { id ->
            val name = repository.albums().firstOrNull { it.id == id }?.name
            return MediaSource(MediaSourceKind.ALBUM, name)
        }
        if (filter.albumIds.isNotEmpty()) return MediaSource(MediaSourceKind.ALBUM)
        filter.personIds.singleOrNull()?.let { id ->
            val name = repository.people().firstOrNull { it.id == id }?.name
            return MediaSource(MediaSourceKind.PERSON, name)
        }
        if (filter.personIds.isNotEmpty()) return MediaSource(MediaSourceKind.PERSON)
        filter.tagIds.singleOrNull()?.let { id ->
            val name = repository.tags().firstOrNull { it.id == id }?.name
            return MediaSource(MediaSourceKind.TAG, name)
        }
        if (filter.tagIds.isNotEmpty()) return MediaSource(MediaSourceKind.TAG)
        if (filter.favoritesOnly) return MediaSource(MediaSourceKind.FAVORITE)
        return MediaSource(MediaSourceKind.POOL)
    }

    private fun order(
        assets: List<MediaAsset>,
        settings: AppSettings,
        random: Random,
    ): List<MediaAsset> {
        val videos = assets.filter { it.source?.kind == MediaSourceKind.VIDEO }
        val memories = assets.filter { it.source?.kind == MediaSourceKind.MEMORY }
        val base = assets.filter { it.source?.kind != MediaSourceKind.VIDEO && it.source?.kind != MediaSourceKind.MEMORY }

        if (settings.videoOnly) {
            return videos.shuffled(random)
        }

        val ordered = if (settings.poolMix == PoolMix.RECENT && !settings.shuffle) {
            base.sortedByDescending { it.takenAt }
        } else {
            base.shuffled(random)
        }
        val withVideos = insert(ordered, videos, settings.videoSharePercent, random)
        return insert(withVideos, memories, settings.memorySharePercent, random)
    }

    /** Inserts each item of [extra] once, spaced every `100 / sharePercent` slides. */
    private fun insert(
        base: List<MediaAsset>,
        extra: List<MediaAsset>,
        sharePercent: Int,
        random: Random,
    ): List<MediaAsset> {
        if (extra.isEmpty() || sharePercent <= 0) return base
        val order = extra.shuffled(random)
        if (base.isEmpty()) return order
        val interval = (100.0 / sharePercent.coerceAtMost(100)).roundToInt().coerceAtLeast(1)
        val result = ArrayList<MediaAsset>(base.size + order.size)
        var drawn = 0
        var cursor = 0
        var sinceExtra = interval
        while (cursor < base.size) {
            if (sinceExtra >= interval && drawn < order.size) {
                result += order[drawn++]
                sinceExtra = 1
            } else {
                result += base[cursor++]
                sinceExtra++
            }
        }
        while (drawn < order.size) result += order[drawn++]
        return result
    }

    private val AppSettings.videosEnabled: Boolean
        get() = showVideos && videoSharePercent > 0

    private val AppSettings.videoOnly: Boolean
        get() = showVideos && videoSharePercent >= VIDEO_ONLY_PERCENT

    private fun MediaFilter.query(kind: MediaKind): AssetQuery = AssetQuery(
        albumIds = albumIds.toList().takeIf { it.isNotEmpty() },
        personIds = personIds.toList().takeIf { it.isNotEmpty() },
        tagIds = tagIds.toList().takeIf { it.isNotEmpty() },
        isFavorite = if (favoritesOnly) true else null,
        mediaKind = kind,
        size = QUERY_SIZE,
    )

    companion object {
        const val QUERY_SIZE = 1000L
        const val RANDOM_SIZE = 500L
        const val MAX_ASSETS = 2000
        const val VIDEO_ONLY_PERCENT = 100
        /** Fenster für das Aktuelles-Badge. */
        const val RECENT_WEEKS = 4L
    }
}
