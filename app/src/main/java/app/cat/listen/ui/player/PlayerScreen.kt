package app.cat.listen.ui.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.PlaylistPlay
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forward30
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay30
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.cat.listen.player.PlayerUiState
import coil.compose.AsyncImage

@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel,
    innerPadding: PaddingValues,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        viewModel.refresh()
    }
    BackHandler(onBack = onBack)
    val state by viewModel.state.collectAsState()
    var showMoreSettings by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(innerPadding)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(22.dp),
            contentPadding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 28.dp)
        ) {
            item {
                ImmersiveTopBar(
                    title = if (state.playerState.nowPlaying == null) "ListenBi" else "正在听",
                    onBack = onBack,
                    onMore = { showMoreSettings = true }
                )
            }
            item {
                state.playerState.nowPlaying?.let { _ ->
                    PlayerPanel(
                        playerState = state.playerState,
                        onSeek = viewModel::seekTo,
                        onSkipBackward = viewModel::skipBackward,
                        onTogglePlayback = viewModel::togglePlayback,
                        onSkipForward = viewModel::skipForward,
                        onSelectPlaybackSpeed = viewModel::setPlaybackSpeed,
                        speedAppliesOnlyToCurrentBook = state.speedAppliesOnlyToCurrentBook,
                        onSpeedAppliesOnlyToCurrentBookChanged = viewModel::setSpeedAppliesOnlyToCurrentBook,
                        onAddBookmark = viewModel::addBookmark,
                        segmentCount = state.segmentCount,
                        onPlaySegment = viewModel::playSegment,
                        onOpenMore = { showMoreSettings = true }
                    )
                } ?: EmptyPlayerCard()
            }
            if (state.bookmarks.isNotEmpty()) {
                item {
                    Text(
                        text = "书签",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(state.bookmarks, key = { it.id }) { bookmark ->
                    BookmarkCard(
                        bookmark = bookmark,
                        editing = state.editingBookmarkId == bookmark.id,
                        editingNote = state.editingBookmarkNote,
                        onClick = { viewModel.jumpToBookmark(bookmark) },
                        onStartRename = { viewModel.startRenameBookmark(bookmark) },
                        onEditingNoteChanged = viewModel::updateEditingBookmarkNote,
                        onConfirmRename = viewModel::confirmRenameBookmark,
                        onCancelRename = viewModel::cancelRenameBookmark,
                        onDelete = { viewModel.deleteBookmark(bookmark.id) }
                    )
                }
            }
        }
    }

    if (showMoreSettings) {
        PlaybackMoreDialog(onDismiss = { showMoreSettings = false })
    }
}

