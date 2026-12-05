package app.atrium.feature.player

import app.atrium.core.common.AppDispatchers
import app.atrium.core.common.AppLogger
import app.atrium.core.model.AppSettings
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaFilter
import app.atrium.core.model.MediaKind
import app.atrium.core.model.MediaSource
import app.atrium.core.model.MediaSourceKind
import app.atrium.core.model.PoolMix
import app.atrium.core.model.captureInstant
import app.atrium.core.model.yearStartInstant
import app.atrium.core.model.yearStartIso
import app.atrium.domain.ImmichRepository
import java.time.LocalDateTime
import java.time.OffsetDateTime
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.withContext

/** One demand-driven chunk of the slideshow pool. */
data class FeedPage(
    val assets: List<MediaAsset>,
    val hasMore: Boolean,
)

/**
 * Builds the asset pool matching the settings. No filter active means the whole
 * library; every active filter narrows that one query instead of adding
 * another bucket.
 *
 * Assets are loaded in small pages on demand ([Session.nextPage]) instead of
 * fetching the whole pool at once, so only the metadata close to the slideshow
 * is transferred. Callers must invoke [Session.nextPage] sequentially.
 */
class AssetFeed @Inject constructor(
    private val repository: ImmichRepository,
    private val dispatchers: AppDispatchers,
) {
    fun session(
        settings: AppSettings,
        random: Random = Random.Default,
        now: LocalDateTime = LocalDateTime.now(),
    ): Session = Session(settings, random, now)

    inner class Session internal constructor(
        private val settings: AppSettings,
        private val random: Random,
        private val now: LocalDateTime,
    ) {
        private val seen = HashSet<String>()
        private var imageCursor: String? = null
        private var videoCursor: String? = null
        private var imagesExhausted = false
        private var videosExhausted = false
        private var randomUnavailable = false
        private var imageLabel: MediaSource? = null
        private var memoriesLoaded = false
        private var memoryPool: List<MediaAsset> = emptyList()

        suspend fun nextPage(): Result<FeedPage> = withContext(dispatchers.io) {
            try {
                var page: List<MediaAsset> = emptyList()
                var attempt = 0
                while (attempt < MAX_PAGE_ATTEMPTS) {
                    page = buildPage()
                    if (page.isNotEmpty() || !hasMore()) break
                    attempt++
                }
                Result.success(FeedPage(page, hasMore = page.isNotEmpty() && hasMore()))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        private suspend fun buildPage(): List<MediaAsset> {
            val images = if (settings.videoOnly) emptyList() else fetchImages()
            val videos = if (settings.videosEnabled) fetchVideos() else emptyList()
            val memories = takeMemories()

            val combined = buildList {
                addAll(memories.map { it.copy(source = MediaSource(MediaSourceKind.MEMORY)) })
                addAll(images.map { it.copy(source = imageSource()) })
                addAll(videos.map { it.copy(source = MediaSource(MediaSourceKind.VIDEO)) })
            }.distinctBy { it.id }
                .filter { seen.add(it.id) }
                .map { it.withFreshness(now) }

            return order(combined, settings, random)
        }

        private suspend fun fetchImages(): List<MediaAsset> {
            val recentPart = if (settings.poolMix == PoolMix.RECENT) PAGE_SIZE else RECENT_PART
            val sampled = suspend { randomAssets(MediaKind.IMAGE, RANDOM_PART) }
            return when (settings.poolMix) {
                PoolMix.RECENT -> recentImages(recentPart)
                // Ohne Random-Endpoint (Immich < 3.2) bleibt die neueste Auswahl statt eines leeren Pools.
                PoolMix.RANDOM -> sampled() ?: recentImages(PAGE_SIZE)
                PoolMix.BALANCED -> recentImages(recentPart) + (sampled() ?: emptyList())
            }
        }

        private suspend fun fetchVideos(): List<MediaAsset> {
            val size = videoPageSize()
            if (size <= 0) return emptyList()
            val recentPart = if (size == 1) 1 else (size * 2 / 3).coerceAtLeast(1)
            val randomPart = size - recentPart
            return when (settings.poolMix) {
                PoolMix.RECENT -> recentVideos(size)
                PoolMix.RANDOM -> randomAssets(MediaKind.VIDEO, size) ?: recentVideos(size)
                PoolMix.BALANCED -> recentVideos(recentPart) +
                    if (randomPart > 0) randomAssets(MediaKind.VIDEO, randomPart) ?: emptyList() else emptyList()
            }
        }

        private suspend fun recentImages(size: Int): List<MediaAsset> {
            if (imagesExhausted) return emptyList()
            val page = repository.searchAssets(query(MediaKind.IMAGE, size, imageCursor))
            imageCursor = page.nextCursor
            if (page.nextCursor == null) imagesExhausted = true
            return page.items
        }

        private suspend fun recentVideos(size: Int): List<MediaAsset> {
            if (videosExhausted) return emptyList()
            val page = repository.searchAssets(query(MediaKind.VIDEO, size, videoCursor))
            videoCursor = page.nextCursor
            if (page.nextCursor == null) videosExhausted = true
            return page.items
        }

        /** `null` means the random endpoint is unavailable and the recent pool should take over. */
        private suspend fun randomAssets(kind: MediaKind, size: Int): List<MediaAsset>? {
            if (randomUnavailable) return null
            return try {
                repository.randomAssets(query(kind, size))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                randomUnavailable = true
                AppLogger.e("AssetFeed", "random sample failed, using the recent pool", e)
                null
            }
        }

        private suspend fun takeMemories(): List<MediaAsset> {
            if (settings.videoOnly || settings.memoryTypes.isEmpty() || settings.memorySharePercent <= 0) {
                return emptyList()
            }
            if (!memoriesLoaded) {
                memoriesLoaded = true
                val yearStart = settings.filter.takenFromYear?.let { yearStartInstant(it) }
                memoryPool = try {
                    repository.memories(settings.memoryTypes)
                        .filter { settings.videosEnabled || it.kind != MediaKind.VIDEO }
                        // Memories ignorieren den Zeitschnitt der Suche, deshalb hier filtern.
                        .filter { asset ->
                            yearStart == null ||
                                captureInstant(asset.takenAt)?.let { !it.isBefore(yearStart) } ?: true
                        }
                        // Bewertung kommt ebenfalls nicht aus dem Memory-Endpoint; clientseitig filtern.
                        .filter { asset ->
                            settings.minRating?.let { (asset.rating ?: -1) >= it } ?: true
                        }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    AppLogger.e("AssetFeed", "memories failed", e)
                    emptyList()
                }
            }
            if (memoryPool.isEmpty()) return emptyList()
            val slots = (PAGE_SIZE * settings.memorySharePercent / 100).coerceAtLeast(1)
            val page = memoryPool.take(slots)
            memoryPool = memoryPool.drop(slots)
            return page
        }

        private suspend fun imageSource(): MediaSource =
            imageLabel ?: mediaSourceFor(settings).also { imageLabel = it }

        private fun hasMore(): Boolean {
            if (settings.videoOnly) return !videosExhausted || randomEnabled()
            return when (settings.poolMix) {
                PoolMix.RECENT -> !imagesExhausted
                PoolMix.RANDOM -> randomEnabled() || !imagesExhausted
                PoolMix.BALANCED -> !imagesExhausted || randomEnabled()
            }
        }

        private fun randomEnabled(): Boolean =
            !randomUnavailable && settings.poolMix != PoolMix.RECENT

        private fun videoPageSize(): Int {
            if (!settings.videosEnabled) return 0
            if (settings.videoOnly) return VIDEO_ONLY_PAGE_SIZE
            val share = settings.videoSharePercent.coerceIn(1, 99)
            return ceil(PAGE_SIZE * share / (100 - share).toDouble()).toInt().coerceIn(1, MAX_VIDEO_PAGE)
        }

        private fun query(
            kind: MediaKind,
            size: Int,
            cursor: String? = null,
        ): AssetQuery = settings.filter.query(kind, size = size.toLong()).copy(
            cursor = cursor,
            withExif = settings.needsExif,
            withPeople = settings.showPeople,
        )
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

    private suspend fun mediaSourceFor(settings: AppSettings): MediaSource {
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

        val ordered = base.shuffled(random)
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

    /** EXIF wird für Ort/Datum und für alle Metadaten-Zeilen gebraucht, auch für die Bewertung. */
    private val AppSettings.needsExif: Boolean
        get() = showExif || showCamera || showDescription || minRating != null

    private val AppSettings.videoOnly: Boolean
        get() = showVideos && videoSharePercent >= VIDEO_ONLY_PERCENT

    private fun MediaFilter.query(kind: MediaKind, size: Long): AssetQuery = AssetQuery(
        albumIds = albumIds.toList().takeIf { it.isNotEmpty() },
        personIds = personIds.toList().takeIf { it.isNotEmpty() },
        tagIds = tagIds.toList().takeIf { it.isNotEmpty() },
        isFavorite = if (favoritesOnly) true else null,
        takenAfter = takenFromYear?.let { yearStartIso(it) },
        mediaKind = kind,
        size = size,
        excludedAlbumIds = excludedAlbumIds,
        excludedPersonIds = excludedPersonIds,
        excludedTagIds = excludedTagIds,
        minRating = minRating,
    )

    companion object {
        /** Metadata records per page; at 15 s roughly 25 minutes of slides. */
        const val PAGE_SIZE = 100
        const val RECENT_PART = 66
        const val RANDOM_PART = PAGE_SIZE - RECENT_PART
        const val VIDEO_ONLY_PAGE_SIZE = 20
        const val MAX_VIDEO_PAGE = 100
        const val MAX_ASSETS = 2000
        const val VIDEO_ONLY_PERCENT = 100
        /** Fenster für das Aktuelles-Badge. */
        const val RECENT_WEEKS = 4L
        private const val MAX_PAGE_ATTEMPTS = 2
    }
}
