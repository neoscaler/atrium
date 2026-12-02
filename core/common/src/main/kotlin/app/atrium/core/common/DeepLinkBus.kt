package app.atrium.core.common

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

data class SetupDeepLink(val serverUrl: String, val apiKey: String)

@Singleton
class DeepLinkBus @Inject constructor() {
    // replay = 1: a deep link arriving before the setup screen subscribes
    // (cold start) is buffered and delivered once, never lost.
    private val _events = MutableSharedFlow<SetupDeepLink>(replay = 1)
    val events = _events.asSharedFlow()

    suspend fun emit(event: SetupDeepLink) {
        _events.emit(event)
    }
}
