package app.atrium.feature.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atrium.core.common.AppDispatchers
import app.atrium.core.common.AppLogger
import app.atrium.core.input.DisplayInput
import app.atrium.core.model.AppError
import app.atrium.core.model.AppSettings
import app.atrium.core.model.FaceBox
import app.atrium.core.model.MediaAsset
import app.atrium.core.model.MediaKind
import app.atrium.core.model.WeatherNow
import app.atrium.core.model.isSleepMinute
import app.atrium.core.model.sleepWindowActive
import app.atrium.domain.WeatherRepository
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.ImmichRepository
import app.atrium.domain.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalTime
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val feed: AssetFeed,
    private val repository: ImmichRepository,
    private val settingsRepository: AppSettingsRepository,
    private val weatherRepository: WeatherRepository,
    private val locationRepository: LocationRepository,
    private val dispatchers: AppDispatchers,
) : ViewModel() {

    data class UiState(
        val assets: List<MediaAsset> = emptyList(),
        /** Seiten der aktuellen Ausrichtung: im Querformat oft zwei Hochkant-Fotos. */
        val pages: List<PlayerPage> = emptyList(),
        val index: Int = 0,
        val direction: Int = 1, // 1 = vorwärts (Slide nach links), -1 = zurück (Slide nach rechts)
        val isPlaying: Boolean = true,
        /** Bildschirmschoner im Nachtmodus: Slideshow steht, bis es wieder hell wird. */
        val nightDim: Boolean = false,
        /** Schlafffenster aktiv: schwarze Bühne mit gedimmter Uhr. */
        val sleeping: Boolean = false,
        /** Nachtmodus wurde durch Tippen oder Licht geweckt; das Fenster pausiert dann nicht. */
        val sleepOverridden: Boolean = false,
        val showControls: Boolean = false,
        // Faces pro Asset-ID: bleiben beim Advance stabil, damit das ausgleitende Bild
        // mitten in der Slide-Transition nicht den Fokus wechselt
        val facesById: Map<String, List<FaceBox>> = emptyMap(),
        val loading: Boolean = true,
        val error: AppError? = null,
        val noMedia: Boolean = false,
        val settings: AppSettings = AppSettings(),
        val weather: WeatherNow? = null,
        val windowLandscape: Boolean = false,
    ) {
        val page: PlayerPage? get() = pages.getOrNull(index)
        val current: MediaAsset? get() = page?.first
        val partner: MediaAsset? get() = page?.second
        val previous: PlayerPage? get() = pages.getOrNull(index - 1)
        val sleepActive: Boolean get() = sleeping && !sleepOverridden
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var feedKey: String = ""
    private var feedJob: Job? = null
    private var session: AssetFeed.Session? = null
    private var feedGeneration = 0
    private var feedExhausted = false
    private var lastWeatherLoad = 0L

    companion object {
        const val WEATHER_REFRESH_MS = 10 * 60 * 1000L
        const val ERROR_RETRY_MS = 30_000L
        /** Next page is requested this many slides before the end of the list. */
        const val APPEND_THRESHOLD = 20
        const val SLEEP_CHECK_MS = 15_000L
    }

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                val key = "${settings.filter}|${settings.memoryTypes}|${settings.memoryCadence}|" +
                    "${settings.videoMix}|" +
                    "${settings.poolMix}|${settings.photoInfo}"
                _state.update { it.copy(settings = settings) }
                if (key != feedKey) {
                    feedKey = key
                    reload()
                }
            }
        }
        viewModelScope.launch {
            while (true) {
                val s = _state.value
                val current = s.current
                when {
                    // Fehler (z. B. kein Netz): automatisch retry, damit der Player von allein wieder anläuft
                    !s.loading && s.error != null -> {
                        delay(ERROR_RETRY_MS)
                        if (_state.value.error != null && !_state.value.loading) reload()
                    }
                    s.isPlaying && !s.nightDim && !s.sleepActive &&
                        current != null && current.kind == MediaKind.IMAGE -> {
                        delay(s.settings.displayIntervalSeconds * 1000L)
                        if (_state.value.isPlaying && !_state.value.sleepActive &&
                            _state.value.current?.id == current.id
                        ) {
                            advance()
                        }
                    }
                    else -> delay(500)
                }
            }
        }
        viewModelScope.launch {
            // Eigener Takt, damit das Fenster auch während einer langen Anzeigedauer greift.
            while (true) {
                val settings = _state.value.settings
                val now = LocalTime.now()
                val sleeping = settings.sleepWindowActive && isSleepMinute(
                    minuteOfDay = now.hour * 60 + now.minute,
                    startMinute = settings.sleepStartMinute,
                    endMinute = settings.sleepEndMinute,
                )
                if (sleeping != _state.value.sleeping) {
                    _state.update { it.copy(sleeping = sleeping) }
                }
                delay(SLEEP_CHECK_MS)
            }
        }
        viewModelScope.launch {
            // Gesichter + Wetter des aktuellen Assets nachladen
            _state.collect { s ->
                val current = s.current
                if (current != null) {
                    // Nachbar (Portrait-Paar im Landscape) braucht eigene Gesichter für den Crop
                    val ids = listOfNotNull(
                        current.id,
                        s.partner?.id,
                    ).filterNot { it in s.facesById }
                    if (ids.isNotEmpty()) {
                        val loaded = ids.associateWith { id ->
                            runCatching { repository.facesFor(id) }
                                .getOrElse { e ->
                                    AppLogger.e("Player", "facesFor failed: $id", e)
                                    emptyList()
                                }
                        }
                        if (_state.value.current?.id == current.id) {
                            _state.update { st ->
                                val merged = st.facesById + loaded
                                st.copy(
                                    facesById = if (merged.size > 20) {
                                        merged.toList().takeLast(20).toMap()
                                    } else {
                                        merged
                                    },
                                )
                            }
                        }
                    }
                }
                loadWeatherIfNeeded(s)
            }
        }
    }

    private fun loadWeatherIfNeeded(s: UiState) {
        if (!s.settings.showWeather) return
        if (System.currentTimeMillis() - lastWeatherLoad < WEATHER_REFRESH_MS) return
        viewModelScope.launch(dispatchers.io) {
            val location = locationRepository.currentLocation()
                .getOrElse { e ->
                    AppLogger.e("Player", "location unavailable, weather skipped", e)
                    return@launch
                }
            lastWeatherLoad = System.currentTimeMillis()
            weatherRepository.currentWeather(location.first, location.second)
                .onSuccess { weather -> _state.update { it.copy(weather = weather) } }
                .onFailure { e -> AppLogger.e("Player", "weather load failed", e) }
        }
    }

    fun onInput(input: DisplayInput) {
        when (input) {
            DisplayInput.Next -> advance()
            DisplayInput.Previous -> previous()
            DisplayInput.Tap -> _state.update { it.copy(showControls = !it.showControls) }
            DisplayInput.Center -> _state.update { it.copy(showControls = !it.showControls) }
            DisplayInput.Back -> _state.update { it.copy(showControls = false) }
        }
    }

    fun togglePause() = _state.update { it.copy(isPlaying = !it.isPlaying) }

    fun setNightDim(dim: Boolean) = _state.update { s ->
        if (s.nightDim == dim) s else s.copy(nightDim = dim)
    }

    fun setSleepOverridden(overridden: Boolean) = _state.update { s ->
        if (s.sleepOverridden == overridden) s else s.copy(sleepOverridden = overridden)
    }

    fun hideControls() = _state.update { it.copy(showControls = false) }

    fun onVideoEnded(assetId: String) = advanceIfCurrent(assetId)

    /** A failed video skips immediately; without this the player would hang on it forever. */
    fun onVideoFailed(assetId: String) = advanceIfCurrent(assetId)

    private fun advanceIfCurrent(assetId: String) {
        // Listener callbacks can arrive for a slide that already left the screen.
        // Ein im Nachtmodus zu Ende gelaufenes Video darf trotzdem weiterrücken,
        // sonst bliebe der Player nach dem Aufwachen auf dem letzten Frame stehen.
        if (_state.value.current?.id == assetId) advance(respectNightDim = false)
    }

    fun setWindowLandscape(landscape: Boolean) {
        _state.update { s ->
            if (s.windowLandscape == landscape) return@update s
            val currentId = s.current?.id
            val pages = PlayerPages.build(s.assets, landscape)
            val index = pages.indexOfFirst { it.first.id == currentId }
            s.copy(
                windowLandscape = landscape,
                pages = pages,
                index = if (index >= 0) index else 0,
            )
        }
    }

    fun advance() = advance(respectNightDim = true)

    private fun advance(respectNightDim: Boolean) {
        val state = _state.value
        if (state.pages.isEmpty()) return
        // Im Nachtmodus und im Schlafffenster bleibt das aktuelle Bild stehen.
        if (respectNightDim && (state.nightDim || state.sleepActive)) return
        val appendAt = (state.pages.size - 1 - APPEND_THRESHOLD).coerceAtLeast(0)
        if (state.index >= appendAt) requestNextPage()
        _state.update { s ->
            if (s.pages.isEmpty()) {
                s
            } else {
                s.copy(index = (s.index + 1) % s.pages.size, direction = 1, showControls = false)
            }
        }
        val after = _state.value
        // Liste durchlaufen und kein Nachladen mehr möglich -> neu starten (reshuffle)
        if (after.index == 0 && after.assets.isNotEmpty() && after.isPlaying && feedExhausted) {
            reload()
        }
    }

    fun previous() {
        _state.update { s ->
            if (s.pages.isEmpty()) return@update s
            s.copy(index = (s.index - 1 + s.pages.size) % s.pages.size, direction = -1)
        }
    }

    fun reload() {
        val settings = _state.value.settings
        val generation = ++feedGeneration
        feedJob?.cancel()
        feedExhausted = false
        val newSession = feed.session(settings)
        session = newSession
        feedJob = viewModelScope.launch(dispatchers.io) {
            _state.update { st ->
                if (st.assets.isEmpty()) {
                    st.copy(loading = true, error = null, noMedia = false)
                } else {
                    st.copy(error = null)
                }
            }
            newSession.nextPage().fold(
                onSuccess = { page ->
                    if (generation != feedGeneration) return@fold
                    feedExhausted = !page.hasMore
                    _state.update { st ->
                        st.copy(
                            assets = page.assets,
                            pages = PlayerPages.build(page.assets, st.windowLandscape),
                            index = 0,
                            direction = 1,
                            facesById = emptyMap(),
                            loading = false,
                            noMedia = page.assets.isEmpty(),
                        )
                    }
                },
                onFailure = { e ->
                    if (e is CancellationException) return@fold
                    AppLogger.e("Player", "feed load failed", e)
                    _state.update { st ->
                        if (generation != feedGeneration) {
                            st
                        } else {
                            st.copy(loading = false, error = AppError.from(e))
                        }
                    }
                },
            )
        }
    }

    private fun requestNextPage() {
        val currentSession = session ?: return
        if (feedExhausted) return
        if (feedJob?.isActive == true) return
        val generation = feedGeneration
        feedJob = viewModelScope.launch(dispatchers.io) {
            currentSession.nextPage().fold(
                onSuccess = { page -> appendPage(page, generation) },
                onFailure = { e ->
                    if (e !is CancellationException) {
                        AppLogger.e("Player", "page append failed", e)
                        viewModelScope.launch {
                            delay(ERROR_RETRY_MS)
                            if (generation == feedGeneration) requestNextPage()
                        }
                    }
                },
            )
        }
    }

    private fun appendPage(page: FeedPage, generation: Int) {
        if (generation != feedGeneration) return
        feedExhausted = !page.hasMore
        if (page.assets.isEmpty()) return
        _state.update { st ->
            val currentId = st.current?.id
            val combined = st.assets + page.assets
            // Gleitendes Fenster: alte Slides fallen vorn heraus, der Speicher bleibt begrenzt
            // und die Session endet nicht nach MAX_ASSETS.
            val assets = if (combined.size > AssetFeed.MAX_ASSETS) {
                combined.takeLast(AssetFeed.MAX_ASSETS)
            } else {
                combined
            }
            val pages = PlayerPages.build(assets, st.windowLandscape)
            val index = pages.indexOfFirst { it.first.id == currentId }
                .takeIf { it >= 0 }
                ?: st.index.coerceIn(0, pages.lastIndex.coerceAtLeast(0))
            st.copy(assets = assets, pages = pages, index = index)
        }
    }
}
