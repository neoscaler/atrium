package app.atrium.core.network

import app.atrium.core.model.AppError
import io.ktor.client.plugins.HttpRequestTimeoutException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkErrorsTest {

    @Test
    fun `unknown host maps to NoNetwork`() {
        assertEquals(AppError.NoNetwork, UnknownHostException("immich.local").toAppError())
    }

    @Test
    fun `connect exception maps to NoNetwork`() {
        assertEquals(AppError.NoNetwork, ConnectException("refused").toAppError())
        assertEquals(AppError.NoNetwork, NoRouteToHostException("no route").toAppError())
    }

    @Test
    fun `socket timeout maps to Timeout`() {
        assertEquals(AppError.Timeout, SocketTimeoutException("read timed out").toAppError())
    }

    @Test
    fun `ktor request timeout maps to Timeout`() {
        assertEquals(AppError.Timeout, HttpRequestTimeoutException("timeout", null, null).toAppError())
    }

    @Test
    fun `app error passes through unchanged`() {
        val error = AppError.Http(404)
        assertSame(error, error.toAppError())
    }

    @Test
    fun `other throwable maps to Unknown keeping cause`() {
        val cause = IllegalStateException("boom")
        val mapped = cause.toAppError()
        assertTrue(mapped is AppError.Unknown)
        assertSame(cause, mapped.cause)
    }

    @Test(expected = CancellationException::class)
    fun `cancellation is rethrown, not wrapped`() {
        CancellationException("cancelled").toAppError()
    }
}
