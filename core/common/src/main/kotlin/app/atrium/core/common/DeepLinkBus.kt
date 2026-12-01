package app.atrium.core.common

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

data class SetupDeepLink(val serverUrl: String, val apiKey: String)

@Singleton
class DeepLinkBus @Inject constructor() {
    private val _events = MutableSharedFlow<SetupDeepLink>(extraBufferCapacity = 1)
    val events = _events.asSharedFlow()

    suspend fun emit(event: SetupDeepLink) {
        _events.emit(event)
    }
}
