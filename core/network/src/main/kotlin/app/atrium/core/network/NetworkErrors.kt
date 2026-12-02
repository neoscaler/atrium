package app.atrium.core.network

import app.atrium.core.model.AppError
import io.ktor.client.plugins.HttpRequestTimeoutException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException

/** Maps a transport exception to a typed [AppError]. */
fun Throwable.toAppError(): AppError = when (this) {
    is AppError -> this
    is CancellationException -> throw this
    is HttpRequestTimeoutException, is SocketTimeoutException -> AppError.Timeout
    is UnknownHostException, is ConnectException, is NoRouteToHostException -> AppError.NoNetwork
    else -> AppError.from(this)
}
