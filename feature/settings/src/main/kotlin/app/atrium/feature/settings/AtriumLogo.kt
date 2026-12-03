package app.atrium.feature.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Atrium-Logo — Lichtschacht aus dem Launcher-Icon: Rahmen plus leuchtender Kern. */
@Composable
fun AtriumLogo(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
) {
    val frame = MaterialTheme.colorScheme.onSurface
    val core = MaterialTheme.colorScheme.primary
    Canvas(modifier.size(size)) {
        val unit = this.size.minDimension / 52f
        drawRoundRect(
            color = frame,
            topLeft = Offset(2 * unit, 2 * unit),
            size = Size(48 * unit, 48 * unit),
            cornerRadius = CornerRadius(8 * unit),
            style = Stroke(width = 4 * unit),
        )
        drawRoundRect(
            color = core,
            topLeft = Offset(16 * unit, 16 * unit),
            size = Size(20 * unit, 20 * unit),
            cornerRadius = CornerRadius(4 * unit),
        )
    }
}
