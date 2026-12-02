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
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SetupStep(val title: String) {
    SERVER("Server"),
    API_KEY("API key"),
    CONNECT("Connect"),
    SCREENSAVER("Screensaver"),
}

@HiltViewModel
class SetupViewModel @Inject constructor(
    private val discovery: ServerDiscovery,
    private val probe: ServerProbe,
    private val configRepository: SecureConfigRepository,
    private val deepLinkBus: DeepLinkBus,
    private val dispatchers: AppDispatchers,
) : ViewModel() {

    data class UiState(
        val step: SetupStep = SetupStep.SERVER,
        val serverUrl: String = "",
        val apiKey: String = "",
        val discovered: List<DiscoveredServer> = emptyList(),
        val scanning: Boolean = false,
        val validating: Boolean = false,
        val serverUrlError: String? = null,
        val apiKeyError: String? = null,
        val message: String? = null,
        val isError: Boolean = false,
        val connectedInfo: String? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            configRepository.serverConfig.collect { config ->
                _state.update {
                    it.copy(
                        serverUrl = it.serverUrl.ifBlank { config?.serverUrl.orEmpty() },
                        apiKey = it.apiKey.ifBlank { config?.apiKey.orEmpty() },
                    )
                }
            }
        }
        viewModelScope.launch {
            deepLinkBus.events.collect { link -> applyDeepLink(link.serverUrl, link.apiKey) }
        }
    }

    fun onServerUrlChange(value: String) =
        _state.update { it.copy(serverUrl = value, serverUrlError = null) }

    fun onApiKeyChange(value: String) =
        _state.update { it.copy(apiKey = value, apiKeyError = null) }

    fun onQrScanned(text: String) {
        val parsed = QrPayloadParser.parse(text)
        if (parsed != null) {
            applyDeepLink(parsed.serverUrl, parsed.apiKey)
        } else {
            _state.update { it.copy(message = "QR code not recognized.", isError = true) }
        }
    }

    private fun applyDeepLink(serverUrl: String, apiKey: String) {
        _state.update {
            it.copy(
                serverUrl = serverUrl,
                apiKey = apiKey,
                step = SetupStep.CONNECT,
                serverUrlError = null,
                apiKeyError = null,
                message = "QR code applied. Review and connect.",
                isError = false,
            )
        }
    }

    fun selectDiscovered(server: DiscoveredServer) {
        _state.update { it.copy(serverUrl = server.url, serverUrlError = null, message = null) }
    }

    fun nextFromServer() {
        val normalized = ServerUrlValidator.normalize(_state.value.serverUrl)
        if (normalized == null) {
            _state.update {
                it.copy(
                    serverUrlError = if (it.serverUrl.isBlank()) {
                        "Enter the server URL."
                    } else {
                        "Needs http:// or https:// and a host, e.g. http://192.168.1.20:2283."
                    },
                )
            }
            return
        }
        _state.update { it.copy(serverUrl = normalized, serverUrlError = null, step = SetupStep.API_KEY) }
    }

    fun nextFromApiKey() {
        if (_state.value.apiKey.isBlank()) {
            _state.update { it.copy(apiKeyError = "Enter the API key.") }
            return
        }
        _state.update { it.copy(apiKeyError = null, step = SetupStep.CONNECT) }
    }

    fun back() {
        _state.update { s ->
            when (s.step) {
                SetupStep.SERVER -> s
                SetupStep.API_KEY -> s.copy(step = SetupStep.SERVER, apiKeyError = null)
                SetupStep.CONNECT -> s.copy(step = SetupStep.API_KEY, message = null, isError = false)
                SetupStep.SCREENSAVER -> s.copy(step = SetupStep.CONNECT)
            }
        }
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
                        "No Immich server found on the local network (port 2283)."
                    } else {
                        "${found.size} Immich server(s) found."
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
            _state.update { it.copy(message = "Enter server URL and API key.", isError = true) }
            return
        }
        viewModelScope.launch(dispatchers.io) {
            _state.update { it.copy(validating = true, message = null, isError = false) }
            probe.probe(url, key).fold(
                onSuccess = { info ->
                    configRepository.save(ServerConfig(url, key))
                    _state.update {
                        it.copy(
                            validating = false,
                            step = SetupStep.SCREENSAVER,
                            message = null,
                            isError = false,
                            connectedInfo = buildString {
                                append("Immich ${info.version}")
                                info.user?.let { append(" · $it") }
                            },
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            validating = false,
                            message = "Connection failed: ${error.message}",
                            isError = true,
                        )
                    }
                },
            )
        }
    }

    /** Masked key for the review summary — the full key is never rendered or logged. */
    fun maskedApiKey(): String {
        val key = _state.value.apiKey
        return if (key.length <= 4) "••••" else "••••" + key.takeLast(4)
    }
}
