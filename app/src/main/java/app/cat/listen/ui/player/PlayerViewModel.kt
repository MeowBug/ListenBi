package app.cat.listen.ui.player

import androidx.lifecycle.ViewModel
import app.cat.listen.data.model.PlaybackBookmark
import app.cat.listen.data.repository.BookmarkRepository
import app.cat.listen.player.ListeningSessionCoordinator
import app.cat.listen.player.PlayerController
import app.cat.listen.player.PlayerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import javax.inject.Inject

data class PlayerScreenUiState(
    val playerState: PlayerUiState = PlayerUiState(),
    val bookmarks: List<PlaybackBookmark> = emptyList()
)

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playerController: PlayerController,
    private val bookmarkRepository: BookmarkRepository,
    private val listeningSessionCoordinator: ListeningSessionCoordinator
) : ViewModel() {

    private val mutableState = MutableStateFlow(
        PlayerScreenUiState(playerState = playerController.state.value)
    )

    val state: StateFlow<PlayerScreenUiState> = mutableState.asStateFlow()

    fun refresh() {
        val playerState = playerController.state.value
        val listenItemId = playerState.nowPlaying?.listenItemId
        mutableState.value = PlayerScreenUiState(
            playerState = playerState,
            bookmarks = listenItemId?.let(bookmarkRepository::getBookmarks).orEmpty()
        )
    }

    fun togglePlayback() {
        if (state.value.playerState.isPlaying) {
            playerController.pause()
        } else {
            playerController.resume()
        }
        refresh()
    }

    fun skipForward() {
        playerController.skipForward()
        listeningSessionCoordinator.persistCurrentProgress()
        refresh()
    }

    fun skipBackward() {
        playerController.skipBackward()
        listeningSessionCoordinator.persistCurrentProgress()
        refresh()
    }

    fun seekTo(fraction: Float) {
        val nowPlaying = playerController.state.value.nowPlaying ?: return
        playerController.seekTo((nowPlaying.durationMs * fraction.coerceIn(0f, 1f)).toLong())
        listeningSessionCoordinator.persistCurrentProgress()
        refresh()
    }

    fun addBookmark() {
        val playerState = playerController.state.value
        val nowPlaying = playerState.nowPlaying ?: return
        bookmarkRepository.addBookmark(
            PlaybackBookmark(
                id = UUID.randomUUID().toString(),
                listenItemId = nowPlaying.listenItemId,
                segmentIndex = nowPlaying.segmentIndex,
                positionMs = playerState.positionMs,
                note = "骨架版书签 ${state.value.bookmarks.size + 1}",
                createdAtEpochMs = System.currentTimeMillis()
            )
        )
        listeningSessionCoordinator.persistCurrentProgress()
        refresh()
    }
}
