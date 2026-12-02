package app.cat.listen.ui.theme

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val ListenBiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

internal val FeatureShape = RoundedCornerShape(
    topStart = 36.dp,
    topEnd = 16.dp,
    bottomEnd = 40.dp,
    bottomStart = 20.dp
)

internal val PlaybackButtonShape = GenericShape { size, _ ->
    val unit = size.minDimension
    val petals = 7
    val samples = petals * 16
    repeat(samples) { index ->
        val phase = 2 * PI * index / samples
        val angle = phase - PI / 2
        val radius = unit * (0.455 + 0.045 * cos(petals * phase))
        val x = (size.width / 2f + radius * cos(angle)).toFloat()
        val y = (size.height / 2f + radius * sin(angle)).toFloat()
        if (index == 0) moveTo(x, y) else lineTo(x, y)
    }
}
