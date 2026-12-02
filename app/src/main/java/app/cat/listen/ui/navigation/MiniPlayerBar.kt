package app.cat.listen.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.cat.listen.ui.components.PlaybackToggleButton
import app.cat.listen.ui.home.HomeListenItemUiModel
import app.cat.listen.ui.theme.FeatureShape

@Composable
internal fun ListenBiBottomBar(
    currentRoute: String?,
    activeItem: HomeListenItemUiModel?,
    onNavigate: (ListenBiDestination) -> Unit,
    onOpenPlayer: () -> Unit,
    onTogglePlayback: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        val visibleItem = activeItem.takeUnless { currentRoute == ListenBiDestination.Home.route }
        AnimatedContent(
            targetState = visibleItem,
            contentKey = { it != null },
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter,
            transitionSpec = {
                (fadeIn(tween(170)) togetherWith fadeOut(tween(100))) using
                    SizeTransform { _, _ -> tween(180) }
            },
            label = "迷你播放条显隐"
        ) { item ->
            if (item != null) {
                MiniPlayerBar(
                    item = item,
                    enabled = visibleItem != null,
                    onOpenPlayer = onOpenPlayer,
                    onTogglePlayback = onTogglePlayback,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
            ListenBiDestination.bottomBarDestinations.forEach { destination ->
                NavigationBarItem(
                    selected = currentRoute == destination.route,
                    onClick = { onNavigate(destination) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primary,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    icon = { Icon(destination.navIcon, contentDescription = null) },
                    label = { Text(destination.label) }
                )
            }
        }
    }
}

@Composable
private fun MiniPlayerBar(
    item: HomeListenItemUiModel,
    enabled: Boolean,
    onOpenPlayer: () -> Unit,
    onTogglePlayback: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = FeatureShape
    ) {
        Row(
            modifier = Modifier
                .padding(start = 6.dp, end = 8.dp, top = 3.dp, bottom = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(MaterialTheme.shapes.large)
                    .clickable(enabled = enabled, onClickLabel = "打开播放器", onClick = onOpenPlayer)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.GraphicEq, contentDescription = null)
                Column {
                    Text(
                        text = item.listenItem.title,
                        style = MaterialTheme.typography.titleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text("第 ${item.segmentIndex + 1} 段", style = MaterialTheme.typography.bodySmall)
                }
            }
            PlaybackToggleButton(
                isPlaying = item.isPlaying,
                enabled = enabled,
                onClick = onTogglePlayback,
                playLabel = "继续播放",
                pauseLabel = "暂停播放"
            )
        }
    }
}
