package app.atrium.core.model

data class ServerConfig(
    val serverUrl: String,
    val apiKey: String,
) {
    val baseUrl: String
        get() = serverUrl.trim().trimEnd('/')

    init {
        require(serverUrl.isNotBlank()) { "serverUrl must not be blank" }
        require(apiKey.isNotBlank()) { "apiKey must not be blank" }
    }
}
