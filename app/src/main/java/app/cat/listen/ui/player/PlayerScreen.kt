package app.cat.listen.ui.player

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel,
    innerPadding: PaddingValues,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(viewModel) {
        viewModel.refresh()
    }
    BackHandler(onBack = onBack)
    val state by viewModel.state.collectAsStateWithLifecycle()
    PlayerContent(
        state = state,
        innerPadding = innerPadding,
        onBack = onBack,
        onSeek = viewModel::seekTo,
        onSkipBackward = viewModel::skipBackward,
        onTogglePlayback = viewModel::togglePlayback,
        onSkipForward = viewModel::skipForward,
        onSelectSegment = viewModel::playSegment,
        onSpeedChanged = viewModel::setPlaybackSpeed,
        onSpeedScopeChanged = viewModel::setSpeedAppliesOnlyToCurrentBook,
        onAddBookmark = viewModel::addBookmark,
        onOpenBookmark = viewModel::jumpToBookmark,
        onStartRename = viewModel::startRenameBookmark,
        onEditingNoteChanged = viewModel::updateEditingBookmarkNote,
        onConfirmRename = viewModel::confirmRenameBookmark,
        onCancelRename = viewModel::cancelRenameBookmark,
        onDeleteBookmark = viewModel::deleteBookmark,
        modifier = modifier
    )
}
