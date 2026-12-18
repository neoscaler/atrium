package app.atrium.feature.player

import app.atrium.core.common.AppDispatchers
import app.atrium.core.common.AppLogger
import app.atrium.core.model.Album
import app.atrium.core.model.AppSettings
import app.atrium.core.model.AssetOrdering
import app.atrium.core.model.AssetQuery
import app.atrium.core.model.MEMORY_BLOCK_SIZE
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaFilter
import app.atrium.core.model.MediaKind
import app.atrium.core.model.MediaSource
import app.atrium.core.model.MediaSourceKind
import app.atrium.core.model.PoolMix
import app.atrium.core.model.VideoMix
import app.atrium.core.model.captureInstant
import app.atrium.core.model.toAssetQuery
import app.atrium.core.model.yearStartInstant
import app.atrium.domain.ImmichRepository
import app.atrium.domain.ShowHistoryRepository
import java.time.LocalDateTime
import java.time.OffsetDateTime
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.floor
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
 *
 * Assets from the last [ShowHistoryRepository] window are skipped, so a new
 * session continues behind what was already on screen instead of restarting at
 * the newest photos.
 */
class AssetFeed @Inject constructor(
    private val repository: ImmichRepository,
    private val dispatchers: AppDispatchers,
    private val showHistory: ShowHistoryRepository,
) {
    fun session(
        settings: AppSettings,
        random: Random = Random.Default,
        now: LocalDateTime = LocalDateTime.now(),
    ): Session = Session(settings, random, now)

    /**
     * Album slideshow: every asset of one album, oldest first. Deliberately no
     * video mix, no memory blocks, no random endpoint and no show history — an
     * explicitly chosen album must play completely and in story order.
     */
    fun albumSession(
        album: Album,
        settings: AppSettings,
        random: Random = Random.Default,
        now: LocalDateTime = LocalDateTime.now(),
    ): Session = Session(settings, random, now, album)

    inner class Session internal constructor(
        private val settings: AppSettings,
        private val random: Random,
        private val now: LocalDateTime,
        private val album: Album? = null,
    ) {
        private val seen = HashSet<String>()
        private var recent: Set<String> = emptySet()
        private var historyLoaded = false
        private var ignoreHistory = false
        private var imageCursor: String? = null
        private var videoCursor: String? = null
        private var imagesExhausted = false
        private var videosExhausted = false
        private var randomUnavailable = false
        private var randomExhausted = false
        private var imageLabel: MediaSource? = null
        private var memoriesLoaded = false
        private var memoryPool: List<MediaAsset> = emptyList()
        private var albumCursor: String? = null
        private var albumExhausted = false
        private val recentBuffer = ArrayDeque<MediaAsset>()
        private val randomImageDeck = ArrayDeque<MediaAsset>()
        private var randomImagePoolComplete = false
        private val videoQueue = ArrayDeque<MediaAsset>()
        private var videoCarry = 0.0
        private var slidesUntilMemoryBlock = INITIAL_MEMORY_BLOCK_DELAY

        suspend fun nextPage(): Result<FeedPage> = withContext(dispatchers.io) {
            try {
                if (album != null) {
                    Result.success(nextAlbumPage(album))
                } else {
                    loadHistory()
                    var page: List<MediaAsset> = emptyList()
                    var attempt = 0
                    while (attempt < MAX_PAGE_ATTEMPTS) {
                        page = buildPage(respectHistory = !ignoreHistory)
                        if (page.isNotEmpty() || !hasMore()) break
                        attempt++
                    }
                    if (page.isEmpty() && !ignoreHistory && recent.isNotEmpty() &&
                        (imagesExhausted || randomImagePoolComplete)
                    ) {
                        // Historie deckt den sichtbaren Bereich: einmal ohne Sichtfenster neu scannen.
                        ignoreHistory = true
                        resetCursors()
                        page = buildPage(respectHistory = false)
                    }
                    if (page.isEmpty() && isPoolExhausted()) randomExhausted = true
                    Result.success(FeedPage(page, hasMore = page.isNotEmpty() && hasMore()))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        private suspend fun nextAlbumPage(album: Album): FeedPage {
            if (albumExhausted) return FeedPage(emptyList(), hasMore = false)
            val page = repository.searchAssets(
                AssetQuery(
                    albumIds = listOf(album.id),
                    size = ALBUM_PAGE_SIZE.toLong(),
                    cursor = albumCursor,
                    withExif = settings.needsExif,
                    withPeople = settings.showPeople,
                    order = AssetOrdering.OLDEST_FIRST,
                ),
            )
            albumCursor = page.nextCursor
            albumExhausted = page.nextCursor == null
            val assets = page.items
                .filter { it.id !in seen }
                .map { asset ->
                    seen += asset.id
                    asset.copy(source = MediaSource(MediaSourceKind.ALBUM, album.name))
                }
            return FeedPage(assets, hasMore = !albumExhausted)
        }

        private suspend fun buildPage(respectHistory: Boolean): List<MediaAsset> {
            val ordered = if (settings.videoMix.videoOnly) {
                takeVideos(baseCount = 0, respectHistory = respectHistory)
                    .shuffled(random)
                    .map { it.copy(source = MediaSource(MediaSourceKind.VIDEO)) }
            } else {
                val source = imageSource()
                val images = fetchImages(respectHistory)
                    .shuffled(random)
                    .map { it.copy(source = source) }
                val videos = takeVideos(images.size, respectHistory)
                    .shuffled(random)
                    .map { it.copy(source = MediaSource(MediaSourceKind.VIDEO)) }
                scheduleMemoryBlocks(mergeVideos(images, videos))
            }

            val memoryIds = ordered
                .filter { it.source?.kind == MediaSourceKind.MEMORY }
                .map { it.id }
                .toSet()
            val emitted = ordered
                .filter { asset ->
                    when {
                        asset.source?.kind != MediaSourceKind.MEMORY && asset.id in memoryIds -> false
                        asset.id in seen -> false
                        respectHistory && asset.id in recent -> false
                        else -> {
                            seen.add(asset.id)
                            true
                        }
                    }
                }
                .map { it.withFreshness(now) }
            rememberShown(emitted.map { it.id })
            return emitted
        }

        private suspend fun loadHistory() {
            if (historyLoaded) return
            historyLoaded = true
            recent = try {
                showHistory.recentAssets()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLogger.e("AssetFeed", "show history unavailable", e)
                emptySet()
            }
        }

        private suspend fun rememberShown(ids: List<String>) {
            if (ids.isEmpty()) return
            try {
                showHistory.recordShown(ids)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLogger.e("AssetFeed", "show history write failed", e)
            }
        }

        private suspend fun fetchImages(respectHistory: Boolean): List<MediaAsset> {
            return when (settings.poolMix) {
                PoolMix.RECENT -> takeRecent(PAGE_SIZE, respectHistory)
                // Ohne Random-Endpoint (Immich < 3.2) bleibt die neueste Auswahl statt eines leeren Pools.
                PoolMix.RANDOM -> drawRandomImages(PAGE_SIZE, respectHistory)
                    ?: takeRecent(PAGE_SIZE, respectHistory)
                PoolMix.BALANCED -> takeRecent(RECENT_PART, respectHistory) +
                    (drawRandomImages(RANDOM_PART, respectHistory) ?: emptyList())
            }
        }

        /**
         * Immich zieht pro Aufruf unabhängig mit Zurücklegen. Ein großer Stapel
         * lokal gemischt und gegen [seen]/Historie gefiltert macht daraus eine
         * Sitzung ohne Wiederholung und spart viele kleine Random-Abfragen.
         */
        private suspend fun drawRandomImages(count: Int, respectHistory: Boolean): List<MediaAsset>? {
            if (randomUnavailable || randomExhausted) return null
            val result = ArrayList<MediaAsset>(count)
            val picked = HashSet<String>()
            var attempts = 0
            while (result.size < count && attempts < MAX_RANDOM_BATCH_ATTEMPTS) {
                if (randomImageDeck.isEmpty()) {
                    if (randomImagePoolComplete) break
                    val batch = randomAssets(MediaKind.IMAGE, RANDOM_BATCH_SIZE)
                        ?: return result.ifEmpty { null }
                    // Weniger als das Limit geliefert heißt: Immich hat den ganzen Pool ausgeschöpft.
                    if (batch.size < RANDOM_BATCH_SIZE) randomImagePoolComplete = true
                    val fresh = batch
                        .filter { it.id !in seen && !(respectHistory && it.id in recent) && it.id !in picked }
                        .distinctBy { it.id }
                        .shuffled(random)
                    if (fresh.isNotEmpty()) randomImageDeck.addAll(fresh)
                }
                while (result.size < count && randomImageDeck.isNotEmpty()) {
                    val asset = randomImageDeck.removeFirst()
                    if (asset.id in seen || (respectHistory && asset.id in recent)) continue
                    if (picked.add(asset.id)) result += asset
                }
                attempts++
            }
            return result
        }

        /**
         * Die neuesten Fotos kommen blockweise und gemischt: Ein Schub neuer Aufnahmen
         * verteilt sich über mehrere Seiten, statt geschlossen die erste Seite zu füllen.
         */
        private suspend fun takeRecent(count: Int, respectHistory: Boolean): List<MediaAsset> {
            if (recentBuffer.size < count) {
                recentBuffer.addAll(
                    recentImages(RECENT_BUFFER_SIZE, respectHistory).shuffled(random),
                )
            }
            val result = ArrayList<MediaAsset>(minOf(count, recentBuffer.size))
            while (result.size < count && recentBuffer.isNotEmpty()) {
                result += recentBuffer.removeFirst()
            }
            return result
        }

        /**
         * Videos werden über die Seitengrenze hinweg dosiert: der Bruchteil eines
         * Videos wandert als Rest in die nächste Seite. Ein Video landet immer in
         * einer eigenen Lücke, damit nie zwei direkt hintereinander laufen.
         */
        private suspend fun takeVideos(baseCount: Int, respectHistory: Boolean): List<MediaAsset> {
            val mix = settings.videoMix
            if (!mix.videosEnabled) return emptyList()
            if (mix.videoOnly) return fetchVideos(VIDEO_ONLY_PAGE_SIZE, respectHistory)

            val count = nextVideoCount(baseCount)
            if (count <= 0) return emptyList()
            val result = ArrayList<MediaAsset>(count)
            var attempts = 0
            while (result.size < count && attempts < MAX_VIDEO_FILL_ATTEMPTS) {
                if (videoQueue.isEmpty()) {
                    val fetched = fetchVideos(maxOf(count - result.size, MIN_VIDEO_CHUNK), respectHistory)
                    if (fetched.isEmpty()) break
                    videoQueue.addAll(fetched)
                }
                while (result.size < count && videoQueue.isNotEmpty()) {
                    val video = videoQueue.removeFirst()
                    if (video.id in seen || (respectHistory && video.id in recent)) continue
                    result += video
                }
                attempts++
            }
            if (result.size < count) videoCarry = 0.0
            return result
        }

        private fun nextVideoCount(baseCount: Int): Int {
            if (baseCount <= 0) return 0
            val share = settings.videoMix.sharePercent / 100.0
            val target = baseCount * share / (1 - share) + videoCarry
            val count = floor(target).toInt().coerceIn(0, baseCount)
            videoCarry = (target - floor(target)).coerceIn(0.0, 0.99)
            return count
        }

        private suspend fun fetchVideos(size: Int, respectHistory: Boolean): List<MediaAsset> {
            if (size <= 0) return emptyList()
            val recentPart = if (size == 1) 1 else (size * 2 / 3).coerceAtLeast(1)
            val randomPart = size - recentPart
            return when (settings.poolMix) {
                PoolMix.RECENT -> recentVideos(size, respectHistory)
                PoolMix.RANDOM -> randomAssets(MediaKind.VIDEO, size)
                    ?: recentVideos(size, respectHistory)
                PoolMix.BALANCED -> recentVideos(recentPart, respectHistory) +
                    if (randomPart > 0) {
                        randomAssets(MediaKind.VIDEO, randomPart) ?: emptyList()
                    } else {
                        emptyList()
                    }
            }
        }

        private fun mergeVideos(base: List<MediaAsset>, videos: List<MediaAsset>): List<MediaAsset> {
            if (videos.isEmpty()) return base
            if (base.isEmpty()) return videos
            val gaps = HashSet<Int>()
            while (gaps.size < videos.size && gaps.size <= base.size) {
                gaps += random.nextInt(base.size + 1)
            }
            val result = ArrayList<MediaAsset>(base.size + videos.size)
            var next = 0
            for (i in base.indices) {
                if (i in gaps) result += videos[next++]
                result += base[i]
            }
            while (next < videos.size) result += videos[next++]
            return result
        }

        /** Erinnerungen erscheinen als kurzer Block, nicht als Einzelfoto-Streuung. */
        private suspend fun scheduleMemoryBlocks(assets: List<MediaAsset>): List<MediaAsset> {
            if (!settings.memoriesEnabled) return assets
            var scheduled: MutableList<MediaAsset>? = null
            for ((index, asset) in assets.withIndex()) {
                if (slidesUntilMemoryBlock <= 0) {
                    val block = drawMemoryBlock()
                    if (block.isNotEmpty()) {
                        if (scheduled == null) scheduled = assets.take(index).toMutableList()
                        scheduled += block
                        slidesUntilMemoryBlock = slidesPerMemoryBlock()
                    } else {
                        slidesUntilMemoryBlock = Int.MAX_VALUE
                    }
                }
                scheduled?.add(asset)
                slidesUntilMemoryBlock--
            }
            return scheduled ?: assets
        }

        private fun slidesPerMemoryBlock(): Int =
            (settings.memoryCadence.minutes * 60 / settings.displayIntervalSeconds.coerceAtLeast(1))
                .coerceAtLeast(MIN_MEMORY_BLOCK_GAP)

        private suspend fun drawMemoryBlock(): List<MediaAsset> {
            loadMemoriesIfNeeded()
            if (memoryPool.isEmpty()) return emptyList()
            val block = memoryPool.take(MEMORY_BLOCK_SIZE)
            memoryPool = memoryPool.drop(block.size)
            return block.map { it.copy(source = MediaSource(MediaSourceKind.MEMORY)) }
        }

        private suspend fun loadMemoriesIfNeeded() {
            if (memoriesLoaded) return
            memoriesLoaded = true
            val yearStart = settings.filter.takenFromYear?.let { yearStartInstant(it) }
            memoryPool = try {
                repository.memories(settings.memoryTypes)
                    .filter { settings.videoMix.videosEnabled || it.kind != MediaKind.VIDEO }
                    // Memories ignorieren den Zeitschnitt der Suche, deshalb hier filtern.
                    .filter { asset ->
                        yearStart == null ||
                            captureInstant(asset.takenAt)?.let { !it.isBefore(yearStart) } ?: true
                    }
                    // Bewertung kommt ebenfalls nicht aus dem Memory-Endpoint; clientseitig filtern.
                    .filter { asset ->
                        settings.minRating?.let { (asset.rating ?: -1) >= it } ?: true
                    }
                    .distinctBy { it.id }
                    .shuffled(random)
                    .let { pool ->
                        if (ignoreHistory) {
                            pool
                        } else {
                            pool.filterNot { it.id in recent }.ifEmpty { pool }
                        }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AppLogger.e("AssetFeed", "memories failed", e)
                emptyList()
            }
        }

        /** Blättert über Seiten, die nur bereits gezeigte Assets enthalten. */
        private suspend fun recentImages(size: Int, respectHistory: Boolean): List<MediaAsset> {
            var scanned = 0
            while (!imagesExhausted && scanned < MAX_HISTORY_SKIP_PAGES) {
                val page = repository.searchAssets(query(MediaKind.IMAGE, size, imageCursor))
                imageCursor = page.nextCursor
                if (page.nextCursor == null) imagesExhausted = true
                val fresh = if (respectHistory) page.items.filterNot { it.id in recent } else page.items
                if (fresh.isNotEmpty() || imagesExhausted) return fresh
                scanned++
            }
            return emptyList()
        }

        private suspend fun recentVideos(size: Int, respectHistory: Boolean): List<MediaAsset> {
            var scanned = 0
            while (!videosExhausted && scanned < MAX_HISTORY_SKIP_PAGES) {
                val page = repository.searchAssets(query(MediaKind.VIDEO, size, videoCursor))
                videoCursor = page.nextCursor
                if (page.nextCursor == null) videosExhausted = true
                val fresh = if (respectHistory) page.items.filterNot { it.id in recent } else page.items
                if (fresh.isNotEmpty() || videosExhausted) return fresh
                scanned++
            }
            return emptyList()
        }

        /** `null` means the random endpoint is unavailable and the recent pool should take over. */
        private suspend fun randomAssets(kind: MediaKind, size: Int): List<MediaAsset>? {
            if (randomUnavailable || randomExhausted) return null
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

        private suspend fun imageSource(): MediaSource =
            imageLabel ?: mediaSourceFor(settings).also { imageLabel = it }

        private fun resetCursors() {
            imageCursor = null
            videoCursor = null
            imagesExhausted = false
            videosExhausted = false
            recentBuffer.clear()
            randomImageDeck.clear()
            randomImagePoolComplete = false
            videoQueue.clear()
        }

        private fun isPoolExhausted(): Boolean =
            if (settings.videoMix.videoOnly) videosExhausted else imagesExhausted

        private fun hasMore(): Boolean {
            if (settings.videoMix.videoOnly) return !videosExhausted || randomEnabled()
            return when (settings.poolMix) {
                PoolMix.RECENT -> !imagesExhausted
                PoolMix.RANDOM -> randomEnabled() || !imagesExhausted
                PoolMix.BALANCED -> !imagesExhausted || randomEnabled()
            }
        }

        private fun randomEnabled(): Boolean =
            !randomUnavailable && !randomExhausted && settings.poolMix != PoolMix.RECENT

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

    /** EXIF wird für Ort/Datum und für alle Metadaten-Zeilen gebraucht, auch für die Bewertung. */
    private val AppSettings.needsExif: Boolean
        get() = showExif || showCamera || showDescription || minRating != null

    private fun MediaFilter.query(kind: MediaKind, size: Long): AssetQuery =
        toAssetQuery().copy(mediaKind = kind, size = size)

    companion object {
        /** Metadata records per page; photo slides per session chunk. */
        const val PAGE_SIZE = 100
        const val RECENT_PART = 33
        const val RANDOM_PART = PAGE_SIZE - RECENT_PART
        /** Maximalgröße von `/search/random`; ein Stapel deckt mehrere Seiten ab. */
        const val RANDOM_BATCH_SIZE = 1000
        /** Album page size; a whole album is walked cursor by cursor, oldest first. */
        const val ALBUM_PAGE_SIZE = 100
        /** Neueste Fotos pro Mischblock; verteilt einen Schub neuer Aufnahmen über Seiten. */
        const val RECENT_BUFFER_SIZE = 300
        const val VIDEO_ONLY_PAGE_SIZE = 20
        const val MAX_ASSETS = 2000
        const val MIN_VIDEO_CHUNK = 5
        const val INITIAL_MEMORY_BLOCK_DELAY = 1
        const val MIN_MEMORY_BLOCK_GAP = 10
        /** Fenster für das Aktuelles-Badge. */
        const val RECENT_WEEKS = 4L
        private const val MAX_PAGE_ATTEMPTS = 2
        private const val MAX_RANDOM_BATCH_ATTEMPTS = 2
        private const val MAX_HISTORY_SKIP_PAGES = 10
        private const val MAX_VIDEO_FILL_ATTEMPTS = 2
    }
}
