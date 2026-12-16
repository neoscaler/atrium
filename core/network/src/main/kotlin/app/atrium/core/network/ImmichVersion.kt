package app.atrium.core.network

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal object ImmichVersion {
    private val json = Json { ignoreUnknownKeys = true }
    private val majorPattern = Regex("^v?(\\d+)")

    fun parse(body: String): String = runCatching {
        val obj = json.parseToJsonElement(body).jsonObject
        // v2 returns a "version" string, v3 returns major/minor/patch (+ prerelease).
        obj["version"]?.takeIf { it != JsonNull }?.jsonPrimitive?.contentOrNull ?: run {
            val major = obj["major"]?.jsonPrimitive?.contentOrNull ?: return@run null
            val minor = obj["minor"]?.jsonPrimitive?.contentOrNull ?: "0"
            val patch = obj["patch"]?.jsonPrimitive?.contentOrNull ?: "0"
            val prerelease = obj["prerelease"]?.takeIf { it != JsonNull }?.jsonPrimitive?.contentOrNull
            "v$major.$minor.$patch" + (prerelease?.let { "-rc.$it" } ?: "")
        }
    }.getOrNull() ?: "unknown"

    fun major(version: String): Int? =
        majorPattern.find(version.trim())?.groupValues?.get(1)?.toIntOrNull()

    fun isSupported(version: String): Boolean = (major(version) ?: 0) >= 3
}
