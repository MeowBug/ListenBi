package app.cat.listen.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
internal fun PlaybackToggleButton(
    isPlaying: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    iconSize: Dp = 24.dp,
    playLabel: String = "播放",
    pauseLabel: String = "暂停"
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = tween(if (pressed) 90 else 160),
        label = "播放图标按压"
    )
    val colors = MaterialTheme.colorScheme
    val pressedTint by animateFloatAsState(
        targetValue = if (pressed) 0.12f else 0f,
        animationSpec = tween(120),
        label = "播放按钮按压颜色"
    )
    FilledIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.semantics { contentDescription = if (isPlaying) pauseLabel else playLabel },
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = lerp(colors.primary, colors.onPrimary, pressedTint),
            contentColor = colors.onPrimary
        ),
        interactionSource = interactions,
        shape = shape
    ) {
        AnimatedContent(
            targetState = isPlaying,
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
            transitionSpec = {
                (fadeIn(tween(150)) + scaleIn(tween(180), initialScale = 0.8f)) togetherWith
                    (fadeOut(tween(90)) + scaleOut(tween(120), targetScale = 0.8f))
            },
            label = "播放与暂停图标"
        ) { playing ->
            Icon(
                imageVector = if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}
