package app.atrium.feature.player

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.atrium.core.designsystem.localizedText
import app.atrium.core.model.AppError
import com.composables.icons.lucide.R as LucideR

private val PanelMaxWidth = 440.dp

/** Full-screen error: icon stage, short title, safe detail, actions and the auto-retry hint. */
@Composable
internal fun AppErrorPanel(
    error: AppError,
    onRetry: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visual = error.visual()
    StatusPanel(
        icon = visual.icon,
        title = stringResource(visual.title),
        detail = error.localizedText(),
        iconContainer = MaterialTheme.colorScheme.errorContainer,
        iconTint = MaterialTheme.colorScheme.onErrorContainer,
        modifier = modifier,
        actions = {
            PrimaryAction(
                text = stringResource(R.string.player_retry),
                icon = LucideR.drawable.lucide_ic_refresh_cw,
                onClick = onRetry,
            )
            if (error is AppError.Unauthorized || error is AppError.NotConfigured ||
                error is AppError.UnsupportedServer
            ) {
                SecondaryAction(
                    text = stringResource(R.string.player_open_settings),
                    icon = LucideR.drawable.lucide_ic_settings,
                    onClick = onOpenSettings,
                )
            }
        },
        footer = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = stringResource(R.string.player_retrying),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LinearWavyProgressIndicator(
                    modifier = Modifier.width(160.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
                )
            }
        },
    )
}

/** Empty feed: same panel, neutral tone, the only action is Settings. */
@Composable
internal fun NoMediaPanel(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StatusPanel(
        icon = LucideR.drawable.lucide_ic_images,
        title = stringResource(R.string.player_no_media_title),
        detail = stringResource(R.string.player_no_media),
        modifier = modifier,
        actions = {
            PrimaryAction(
                text = stringResource(R.string.player_open_settings),
                icon = LucideR.drawable.lucide_ic_settings,
                onClick = onOpenSettings,
            )
        },
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PlayerLoadingIndicator(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        LoadingIndicator(
            modifier = Modifier.size(48.dp),
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.player_loading),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
        )
    }
}

/** Single failed asset: a quiet pill. The feed moves on by itself, so this is a note, not a screen. */
@Composable
internal fun AssetSkipChip(
    @DrawableRes icon: Int,
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = Color.Black.copy(alpha = 0.45f),
        contentColor = Color.White,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.65f),
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f),
            )
        }
    }
}

@Composable
private fun PrimaryAction(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
) {
    Button(onClick = onClick) {
        Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text)
    }
}

@Composable
private fun SecondaryAction(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
) {
    OutlinedButton(onClick = onClick) {
        Icon(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(text)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StatusPanel(
    @DrawableRes icon: Int,
    title: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
    iconContainer: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    actions: @Composable RowScope.() -> Unit = {},
    footer: (@Composable () -> Unit)? = null,
) {
    Surface(
        modifier = modifier.widthIn(max = PanelMaxWidth),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(iconContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(icon),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(32.dp),
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.semantics(mergeDescendants = true) {},
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                if (detail != null) {
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
            footer?.invoke()
        }
    }
}

private data class ErrorVisual(@StringRes val title: Int, @DrawableRes val icon: Int)

private fun AppError.visual(): ErrorVisual = when (this) {
    AppError.NoNetwork -> ErrorVisual(R.string.player_error_no_network_title, LucideR.drawable.lucide_ic_wifi_off)
    AppError.Timeout -> ErrorVisual(R.string.player_error_timeout_title, LucideR.drawable.lucide_ic_timer)
    AppError.Unauthorized -> ErrorVisual(R.string.player_error_unauthorized_title, LucideR.drawable.lucide_ic_key_round)
    AppError.NotConfigured -> ErrorVisual(R.string.player_error_not_configured_title, LucideR.drawable.lucide_ic_server_off)
    is AppError.Http -> ErrorVisual(R.string.player_error_http_title, LucideR.drawable.lucide_ic_server_crash)
    is AppError.UnsupportedServer -> ErrorVisual(
        R.string.player_error_unsupported_server_title,
        LucideR.drawable.lucide_ic_server_off,
    )
    is AppError.Unknown -> ErrorVisual(R.string.player_error_unknown_title, LucideR.drawable.lucide_ic_triangle_alert)
}
