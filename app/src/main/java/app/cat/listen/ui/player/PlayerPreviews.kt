package app.cat.listen.ui.player

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.cat.listen.data.model.NowPlayingItem
import app.cat.listen.data.preferences.AppThemeMode
import app.cat.listen.player.PlayerUiState
import app.cat.listen.ui.theme.ListenBiTheme

private val previewPlayingState = PlayerScreenUiState(
    playerState = PlayerUiState(
        nowPlaying = NowPlayingItem(
            listenItemId = "preview",
            title = "夜间电台：山间来信与旅行随笔",
            subtitle = "示例作者",
            coverUrl = "",
            segmentIndex = 1,
            durationMs = 4_530_000L
        ),
        isPlaying = true,
        positionMs = 932_000L,
        playbackSpeed = 1.3f
    ),
    segmentCount = 5
)

@Preview(name = "正常 · 浅色", widthDp = 393, heightDp = 760, showBackground = true)
@Preview(name = "小屏 · 大字号", widthDp = 320, heightDp = 560, fontScale = 2f, showBackground = true)
@Composable
private fun PlayingPreview() {
    PlayerPreview(previewPlayingState)
}

@Preview(name = "正常 · 黑夜模式", widthDp = 393, heightDp = 760, showBackground = true)
@Composable
private fun NightPlayingPreview() {
    PlayerPreview(previewPlayingState, themeMode = AppThemeMode.NIGHT)
}

@Preview(name = "空态", widthDp = 393, heightDp = 760, showBackground = true)
@Composable
private fun EmptyPreview() {
    PlayerPreview(PlayerScreenUiState())
}

@Preview(name = "加载", widthDp = 393, heightDp = 760, showBackground = true)
@Composable
private fun LoadingPreview() {
    PlayerPreview(previewPlayingState.copy(playerState = previewPlayingState.playerState.copy(isBuffering = true)))
}

@Preview(name = "错误 · 深色", widthDp = 393, heightDp = 760, showBackground = true)
@Composable
private fun ErrorPreview() {
    PlayerPreview(
        state = previewPlayingState.copy(
            playerState = previewPlayingState.playerState.copy(isPlaying = false, hasPlaybackError = true)
        ),
        themeMode = AppThemeMode.NIGHT
    )
}

@Composable
private fun PlayerPreview(state: PlayerScreenUiState, themeMode: AppThemeMode = AppThemeMode.DEFAULT) {
    ListenBiTheme(themeMode = themeMode, dynamicColor = false) {
        PlayerContent(
            state = state,
            innerPadding = PaddingValues(top = 24.dp, bottom = 24.dp),
            onBack = {},
            onSeek = {},
            onSkipBackward = {},
            onTogglePlayback = {},
            onSkipForward = {},
            onSelectSegment = {},
            onSpeedChanged = {},
            onSpeedScopeChanged = {},
            onAddBookmark = {},
            onOpenBookmark = {},
            onStartRename = {},
            onEditingNoteChanged = {},
            onConfirmRename = {},
            onCancelRename = {},
            onDeleteBookmark = {}
        )
    }
}
