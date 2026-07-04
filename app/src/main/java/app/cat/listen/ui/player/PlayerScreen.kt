package app.cat.listen.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forward30
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay30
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
    val state by viewModel.state.collectAsState()
    val playerState = state.playerState

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(innerPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                }
                Text(
                    text = "播放",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        item {
            if (playerState.nowPlaying == null) {
                EmptyPlayerCard()
            } else {
                PlayerPanel(
                    playerState = playerState,
                    onSeek = viewModel::seekTo,
                    onSkipBackward = viewModel::skipBackward,
                    onTogglePlayback = viewModel::togglePlayback,
                    onSkipForward = viewModel::skipForward,
                    onAddBookmark = viewModel::addBookmark,
                    segmentCount = state.segmentCount,
                    onPlaySegment = viewModel::playSegment
                )
            }
        }
        if (state.bookmarks.isNotEmpty()) {
            item {
                Text(
                    text = "书签",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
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

@Composable
private fun PlayerPanel(
    playerState: PlayerUiState,
    onSeek: (Float) -> Unit,
    onSkipBackward: () -> Unit,
    onTogglePlayback: () -> Unit,
    onSkipForward: () -> Unit,
    onAddBookmark: () -> Unit,
    segmentCount: Int,
    onPlaySegment: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val nowPlaying = playerState.nowPlaying ?: return
    var showSegmentPicker by remember { mutableStateOf(false) }
    val progress = if (nowPlaying.durationMs > 0L) {
        (playerState.positionMs.toFloat() / nowPlaying.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            CoverImage(
                url = nowPlaying.coverUrl,
                title = nowPlaying.title,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = nowPlaying.title,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = nowPlaying.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(modifier = Modifier.fillMaxWidth()) {
            Slider(
                value = progress,
                onValueChange = onSeek,
                enabled = playerState.canSeek
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDuration(playerState.positionMs),
                    style = MaterialTheme.typography.labelSmall
                )
                Text(
                    text = formatDuration(nowPlaying.durationMs),
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onSkipBackward) {
                Icon(Icons.Filled.Replay30, contentDescription = "回退 30 秒")
            }
            FilledIconButton(
                onClick = onTogglePlayback,
                modifier = Modifier.size(64.dp)
            ) {
                Icon(
                    imageVector = if (playerState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (playerState.isPlaying) "暂停" else "播放",
                    modifier = Modifier.size(34.dp)
                )
            }
            IconButton(onClick = onSkipForward) {
                Icon(Icons.Filled.Forward30, contentDescription = "快进 30 秒")
            }
            IconButton(onClick = onAddBookmark) {
                Icon(Icons.Filled.BookmarkAdd, contentDescription = "添加书签")
            }
        }
        if (segmentCount > 1) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showSegmentPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "选择分 P：P${nowPlaying.segmentIndex + 1}/$segmentCount")
                }
            }
        }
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
private fun CoverImage(
    url: String,
    title: String,
    modifier: Modifier = Modifier
) {
    if (url.isBlank()) {
        CoverPlaceholder(title = title, modifier = modifier)
        return
    }
    AsyncImage(
        model = url,
        contentDescription = title,
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp)),
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun CoverPlaceholder(
    title: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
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
            text = title.take(1),
            color = Color.White,
            style = MaterialTheme.typography.displayMedium,
            fontWeight = FontWeight.Bold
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
        modifier = modifier.fillMaxWidth()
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
                    Text(text = bookmark.note, style = MaterialTheme.typography.titleSmall)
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
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LinearProgressIndicator(progress = { 0f }, modifier = Modifier.fillMaxWidth())
            Text(
                text = "还没有播放内容",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "从首页或收藏夹选择条目",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatMinutes(durationMs: Long): Long = durationMs / 60_000L

private fun formatDuration(durationMs: Long): String {
    val totalSeconds = durationMs / 1_000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "$minutes:${seconds.toString().padStart(2, '0')}"
}
