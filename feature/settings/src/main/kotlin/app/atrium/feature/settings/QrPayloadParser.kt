package app.atrium.feature.settings

import app.atrium.core.common.SetupDeepLink
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URLDecoder
import java.net.URLEncoder

/**
 * Parst QR-/Deep-Link-Payloads in Setup-Daten.
 * Formate: atrium://setup?server=<url>&key=<key> oder JSON {"server": ..., "key": ...}
 */
object QrPayloadParser {

    /** Baut den QR-/Deep-Link-Text, den SettingsScreen anzeigt. */
    fun buildLink(serverUrl: String, apiKey: String): String =
        "atrium://setup?server=${URLEncoder.encode(serverUrl, "UTF-8")}" +
            "&key=${URLEncoder.encode(apiKey, "UTF-8")}"

    fun parse(text: String): SetupDeepLink? {
        val trimmed = text.trim()
        if (trimmed.startsWith("atrium://setup")) {
            val query = trimmed.substringAfter('?', "")
            val params = query.split('&')
                .mapNotNull { pair ->
                    val idx = pair.indexOf('=')
                    if (idx <= 0) null else pair.substring(0, idx) to pair.substring(idx + 1)
                }
                .associate { (k, v) -> k to URLDecoder.decode(v, Charsets.UTF_8.name()) }
            val server = params["server"]?.takeIf { it.isNotBlank() } ?: return null
            val key = params["key"]?.takeIf { it.isNotBlank() } ?: return null
            return SetupDeepLink(server, key)
        }
        if (trimmed.startsWith("{")) {
            return runCatching {
                val obj = Json.parseToJsonElement(trimmed).jsonObject
                val server = obj["server"]?.jsonPrimitive?.content
                val key = obj["key"]?.jsonPrimitive?.content
                if (server.isNullOrBlank() || key.isNullOrBlank()) null
                else SetupDeepLink(server, key)
            }.getOrNull()
        }
        return null
    }
}
