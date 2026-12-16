package app.atrium.core.model

/**
 * Typed app error. UI renders only the localized text of the subtype —
 * the raw cause (URLs, API key) stays in the log, never on screen.
 */
sealed class AppError(
    override val message: String,
    override val cause: Throwable? = null,
) : Exception(message, cause) {
    data object NotConfigured : AppError("Server is not configured")
    data object NoNetwork : AppError("No network connection")
    data object Timeout : AppError("Request timed out")
    data object Unauthorized : AppError("API key invalid, expired or missing scopes")
    data class Http(val statusCode: Int) : AppError("HTTP $statusCode")
    data class UnsupportedServer(val version: String) : AppError("Immich v3+ required, server reports $version")
    data class Unknown(
        override val message: String,
        override val cause: Throwable? = null,
    ) : AppError(message, cause)

    companion object {
        fun from(throwable: Throwable): AppError = throwable as? AppError
            ?: Unknown(throwable.message ?: throwable::class.simpleName ?: "unknown", throwable)
    }
}
