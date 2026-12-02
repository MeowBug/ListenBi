package app.cat.listen.ui.player

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.sin

@Composable
internal fun PlaybackWaveTrack(progress: () -> Float, enabled: Boolean) {
    val colors = MaterialTheme.colorScheme
    val played = if (enabled) colors.primary else colors.onSurface.copy(alpha = 0.38f)
    Spacer(
        Modifier
            .fillMaxWidth()
            .height(18.dp)
            .drawWithCache {
                val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                val inset = stroke.width / 2f
                val waveWidth = (size.width - stroke.width).coerceAtLeast(0f)
                val centerY = size.height / 2f
                val amplitude = 3.5.dp.toPx()
                val wavelength = 24.dp.toPx()
                val steps = ceil(waveWidth / 1.5.dp.toPx()).toInt().coerceAtLeast(1)
                val rtl = layoutDirection == LayoutDirection.Rtl
                val wave = Path().apply {
                    moveTo(if (rtl) size.width - inset else inset, centerY)
                    for (step in 1..steps) {
                        val distance = waveWidth * step / steps
                        val x = inset + distance
                        val y = centerY + (amplitude * sin(2 * PI * distance / wavelength)).toFloat()
                        lineTo(if (rtl) size.width - x else x, y)
                    }
                }
                onDrawBehind {
                    drawPath(wave, colors.outlineVariant, style = stroke)
                    val playedWidth = size.width * progress().coerceIn(0f, 1f)
                    if (playedWidth > 0f) {
                        clipRect(
                            left = if (rtl) size.width - playedWidth else 0f,
                            right = if (rtl) size.width else playedWidth
                        ) {
                            drawPath(wave, played, style = stroke)
                        }
                    }
                }
            }
    )
}
