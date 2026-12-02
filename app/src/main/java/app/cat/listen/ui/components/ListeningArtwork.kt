package app.cat.listen.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import app.cat.listen.ui.theme.FeatureShape
import coil.compose.AsyncImage

@Composable
internal fun ListeningArtwork(
    title: String,
    url: String,
    modifier: Modifier = Modifier,
    shape: Shape = FeatureShape
) {
    val colors = MaterialTheme.colorScheme
    val imageUrl = url.trim().let { raw ->
        when {
            raw.startsWith("//") -> "https:$raw"
            raw.startsWith("http://") -> "https://${raw.removePrefix("http://")}"
            else -> raw
        }
    }
    Surface(modifier = modifier, shape = shape, color = colors.primaryContainer) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                rotate(-28f) {
                    drawOval(
                        color = colors.primary.copy(alpha = 0.20f),
                        topLeft = Offset(-size.width * 0.25f, -size.height * 0.2f),
                        size = Size(size.width * 1.25f, size.height * 0.63f)
                    )
                    drawOval(
                        color = colors.primary.copy(alpha = 0.14f),
                        topLeft = Offset(size.width * 0.23f, size.height * 0.66f),
                        size = Size(size.width, size.height * 0.55f)
                    )
                }
            }
            Text(
                text = title.trim().take(1).ifBlank { "听" },
                style = MaterialTheme.typography.headlineSmall
            )
            if (imageUrl.isNotEmpty()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}
