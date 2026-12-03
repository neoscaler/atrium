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
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: AppSettingsRepository,
    private val immichRepository: ImmichRepository,
    private val configRepository: SecureConfigRepository,
    private val dispatchers: AppDispatchers,
) : ViewModel() {

    data class UiState(
        val settings: AppSettings = AppSettings(),
        val serverUrl: String? = null,
        val config: ServerConfig? = null,
        val albums: List<Album> = emptyList(),
        val people: List<Person> = emptyList(),
        val tags: List<Tag> = emptyList(),
        val catalogLoading: Boolean = false,
        val catalogError: AppError? = null,
    )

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
        loadCatalog()
    }

    fun loadCatalog() {
        viewModelScope.launch(dispatchers.io) {
            _state.update { it.copy(catalogLoading = true, catalogError = null) }
            val (albums, people, tags) = coroutineScope {
                val albums = async { runCatching { immichRepository.albums() } }
                val people = async { runCatching { immichRepository.people() } }
                val tags = async { runCatching { immichRepository.tags() } }
                Triple(albums.await(), people.await(), tags.await())
            }
            val error = (albums.exceptionOrNull() ?: people.exceptionOrNull() ?: tags.exceptionOrNull())
                ?.let { AppError.from(it) }
            _state.update {
                it.copy(
                    catalogLoading = false,
                    albums = albums.getOrDefault(emptyList()),
                    people = people.getOrDefault(emptyList()),
                    tags = tags.getOrDefault(emptyList()),
                    catalogError = error,
                )
            }
        }
    }

    fun update(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch { settingsRepository.update(transform) }
    }

    fun disconnect() {
        viewModelScope.launch { configRepository.clear() }
    }
}
