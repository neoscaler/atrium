package app.atrium.feature.settings

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.R as LucideR

/** Atrium-Logo — wird überall als App-Icon genutzt. */
@Composable
fun AtriumLogo(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
) {
    Icon(
        painterResource(LucideR.drawable.lucide_ic_images),
        contentDescription = null,
        modifier = modifier.size(size),
        tint = MaterialTheme.colorScheme.primary,
    )
}
