package app.atrium.feature.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.atrium.core.common.AppDispatchers
import app.atrium.core.common.DeepLinkBus
import app.atrium.core.designsystem.R as DesignR
import app.atrium.core.model.AppError
import app.atrium.core.model.DiscoveredServer
import app.atrium.core.model.ServerConfig
import app.atrium.core.network.ServerDiscovery
import app.atrium.core.network.ServerProbe
import app.atrium.domain.SecureConfigRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SetupStep(val titleRes: Int) {
    SERVER(R.string.setup_step_server),
    API_KEY(R.string.setup_step_api_key),
    CONNECT(R.string.setup_step_connect),
    SCREENSAVER(R.string.setup_step_screensaver),
}

@HiltViewModel
class SetupViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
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
            _state.update { it.copy(message = context.getString(R.string.vm_qr_not_recognized), isError = true) }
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
                message = context.getString(R.string.vm_qr_applied),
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
                    serverUrlError = context.getString(
                        if (it.serverUrl.isBlank()) R.string.vm_url_required else R.string.vm_url_invalid,
                    ),
                )
            }
            return
        }
        _state.update { it.copy(serverUrl = normalized, serverUrlError = null, step = SetupStep.API_KEY) }
    }

    fun nextFromApiKey() {
        if (_state.value.apiKey.isBlank()) {
            _state.update { it.copy(apiKeyError = context.getString(R.string.vm_key_required)) }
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
                        context.getString(R.string.vm_no_server_found)
                    } else {
                        context.getString(R.string.vm_servers_found, found.size)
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
            _state.update { it.copy(message = context.getString(R.string.vm_url_key_required), isError = true) }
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
                onFailure = { e ->
                    val appError = AppError.from(e)
                    val message = when (appError) {
                        AppError.NoNetwork -> context.getString(DesignR.string.error_no_network)
                        AppError.Timeout -> context.getString(DesignR.string.error_timeout)
                        AppError.Unauthorized -> context.getString(DesignR.string.error_unauthorized)
                        is AppError.Http -> context.getString(DesignR.string.error_http, appError.statusCode)
                        is AppError.UnsupportedServer -> context.getString(DesignR.string.error_server_version, appError.version)
                        AppError.NotConfigured -> context.getString(DesignR.string.error_not_configured)
                        is AppError.Unknown -> context.getString(R.string.vm_connection_failed, appError.message)
                    }
                    _state.update {
                        it.copy(validating = false, message = message, isError = true)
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
