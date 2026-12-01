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
 * Hält die generierten API-Clients. Baut sie bei Config-Änderung neu
 * (Basis-URL + x-api-key sitzen in der ClientConfiguration).
 */
@Singleton
class ImmichClients @Inject constructor(
    secureStore: SecureStore,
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
        CoroutineScope(dispatchers.io + SupervisorJob()).launch {
            secureStore.config.collectLatest { config -> rebuild(config) }
        }
    }

    private suspend fun rebuild(config: ServerConfig?) = mutex.withLock {
        if (config == null) {
            currentConfig = null
            clients = null
            return@withLock
        }
        if (config == currentConfig && clients != null) return@withLock
        val configuration = ClientConfiguration(
            baseUrl = config.baseUrl + "/api/",
            apiKey = config.apiKey,
            logLevel = LogLevel.INFO,
        )
        clients = Clients(
            baseUrl = config.baseUrl,
            search = SearchClient(configuration),
            albums = AlbumsClient(configuration),
            memories = MemoriesClient(configuration),
            faces = FacesClient(configuration),
            people = PeopleClient(configuration),
        )
        currentConfig = config
    }

    suspend fun current(): Clients = mutex.withLock {
        clients ?: error("Immich ist nicht konfiguriert")
    }

    fun baseUrlOrNull(): String? = clients?.baseUrl
}