@Composable
private fun ImmersiveTopBar(
    title: String,
    onBack: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "返回",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        IconButton(onClick = onMore) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = "更多",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun PlayerPanel(
    playerState: PlayerUiState,
    onSeek: (Float) -> Unit,
    onSkipBackward: () -> Unit,
    onTogglePlayback: () -> Unit,
    onSkipForward: () -> Unit,
    onSelectPlaybackSpeed: (Float) -> Unit,
    speedAppliesOnlyToCurrentBook: Boolean,
    onSpeedAppliesOnlyToCurrentBookChanged: (Boolean) -> Unit,
    onAddBookmark: () -> Unit,
    segmentCount: Int,
    onPlaySegment: (Int) -> Unit,
    onOpenMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nowPlaying = playerState.nowPlaying ?: return
    var showSegmentPicker by remember { mutableStateOf(false) }
    var showSpeedPicker by remember { mutableStateOf(false) }
    val progress = if (nowPlaying.durationMs > 0L) {
        (playerState.positionMs.toFloat() / nowPlaying.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val canPlayPreviousSegment = segmentCount > 1 && nowPlaying.segmentIndex > 0
    val canPlayNextSegment = segmentCount > 1 && nowPlaying.segmentIndex < segmentCount - 1

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        NowPlayingHeader(
            coverUrl = nowPlaying.coverUrl,
            title = nowPlaying.title,
            subtitle = nowPlaying.subtitle,
            segmentText = "P${nowPlaying.segmentIndex + 1}/$segmentCount"
        )
        ListeningFocusPanel(
            title = nowPlaying.title,
            subtitle = nowPlaying.subtitle,
            segmentText = "P${nowPlaying.segmentIndex + 1}/$segmentCount",
            progressText = "${formatDuration(playerState.positionMs)} / ${formatDuration(nowPlaying.durationMs)}"
        )
        ImmersiveProgress(
            progress = progress,
            positionMs = playerState.positionMs,
            durationMs = nowPlaying.durationMs,
            canSeek = playerState.canSeek,
            onSeek = onSeek
        )
        PrimaryControls(
            isPlaying = playerState.isPlaying,
            canPlayPreviousSegment = canPlayPreviousSegment,
            canPlayNextSegment = canPlayNextSegment,
            onSkipBackward = onSkipBackward,
            onPlayPreviousSegment = { onPlaySegment(nowPlaying.segmentIndex - 1) },
            onTogglePlayback = onTogglePlayback,
            onPlayNextSegment = { onPlaySegment(nowPlaying.segmentIndex + 1) },
            onSkipForward = onSkipForward
        )
        SecondaryControls(
            speedLabel = formatSpeed(playerState.playbackSpeed),
            onOpenSegments = { showSegmentPicker = true },
            onOpenSpeed = { showSpeedPicker = true },
            onAddBookmark = onAddBookmark,
            onOpenMore = onOpenMore
        )
    }

    if (showSegmentPicker) {
        SegmentPickerDialog(
            segmentCount = segmentCount,
            currentSegmentIndex = nowPlaying.segmentIndex,
            onSelectSegment = { index ->
                showSegmentPicker = false
                onPlaySegment(index)
            },
            onDismiss = { showSegmentPicker = false }
        )
    }

    if (showSpeedPicker) {
        PlaybackSpeedDialog(
            currentSpeed = playerState.playbackSpeed,
            appliesOnlyToCurrentBook = speedAppliesOnlyToCurrentBook,
            onSpeedChanged = onSelectPlaybackSpeed,
            onAppliesOnlyToCurrentBookChanged = onSpeedAppliesOnlyToCurrentBookChanged,
            onDismiss = { showSpeedPicker = false }
        )
    }
}

@Composable
private fun NowPlayingHeader(
    coverUrl: String,
    title: String,
    subtitle: String,
    segmentText: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CoverImage(
            url = coverUrl,
            title = title,
            modifier = Modifier.size(72.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$subtitle · $segmentText",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ListeningFocusPanel(
    title: String,
    subtitle: String,
    segmentText: String,
    progressText: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(132.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "$segmentText · $progressText",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ImmersiveProgress(
    progress: Float,
    positionMs: Long,
    durationMs: Long,
    canSeek: Boolean,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${formatDuration(positionMs)}/${formatDuration(durationMs)}",
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        Slider(
            value = progress,
            onValueChange = onSeek,
            enabled = canSeek,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun PrimaryControls(
    isPlaying: Boolean,
    canPlayPreviousSegment: Boolean,
    canPlayNextSegment: Boolean,
    onSkipBackward: () -> Unit,
    onPlayPreviousSegment: () -> Unit,
    onTogglePlayback: () -> Unit,
    onPlayNextSegment: () -> Unit,
    onSkipForward: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onSkipBackward, modifier = Modifier.size(54.dp)) {
            Icon(Icons.Filled.Replay30, contentDescription = "回退 30 秒")
        }
        IconButton(
            onClick = onPlayPreviousSegment,
            enabled = canPlayPreviousSegment,
            modifier = Modifier.size(54.dp)
        ) {
            Icon(Icons.Filled.SkipPrevious, contentDescription = "上一分 P")
        }
        FilledIconButton(
            onClick = onTogglePlayback,
            modifier = Modifier.size(76.dp)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                contentDescription = if (isPlaying) "暂停" else "播放",
                modifier = Modifier.size(42.dp)
            )
        }
        IconButton(
            onClick = onPlayNextSegment,
            enabled = canPlayNextSegment,
            modifier = Modifier.size(54.dp)
        ) {
            Icon(Icons.Filled.SkipNext, contentDescription = "下一分 P")
        }
        IconButton(onClick = onSkipForward, modifier = Modifier.size(54.dp)) {
            Icon(Icons.Filled.Forward30, contentDescription = "快进 30 秒")
        }
    }
}

@Composable
private fun SecondaryControls(
    speedLabel: String,
    onOpenSegments: () -> Unit,
    onOpenSpeed: () -> Unit,
    onAddBookmark: () -> Unit,
    onOpenMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SecondaryControlButton(
            icon = Icons.AutoMirrored.Filled.PlaylistPlay,
            label = "目录",
            onClick = onOpenSegments
        )
        SecondaryControlButton(
            icon = Icons.Filled.Speed,
            label = speedLabel,
            onClick = onOpenSpeed
        )
        SecondaryControlButton(
            icon = Icons.Filled.BookmarkAdd,
            label = "加书签",
            onClick = onAddBookmark
        )
        SecondaryControlButton(
            icon = Icons.Filled.MoreVert,
            label = "更多",
            onClick = onOpenMore
        )
    }
}

@Composable
private fun SecondaryControlButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PlaybackSpeedDialog(
    currentSpeed: Float,
    appliesOnlyToCurrentBook: Boolean,
    onSpeedChanged: (Float) -> Unit,
    onAppliesOnlyToCurrentBookChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "播放速度") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = formatSpeed(currentSpeed),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Slider(
                    value = currentSpeed.coerceIn(MIN_PLAYBACK_SPEED, MAX_PLAYBACK_SPEED),
                    onValueChange = { speed ->
                        onSpeedChanged(roundPlaybackSpeed(speed))
                    },
                    valueRange = MIN_PLAYBACK_SPEED..MAX_PLAYBACK_SPEED,
                    modifier = Modifier.fillMaxWidth()
                )
                PlaybackSpeedMarkers()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "仅用于本书",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (appliesOnlyToCurrentBook) "只保存到当前听书条目" else "保存为全局播放速度",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = appliesOnlyToCurrentBook,
                        onCheckedChange = onAppliesOnlyToCurrentBookChanged
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(text = "关闭")
            }
        }
    )
}

