package app.atrium.data.immich

import app.atrium.core.common.AppDispatchers
import app.atrium.core.datastore.SecureStore
import app.atrium.core.model.ServerConfig
import app.atrium.data.immich.api.client.AlbumsClient
import app.atrium.data.immich.api.client.ClientConfiguration
import app.atrium.data.immich.api.client.FacesClient
import app.atrium.data.immich.api.client.MemoriesClient
import app.atrium.data.immich.api.client.PeopleClient
import app.atrium.data.immich.api.client.SearchClient
import io.ktor.client.plugins.logging.LogLevel
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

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
        val albums: AlbumsClient,
        val memories: MemoriesClient,
        val faces: FacesClient,
        val people: PeopleClient,
    )

    private val mutex = Mutex()
    private var currentConfig: ServerConfig? = null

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
        )
        return Clients(
            baseUrl = config.baseUrl,
            search = SearchClient(configuration),
            albums = AlbumsClient(configuration),
            memories = MemoriesClient(configuration),
            faces = FacesClient(configuration),
            people = PeopleClient(configuration),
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
        } ?: error("Immich is not configured")
    }

    fun baseUrlOrNull(): String? = clients?.baseUrl
}
