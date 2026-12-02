package app.cat.listen.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import app.cat.listen.ui.components.ListeningArtwork
import app.cat.listen.data.model.NowPlayingItem
import app.cat.listen.data.model.PlaybackBookmark

private enum class PlayerSheet {
    Segments,
    Speed,
    Bookmarks
}

@Composable
internal fun PlayerContent(
    state: PlayerScreenUiState,
    innerPadding: PaddingValues,
    onBack: () -> Unit,
    onSeek: (Float) -> Unit,
    onSkipBackward: () -> Unit,
    onTogglePlayback: () -> Unit,
    onSkipForward: () -> Unit,
    onSelectSegment: (Int) -> Unit,
    onSpeedChanged: (Float) -> Unit,
    onSpeedScopeChanged: (Boolean) -> Unit,
    onAddBookmark: () -> Unit,
    onOpenBookmark: (PlaybackBookmark) -> Unit,
    onStartRename: (PlaybackBookmark) -> Unit,
    onEditingNoteChanged: (String) -> Unit,
    onConfirmRename: () -> Unit,
    onCancelRename: () -> Unit,
    onDeleteBookmark: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val playerState = state.playerState
    val nowPlaying = playerState.nowPlaying
    var activeSheet by remember(nowPlaying?.listenItemId) { mutableStateOf<PlayerSheet?>(null) }
    val errorMessage = state.actionError ?: if (playerState.hasPlaybackError) {
        "音频暂时无法播放。"
    } else {
        null
    }

    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                }
                Text(
                    text = "正在播放",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            BoxWithConstraints(modifier = Modifier.weight(1f)) {
                val compact = maxWidth < 360.dp || maxHeight < 540.dp || LocalDensity.current.fontScale >= 1.5f
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 16.dp)
                ) {
                    if (nowPlaying != null) {
                        if (!compact) Spacer(Modifier.weight(1f))
                        NowPlayingHeader(
                            nowPlaying = nowPlaying,
                            segmentCount = state.segmentCount,
                            compact = compact
                        )
                    }
                    if (state.isChangingSegment || playerState.isBuffering) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("正在加载音频", style = MaterialTheme.typography.bodyMedium)
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }
                    if (errorMessage != null) {
                        PlayerMessage(
                            title = "播放遇到问题",
                            message = errorMessage,
                            isError = true
                        )
                    }
                    if (nowPlaying != null) {
                        if (!compact) Spacer(Modifier.weight(1f))
                        PlayerControls(
                            nowPlaying = nowPlaying,
                            playerState = playerState,
                            segmentCount = state.segmentCount,
                            onSeek = onSeek,
                            onSkipBackward = onSkipBackward,
                            onTogglePlayback = onTogglePlayback,
                            onSkipForward = onSkipForward,
                            onSelectSegment = onSelectSegment,
                            onOpenSegments = { activeSheet = PlayerSheet.Segments },
                            onOpenSpeed = { activeSheet = PlayerSheet.Speed },
                            onOpenBookmarks = { activeSheet = PlayerSheet.Bookmarks }
                        )
                    } else if (errorMessage == null && !state.isChangingSegment && !playerState.isBuffering) {
                        PlayerMessage(
                            title = "还没有播放内容",
                            message = "从首页或收藏夹选择条目"
                        )
                    }
                }
            }
        }
    }

    if (nowPlaying == null) return
    when (activeSheet) {
        PlayerSheet.Segments -> SegmentPickerSheet(
            segmentCount = state.segmentCount,
            currentSegmentIndex = nowPlaying.segmentIndex,
            onSelectSegment = { index ->
                activeSheet = null
                onSelectSegment(index)
            },
            onDismiss = { activeSheet = null }
        )

        PlayerSheet.Speed -> PlaybackSpeedSheet(
            currentSpeed = playerState.playbackSpeed,
            appliesOnlyToCurrentBook = state.speedAppliesOnlyToCurrentBook,
            onSpeedChanged = onSpeedChanged,
            onAppliesOnlyToCurrentBookChanged = onSpeedScopeChanged,
            onDismiss = { activeSheet = null }
        )

        PlayerSheet.Bookmarks -> BookmarkManagementSheet(
            bookmarks = state.bookmarks,
            editingBookmarkId = state.editingBookmarkId,
            editingBookmarkNote = state.editingBookmarkNote,
            onAddBookmark = onAddBookmark,
            onOpenBookmark = { bookmark ->
                onCancelRename()
                activeSheet = null
                onOpenBookmark(bookmark)
            },
            onStartRename = onStartRename,
            onEditingNoteChanged = onEditingNoteChanged,
            onConfirmRename = onConfirmRename,
            onCancelRename = onCancelRename,
            onDelete = onDeleteBookmark,
            onDismiss = {
                onCancelRename()
                activeSheet = null
            }
        )

        null -> Unit
    }
}

@Composable
private fun NowPlayingHeader(nowPlaying: NowPlayingItem, segmentCount: Int, compact: Boolean) {
    if (compact) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ListeningArtwork(nowPlaying.title, nowPlaying.coverUrl, Modifier.size(64.dp))
            NowPlayingDetails(nowPlaying, segmentCount, MaterialTheme.typography.titleMedium, Modifier.weight(1f))
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ListeningArtwork(
                title = nowPlaying.title,
                url = nowPlaying.coverUrl,
                modifier = Modifier.align(Alignment.CenterHorizontally).size(176.dp)
            )
            NowPlayingDetails(nowPlaying, segmentCount, MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun NowPlayingDetails(
    nowPlaying: NowPlayingItem,
    segmentCount: Int,
    titleStyle: TextStyle,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(nowPlaying.title, style = titleStyle, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (nowPlaying.subtitle.isNotBlank()) {
            Text(
                text = nowPlaying.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "第 ${nowPlaying.segmentIndex + 1} 段，共 $segmentCount 段",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PlayerMessage(title: String, message: String, isError: Boolean = false) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 12.dp, bottomEnd = 24.dp, bottomStart = 12.dp),
        colors = if (isError) {
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer
            )
        } else {
            CardDefaults.cardColors()
        }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
