package app.atrium.feature.settings

import java.net.URI

object ServerUrlValidator {

    /**
     * Normalizes a raw server URL (trimmed, no trailing slash) or returns null
     * when it is not a usable http(s) URL.
     */
    fun normalize(raw: String): String? {
        val trimmed = raw.trim().trimEnd('/')
        if (trimmed.isBlank()) return null
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme != "http" && scheme != "https") return null
        if (uri.host.isNullOrBlank()) return null
        return trimmed
    }
}
