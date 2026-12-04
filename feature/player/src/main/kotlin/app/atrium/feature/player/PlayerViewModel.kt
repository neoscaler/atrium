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
import app.atrium.domain.WeatherRepository
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.ImmichRepository
import app.atrium.domain.LocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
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
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var feedKey: String = ""
    private var reloadJob: Job? = null
    private var lastWeatherLoad = 0L

    companion object {
        const val WEATHER_REFRESH_MS = 10 * 60 * 1000L
        const val ERROR_RETRY_MS = 30_000L
        const val FEED_REFRESH_MS = 30 * 60 * 1000L
    }

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                val key = "${settings.filter}|${settings.memoryTypes}|${settings.memorySharePercent}|${settings.videoSharePercent}|${settings.shuffle}|${settings.showVideos}|${settings.poolMix}"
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
                    s.isPlaying && current != null && current.kind == MediaKind.IMAGE -> {
                        delay(s.settings.displayIntervalSeconds * 1000L)
                        if (_state.value.isPlaying && _state.value.current?.id == current.id) {
                            advance()
                        }
                    }
                    else -> delay(500)
                }
            }
        }
        viewModelScope.launch {
            // Neue Favoriten/Memories auch im 24/7-Betrieb aufnehmen, ohne auf das Listenende zu warten
            while (true) {
                delay(FEED_REFRESH_MS)
                val s = _state.value
                if (s.isPlaying && !s.loading) reload()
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
                    )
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

    fun hideControls() = _state.update { it.copy(showControls = false) }

    fun onVideoEnded() = advance()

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

    fun advance() {
        _state.update { s ->
            if (s.pages.isEmpty()) return@update s
            s.copy(index = (s.index + 1) % s.pages.size, direction = 1, showControls = false)
        }
        if (_state.value.index == 0 && _state.value.assets.isNotEmpty() && _state.value.isPlaying) {
            // Liste durchlaufen -> neu laden (reshuffle)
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
        reloadJob?.cancel()
        val settings = _state.value.settings
        val key = feedKey
        reloadJob = viewModelScope.launch(dispatchers.io) {
            ensureActive()
            _state.update { it.copy(loading = true, error = null, noMedia = false) }
            feed.load(settings).fold(
                onSuccess = { assets ->
                    _state.update { state ->
                        if (feedKey != key) return@update state
                        state.copy(
                            assets = assets,
                            pages = PlayerPages.build(assets, state.windowLandscape),
                            index = 0,
                            direction = 1,
                            facesById = emptyMap(),
                            loading = false,
                            noMedia = assets.isEmpty(),
                        )
                    }
                },
                onFailure = { e ->
                    if (e is CancellationException) return@fold
                    AppLogger.e("Player", "feed load failed", e)
                    _state.update { state ->
                        if (feedKey != key) return@update state
                        state.copy(loading = false, error = AppError.from(e))
                    }
                },
            )
        }
    }
}
