package app.atrium.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.Album
import app.atrium.core.model.AppError
import app.atrium.core.model.AppSettings
import app.atrium.core.model.Person
import app.atrium.core.model.ServerConfig
import app.atrium.core.model.Tag
import app.atrium.domain.AppSettingsRepository
import app.atrium.domain.ImmichRepository
import app.atrium.domain.SecureConfigRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CatalogKind {
    ALBUMS,
    PEOPLE,
    TAGS,
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: AppSettingsRepository,
    private val immichRepository: ImmichRepository,
    private val configRepository: SecureConfigRepository,
    private val dispatchers: AppDispatchers,
) : ViewModel() {

    data class CatalogState(
        val loading: Boolean = false,
        val error: AppError? = null,
    )

    data class UiState(
        val settings: AppSettings = AppSettings(),
        val serverUrl: String? = null,
        val config: ServerConfig? = null,
        val albums: List<Album> = emptyList(),
        val people: List<Person> = emptyList(),
        val tags: List<Tag> = emptyList(),
        val catalogs: Map<CatalogKind, CatalogState> = emptyMap(),
    ) {
        fun catalog(kind: CatalogKind): CatalogState = catalogs[kind] ?: CatalogState()
    }

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings -> _state.update { state -> state.copy(settings = settings) } }
        }
        viewModelScope.launch {
            configRepository.serverConfig.collect { config ->
                _state.update { it.copy(serverUrl = config?.baseUrl, config = config) }
            }
        }
        CatalogKind.entries.forEach(::reloadCatalog)
    }

    fun reloadCatalog(kind: CatalogKind) {
        if (_state.value.catalog(kind).loading) return
        _state.update { it.copy(catalogs = it.catalogs + (kind to CatalogState(loading = true))) }
        when (kind) {
            CatalogKind.ALBUMS -> load(kind, immichRepository::albums) { state, value -> state.copy(albums = value) }
            CatalogKind.PEOPLE -> load(kind, immichRepository::people) { state, value -> state.copy(people = value) }
            CatalogKind.TAGS -> load(kind, immichRepository::tags) { state, value -> state.copy(tags = value) }
        }
    }

    private fun <T> load(kind: CatalogKind, fetch: suspend () -> T, apply: (UiState, T) -> UiState) {
        viewModelScope.launch(dispatchers.io) {
            runCatching { fetch() }.fold(
                onSuccess = { value ->
                    _state.update { apply(it, value).copy(catalogs = it.catalogs + (kind to CatalogState())) }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(catalogs = it.catalogs + (kind to CatalogState(error = AppError.from(error))))
                    }
                },
            )
        }
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { settingsRepository.update(transform) }
    }

    fun disconnect() {
        viewModelScope.launch { configRepository.clear() }
    }
}
