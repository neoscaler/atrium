package app.atrium.core.network

import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.ServerInfo
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

/**
 * Prüft Server-URL + API-Key gegen einen Immich-Server:
 * GET /api/server/version (unauthenticated) und POST /api/auth/validateToken.
 */
class ServerProbe @Inject constructor(
    private val httpClient: HttpClient,
    private val dispatchers: AppDispatchers,
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun probe(baseUrl: String, apiKey: String): Result<ServerInfo> =
        withContext(dispatchers.io) {
            runCatching {
                val root = baseUrl.trim().trimEnd('/')
                val versionResponse = httpClient.get("$root/api/server/version")
                if (!versionResponse.status.isSuccess()) {
                    error("Server nicht erreichbar (HTTP ${versionResponse.status.value})")
                }
                val version = runCatching {
                    json.parseToJsonElement(versionResponse.bodyAsText())
                        .jsonObject["version"]?.jsonPrimitive?.content
                }.getOrNull() ?: "unbekannt"

                val authResponse = httpClient.post("$root/api/auth/validateToken") {
                    header("x-api-key", apiKey)
                }
                if (!authResponse.status.isSuccess()) {
                    error("API-Key abgelehnt (HTTP ${authResponse.status.value})")
                }
                val user = runCatching {
                    json.parseToJsonElement(authResponse.bodyAsText())
                        .jsonObject["email"]?.jsonPrimitive?.content
                }.getOrNull()
                ServerInfo(version = version, user = user)
            }
        }
}