@Composable
private fun SegmentPickerDialog(
    segmentCount: Int,
    currentSegmentIndex: Int,
    onSelectSegment: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "选择分 P") },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items((0 until segmentCount).toList(), key = { it }) { index ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectSegment(index) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (index == currentSegmentIndex) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (index == currentSegmentIndex) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "P${index + 1}",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(text = "关闭")
            }
        }
    )
}

@Composable
private fun PlaybackMoreDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "播放设置") },
        text = {
            Text(
                text = "当前版本支持目录、倍速和书签。更多播放设置会在后续版本扩展。",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(text = "关闭")
            }
        }
    )
}

@Composable
private fun CoverImage(
    url: String,
    title: String,
    modifier: Modifier = Modifier
) {
    val coverUrl = url.toDisplayImageUrl()
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        CoverPlaceholder(title = title, hasCoverUrl = coverUrl.isNotBlank())
        if (coverUrl.isNotBlank()) {
            AsyncImage(
                model = coverUrl,
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun CoverPlaceholder(
    title: String,
    hasCoverUrl: Boolean,
    modifier: Modifier = Modifier
) {
    val initial = title.trim().take(1).ifBlank { "听" }
    val label = if (hasCoverUrl) initial else "无封面"
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.tertiary
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            style = if (label.length > 1) {
                MaterialTheme.typography.labelLarge
            } else {
                MaterialTheme.typography.headlineMedium
            },
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BookmarkCard(
    bookmark: app.cat.listen.data.model.PlaybackBookmark,
    editing: Boolean,
    editingNote: String,
    onClick: () -> Unit,
    onStartRename: () -> Unit,
    onEditingNoteChanged: (String) -> Unit,
    onConfirmRename: () -> Unit,
    onCancelRename: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.BookmarkAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = !editing, onClick = onClick)
                ) {
                    Text(
                        text = bookmark.note,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "第 ${bookmark.segmentIndex + 1} 段 · ${formatDuration(bookmark.positionMs)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onStartRename) {
                    Icon(Icons.Filled.Edit, contentDescription = "重命名书签")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "删除书签")
                }
            }
            if (editing) {
                OutlinedTextField(
                    value = editingNote,
                    onValueChange = onEditingNoteChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(text = "书签名称") },
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(onClick = onConfirmRename, modifier = Modifier.weight(1f)) {
                        Text(text = "保存")
                    }
                    Button(onClick = onCancelRename, modifier = Modifier.weight(1f)) {
                        Text(text = "取消")
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyPlayerCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(progress = { 0f }, modifier = Modifier.fillMaxWidth())
            Text(
                text = "还没有播放内容",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "从首页或收藏夹选择条目",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun String.toDisplayImageUrl(): String {
    val rawUrl = trim()
    return when {
        rawUrl.startsWith("//") -> "https:$rawUrl"
        rawUrl.startsWith("http://") -> "https://${rawUrl.removePrefix("http://")}"
        else -> rawUrl
    }
}

private fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1_000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}

private fun formatSpeed(speed: Float): String {
    return if (speed % 1f == 0f) {
        "${speed.toInt()}x"
    } else {
        "${speed}x"
    }
}

private fun Float.isSameSpeed(other: Float): Boolean = kotlin.math.abs(this - other) < SPEED_EPSILON

private fun roundPlaybackSpeed(speed: Float): Float {
    return (kotlin.math.floor(speed.coerceIn(MIN_PLAYBACK_SPEED, MAX_PLAYBACK_SPEED).toDouble() * 10.0 + 0.5) / 10.0).toFloat()
}

@Composable
private fun PlaybackSpeedMarkers() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        PLAYBACK_SPEED_MARKERS.forEach { speed ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(MaterialTheme.colorScheme.onSurfaceVariant)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = formatSpeed(speed),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private const val SPEED_EPSILON = 0.001f
private const val MIN_PLAYBACK_SPEED = 0.5f
private const val MAX_PLAYBACK_SPEED = 3f
private val PLAYBACK_SPEED_MARKERS = listOf(0.5f, 1f, 1.5f, 2f, 2.5f, 3f)
