package app.atrium.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.DiscoveredServer
import dagger.hilt.android.qualifiers.ApplicationContext
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.Inet4Address
import java.net.InetAddress
import javax.inject.Inject

private const val IMMICH_PORT = 2283
private const val PROBE_TIMEOUT_MS = 800L

/**
 * Findet Immich-Server im lokalen WLAN. Immich beantwortet
 * GET /api/server/version ohne Authentifizierung (Default-Port 2283).
 */
class ServerDiscovery @Inject constructor(
    @ApplicationContext private val context: Context,
    private val httpClient: HttpClient,
    private val dispatchers: AppDispatchers,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun discover(): List<DiscoveredServer> = withContext(dispatchers.io) {
        val own = ownIpv4() ?: return@withContext emptyList()
        val base = own.hostAddress.substringBeforeLast('.')
        supervisorScope {
            (1..254).map { i ->
                async {
                    val host = "$base.$i"
                    probeHost(host)?.let { (url, version) ->
                        DiscoveredServer(url = url, host = host, version = version)
                    }
                }
            }.awaitAll().filterNotNull()
        }
    }

    private suspend fun probeHost(host: String): Pair<String, String>? {
        for (scheme in listOf("http", "https")) {
            val url = "$scheme://$host:$IMMICH_PORT"
            val response = withTimeoutOrNull(PROBE_TIMEOUT_MS) {
                runCatching { httpClient.get("$url/api/server/version") }.getOrNull()
            } ?: continue
            if (response.status.value == 200) {
                val version = runCatching {
                    json.parseToJsonElement(response.bodyAsText())
                        .jsonObject["version"]?.jsonPrimitive?.content
                }.getOrNull() ?: "unbekannt"
                return url to version
            }
        }
        return null
    }

    private fun ownIpv4(): InetAddress? {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return null
        val network = cm.activeNetwork ?: return null
        val caps = cm.getNetworkCapabilities(network) ?: return null
        val isLocal = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        if (!isLocal) return null
        val link = cm.getLinkProperties(network) ?: return null
        return link.linkAddresses
            .mapNotNull { it.address }
            .filterIsInstance<Inet4Address>()
            .firstOrNull { !it.isLoopbackAddress }
    }
}
