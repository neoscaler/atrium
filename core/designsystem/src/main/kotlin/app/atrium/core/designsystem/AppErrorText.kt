package app.atrium.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import app.atrium.core.model.AppError

/** Localized, user-safe text for an [AppError] — never renders the raw cause. */
@Composable
fun AppError.localizedText(): String = when (this) {
    AppError.NotConfigured -> stringResource(R.string.error_not_configured)
    AppError.NoNetwork -> stringResource(R.string.error_no_network)
    AppError.Timeout -> stringResource(R.string.error_timeout)
    AppError.Unauthorized -> stringResource(R.string.error_unauthorized)
    is AppError.Http -> stringResource(R.string.error_http, statusCode)
    is AppError.UnsupportedServer -> stringResource(R.string.error_server_version, version)
    is AppError.Unknown -> stringResource(R.string.error_unknown, message)
}
