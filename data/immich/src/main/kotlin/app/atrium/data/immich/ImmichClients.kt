package app.atrium.data.immich

import app.atrium.core.common.AppDispatchers
import app.atrium.core.common.AppLogger
import app.atrium.core.datastore.SecureStore
import app.atrium.core.model.AppError
import app.atrium.core.model.ServerConfig
import app.atrium.core.network.NetworkModule
import app.atrium.core.network.toAppError
import app.atrium.data.immich.api.client.AlbumsClient
import app.atrium.data.immich.api.client.AssetsClient
import app.atrium.data.immich.api.client.ClientConfiguration
import app.atrium.data.immich.api.client.FacesClient
import app.atrium.data.immich.api.client.MemoriesClient
import app.atrium.data.immich.api.client.PeopleClient
import app.atrium.data.immich.api.client.SearchClient
import app.atrium.data.immich.api.client.TagsClient
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.logging.LogLevel
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicReference

private const val TRANSPORT_ERROR_TTL_MS = 5_000L

/**
 * Holds the generated API clients. Rebuilds them on config change
 * (base URL + x-api-key live in the ClientConfiguration).
 */
@Singleton
class ImmichClients @Inject constructor(
    private val secureStore: SecureStore,
    dispatchers: AppDispatchers,
) {
    data class Clients(
        val baseUrl: String,
        val search: SearchClient,
        val assets: AssetsClient,
        val albums: AlbumsClient,
        val memories: MemoriesClient,
        val faces: FacesClient,
        val people: PeopleClient,
        val tags: TagsClient,
    )

    private val mutex = Mutex()
    private var currentConfig: ServerConfig? = null

    // Generated clients convert transport failures into status 500 after logging
    // them via exceptionLogger — captured here to recover the real cause.
    private val transportError = AtomicReference<Pair<Long, AppError>?>(null)

    internal fun transportErrorOrNull(): AppError? {
        val (at, error) = transportError.get() ?: return null
        return if (System.currentTimeMillis() - at <= TRANSPORT_ERROR_TTL_MS) error else null
    }

    @Volatile
    private var clients: Clients? = null

    init {
        // Synchron initialisieren, damit Aufrufe direkt nach dem Setup nicht
        // gegen null laufen, bevor der Flow emittiert hat.
        secureStore.read()?.let { config ->
            clients = build(config)
            currentConfig = config
        }
        CoroutineScope(dispatchers.io + SupervisorJob()).launch {
            secureStore.config.collectLatest { config -> rebuild(config) }
        }
    }

    private fun build(config: ServerConfig): Clients {
        val configuration = ClientConfiguration(
            baseUrl = config.baseUrl + "/api/",
            apiKey = config.apiKey,
            logLevel = LogLevel.INFO,
            // Der generierte Client bringt keine Timeouts mit und fällt sonst auf
            // OkHttp-Defaults zurück (connect/read je 10 s).
            httpClientAuthorization = {
                install(HttpTimeout) {
                    connectTimeoutMillis = NetworkModule.CONNECT_TIMEOUT_MS
                    requestTimeoutMillis = NetworkModule.REQUEST_TIMEOUT_MS
                    socketTimeoutMillis = NetworkModule.REQUEST_TIMEOUT_MS
                }
                install(HttpRequestRetry) {
                    maxRetries = 1
                    delayMillis { 500L }
                }
            },
            exceptionLogger = {
                AppLogger.e(
                    "Immich",
                    "request to ${config.baseUrl} failed: ${this::class.java.simpleName}: $message",
                    this,
                )
                transportError.set(System.currentTimeMillis() to toAppError())
            },
        )
        return Clients(
            baseUrl = config.baseUrl,
            search = SearchClient(configuration),
            assets = AssetsClient(configuration),
            albums = AlbumsClient(configuration),
            memories = MemoriesClient(configuration),
            faces = FacesClient(configuration),
            people = PeopleClient(configuration),
            tags = TagsClient(configuration),
        )
    }

    private suspend fun rebuild(config: ServerConfig?) = mutex.withLock {
        if (config == null) {
            currentConfig = null
            clients = null
            return@withLock
        }
        if (config == currentConfig && clients != null) return@withLock
        clients = build(config)
        currentConfig = config
    }

    suspend fun current(): Clients = mutex.withLock {
        clients ?: secureStore.read()?.let { config ->
            build(config).also {
                clients = it
                currentConfig = config
            }
        } ?: throw AppError.NotConfigured
    }

    fun baseUrlOrNull(): String? = clients?.baseUrl
}
