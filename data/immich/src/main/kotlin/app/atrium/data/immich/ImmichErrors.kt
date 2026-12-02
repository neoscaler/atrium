package app.atrium.data.immich

import app.atrium.core.model.AppError
import app.atrium.data.immich.api.client.OperationResponse
import app.atrium.data.immich.api.client.OperationResponseFailure
import app.atrium.data.immich.api.client.OperationResponseSuccess
import app.atrium.data.immich.api.client.OperationResponseUnknownFailure

/**
 * Maps a generated client response to a typed [AppError]. The generated code
 * converts transport failures (no network, timeout) into status 500, so
 * [transportError] disambiguates those.
 */
internal fun OperationResponse<*>.toAppError(transportError: AppError?): AppError = when (this) {
    is OperationResponseSuccess<*> -> AppError.Unknown("toAppError called on success")
    is OperationResponseUnknownFailure -> statusCode.toAppError(transportError)
    is OperationResponseFailure<*> -> AppError.Unknown("Immich error: $body")
}

internal fun Int.toAppError(transportError: AppError?): AppError = when (this) {
    401, 403 -> AppError.Unauthorized
    500 -> transportError ?: AppError.Unknown("HTTP 500")
    else -> AppError.Http(this)
}
