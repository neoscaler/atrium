package app.atrium.core.network

import app.atrium.core.common.AppDispatchers
import app.atrium.core.model.AppError
import app.atrium.core.model.ServerInfo
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

/**
 * Validates server URL + API key against an Immich server:
 * GET /api/server/version (unauthenticated) and POST /api/auth/validateToken.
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
                    throw AppError.Http(versionResponse.status.value)
                }
                val version = runCatching {
                    val obj = json.parseToJsonElement(versionResponse.bodyAsText()).jsonObject
                    // v2 liefert "version" als String, v3 major/minor/patch (+ prerelease)
                    obj["version"]?.jsonPrimitive?.content ?: run {
                        val major = obj["major"]?.jsonPrimitive?.content ?: return@run null
                        val minor = obj["minor"]?.jsonPrimitive?.content ?: "0"
                        val patch = obj["patch"]?.jsonPrimitive?.content ?: "0"
                        val prerelease = obj["prerelease"]?.takeIf { it != JsonNull }?.jsonPrimitive?.content
                        "v$major.$minor.$patch" + (prerelease?.let { "-rc.$it" } ?: "")
                    }
                }.getOrNull() ?: "unknown"

                val authResponse = httpClient.post("$root/api/auth/validateToken") {
                    header("x-api-key", apiKey)
                }
                if (!authResponse.status.isSuccess()) {
                    throw when (authResponse.status.value) {
                        401, 403 -> AppError.Unauthorized
                        else -> AppError.Http(authResponse.status.value)
                    }
                }
                val user = runCatching {
                    json.parseToJsonElement(authResponse.bodyAsText())
                        .jsonObject["email"]?.jsonPrimitive?.content
                }.getOrNull()
                ServerInfo(version = version, user = user)
            }.fold(
                onSuccess = { Result.success(it) },
                onFailure = { Result.failure(it.toAppError()) },
            )
        }
}
