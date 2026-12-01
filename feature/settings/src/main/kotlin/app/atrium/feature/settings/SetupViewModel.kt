package app.atrium.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atrium.core.common.AppDispatchers
import app.atrium.core.common.DeepLinkBus
import app.atrium.core.model.DiscoveredServer
import app.atrium.core.model.ServerConfig
import app.atrium.core.network.ServerDiscovery
import app.atrium.core.network.ServerProbe
import app.atrium.domain.SecureConfigRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SetupViewModel @Inject constructor(
    private val discovery: ServerDiscovery,
    private val probe: ServerProbe,
    private val configRepository: SecureConfigRepository,
    private val deepLinkBus: DeepLinkBus,
    private val dispatchers: AppDispatchers,
) : ViewModel() {

    data class UiState(
        val serverUrl: String = "",
        val apiKey: String = "",
        val discovered: List<DiscoveredServer> = emptyList(),
        val scanning: Boolean = false,
        val validating: Boolean = false,
        val message: String? = null,
        val isError: Boolean = false,
        val configured: Boolean = false,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            configRepository.serverConfig.collect { config ->
                _state.update {
                    it.copy(
                        configured = config != null,
                        serverUrl = it.serverUrl.ifBlank { config?.serverUrl.orEmpty() },
                        apiKey = it.apiKey.ifBlank { config?.apiKey.orEmpty() },
                    )
                }
            }
        }
        viewModelScope.launch {
            deepLinkBus.events.collect { link ->
                _state.update { it.copy(serverUrl = link.serverUrl, apiKey = link.apiKey) }
            }
        }
    }

    fun onServerUrlChange(value: String) = _state.update { it.copy(serverUrl = value) }

    fun onApiKeyChange(value: String) = _state.update { it.copy(apiKey = value) }

    fun onQrScanned(text: String) {
        val parsed = QrPayloadParser.parse(text)
        if (parsed != null) {
            _state.update {
                it.copy(
                    serverUrl = parsed.serverUrl,
                    apiKey = parsed.apiKey,
                    message = "QR-Code übernommen. Bitte prüfen und verbinden.",
                    isError = false,
                )
            }
        } else {
            _state.update { it.copy(message = "QR-Code nicht erkannt.", isError = true) }
        }
    }

    fun selectDiscovered(server: DiscoveredServer) {
        _state.update { it.copy(serverUrl = server.url, message = null) }
    }

    fun scanNetwork() {
        viewModelScope.launch(dispatchers.io) {
            _state.update { it.copy(scanning = true, message = null) }
            val found = discovery.discover()
            _state.update {
                it.copy(
                    scanning = false,
                    discovered = found,
                    message = if (found.isEmpty()) {
                        "Kein Immich-Server im lokalen Netzwerk gefunden (Port 2283)."
                    } else {
                        "${found.size} Immich-Server gefunden."
                    },
                    isError = found.isEmpty(),
                )
            }
        }
    }

    fun validateAndSave() {
        val url = _state.value.serverUrl.trim().trimEnd('/')
        val key = _state.value.apiKey.trim()
        if (url.isBlank() || key.isBlank()) {
            _state.update { it.copy(message = "Server-URL und API-Key eingeben.", isError = true) }
            return
        }
        viewModelScope.launch(dispatchers.io) {
            _state.update { it.copy(validating = true, message = null) }
            probe.probe(url, key).fold(
                onSuccess = { info ->
                    configRepository.save(ServerConfig(url, key))
                    _state.update {
                        it.copy(
                            validating = false,
                            configured = true,
                            message = "Verbunden: Immich ${info.version} (${info.user ?: "unbekannter Nutzer"})",
                            isError = false,
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            validating = false,
                            message = "Verbindung fehlgeschlagen: ${error.message}",
                            isError = true,
                        )
                    }
                },
            )
        }
    }
}
