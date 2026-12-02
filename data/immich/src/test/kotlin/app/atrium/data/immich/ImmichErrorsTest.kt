package app.atrium.data.immich

import app.atrium.core.model.AppError
import app.atrium.data.immich.api.client.SearchClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImmichErrorsTest {

    private fun unknown(status: Int) = SearchClient.SearchAssetsResponseUnknownFailure(status)

    @Test
    fun `401 maps to Unauthorized`() {
        assertEquals(AppError.Unauthorized, unknown(401).toAppError(null))
    }

    @Test
    fun `403 maps to Unauthorized`() {
        assertEquals(AppError.Unauthorized, unknown(403).toAppError(null))
    }

    @Test
    fun `404 maps to Http with status`() {
        assertEquals(AppError.Http(404), unknown(404).toAppError(null))
    }

    @Test
    fun `500 with transport error maps to transport error`() {
        assertEquals(AppError.NoNetwork, unknown(500).toAppError(AppError.NoNetwork))
        assertEquals(AppError.Timeout, unknown(500).toAppError(AppError.Timeout))
    }

    @Test
    fun `500 without transport error maps to Unknown`() {
        assertTrue(unknown(500).toAppError(null) is AppError.Unknown)
    }

    @Test
    fun `status code maps directly`() {
        assertEquals(AppError.Unauthorized, 401.toAppError(null))
        assertEquals(AppError.Http(302), 302.toAppError(null))
        assertTrue(500.toAppError(null) is AppError.Unknown)
    }
}
