package app.cat.listen.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Forward30
import androidx.compose.material.icons.filled.Replay30
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.cat.listen.data.model.NowPlayingItem
import app.cat.listen.player.PlayerUiState
import app.cat.listen.ui.components.PlaybackToggleButton
import app.cat.listen.ui.theme.FeatureShape
import app.cat.listen.ui.theme.PlaybackButtonShape

@Composable
internal fun PlayerControls(
    nowPlaying: NowPlayingItem,
    playerState: PlayerUiState,
    segmentCount: Int,
    onSeek: (Float) -> Unit,
    onSkipBackward: () -> Unit,
    onTogglePlayback: () -> Unit,
    onSkipForward: () -> Unit,
    onSelectSegment: (Int) -> Unit,
    onOpenSegments: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenBookmarks: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canSeek = playerState.canSeek && nowPlaying.durationMs > 0L
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = FeatureShape,
        color = MaterialTheme.colorScheme.surfaceContainer
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            key(nowPlaying.listenItemId, nowPlaying.segmentIndex, nowPlaying.durationMs, canSeek) {
                PlaybackProgress(
                    positionMs = playerState.positionMs,
                    durationMs = nowPlaying.durationMs,
                    canSeek = canSeek,
                    onSeek = onSeek
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilledTonalIconButton(
                    onClick = onSkipBackward,
                    enabled = canSeek,
                    modifier = Modifier.size(52.dp),
                    shape = RoundedCornerShape(
                        topStart = 26.dp,
                        topEnd = 16.dp,
                        bottomEnd = 16.dp,
                        bottomStart = 26.dp
                    )
                ) {
                    Icon(Icons.Filled.Replay30, contentDescription = "回退 30 秒")
                }
                PlaybackToggleButton(
                    isPlaying = playerState.isPlaying,
                    onClick = onTogglePlayback,
                    modifier = Modifier.size(72.dp),
                    shape = PlaybackButtonShape,
                    iconSize = 36.dp
                )
                FilledTonalIconButton(
                    onClick = onSkipForward,
                    enabled = canSeek,
                    modifier = Modifier.size(52.dp),
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 26.dp,
                        bottomEnd = 26.dp,
                        bottomStart = 16.dp
                    )
                ) {
                    Icon(Icons.Filled.Forward30, contentDescription = "快进 30 秒")
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onSelectSegment(nowPlaying.segmentIndex - 1) },
                    enabled = nowPlaying.segmentIndex > 0
                ) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = "上一分 P")
                }
                TextButton(onClick = onOpenSegments, modifier = Modifier.weight(1f)) {
                    Icon(Icons.AutoMirrored.Filled.PlaylistPlay, contentDescription = null)
                    Text("目录", modifier = Modifier.padding(start = 6.dp))
                }
                IconButton(
                    onClick = { onSelectSegment(nowPlaying.segmentIndex + 1) },
                    enabled = nowPlaying.segmentIndex < segmentCount - 1
                ) {
                    Icon(Icons.Filled.SkipNext, contentDescription = "下一分 P")
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(onClick = onOpenSpeed, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${formatSpeed(playerState.playbackSpeed)} 倍速",
                        textAlign = TextAlign.Center
                    )
                }
                FilledTonalButton(onClick = onOpenBookmarks, modifier = Modifier.weight(1f)) {
                    Text("书签", textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaybackProgress(
    positionMs: Long,
    durationMs: Long,
    canSeek: Boolean,
    onSeek: (Float) -> Unit
) {
    var pendingFraction by remember { mutableStateOf<Float?>(null) }
    val currentFraction = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs).coerceIn(0f, 1f)
    } else {
        0f
    }
    val displayPosition = pendingFraction?.let { (durationMs * it).toLong() } ?: positionMs
    val time = formatDuration(displayPosition)
    val duration = if (durationMs > 0L) formatDuration(durationMs) else "—"
    Text(
        text = "$time / $duration",
        style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
        color = MaterialTheme.colorScheme.onSurface
    )
    Slider(
        value = pendingFraction ?: currentFraction,
        onValueChange = { pendingFraction = it },
        onValueChangeFinished = {
            pendingFraction?.let(onSeek)
            pendingFraction = null
        },
        enabled = canSeek,
        track = { state -> PlaybackWaveTrack(progress = { state.value }, enabled = canSeek) },
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "播放进度"
                stateDescription = "$time / $duration"
            }
    )
}
