package app.cat.listen.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cat.listen.data.preferences.PlaybackSettingsRepository
import app.cat.listen.data.preferences.PlaybackSpeedPreferences
import app.cat.listen.data.model.PlaybackBookmark
import app.cat.listen.data.repository.LibraryRepository
import app.cat.listen.data.repository.BookmarkRepository
import app.cat.listen.player.ListeningSessionCoordinator
import app.cat.listen.player.PlayerController
import app.cat.listen.player.PlayerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class PlayerScreenUiState(
    val playerState: PlayerUiState = PlayerUiState(),
    val bookmarks: List<PlaybackBookmark> = emptyList(),
    val segmentCount: Int = 1,
    val speedAppliesOnlyToCurrentBook: Boolean = false,
    val editingBookmarkId: String? = null,
    val editingBookmarkNote: String = ""
)

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playerController: PlayerController,
    private val libraryRepository: LibraryRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val playbackSettingsRepository: PlaybackSettingsRepository,
    private val listeningSessionCoordinator: ListeningSessionCoordinator
) : ViewModel() {

    private val mutableState = MutableStateFlow(
        PlayerScreenUiState(playerState = playerController.state.value)
    )

    val state: StateFlow<PlayerScreenUiState> = mutableState.asStateFlow()
    private var globalPlaybackSpeed = 1f
    private var bookPlaybackSpeeds: Map<String, Float> = emptyMap()

    init {
        viewModelScope.launch {
            playbackSettingsRepository.globalPlaybackSpeed.collect { speed ->
                globalPlaybackSpeed = speed
                applyStoredSpeedForCurrentItem()
            }
        }
        viewModelScope.launch {
            playbackSettingsRepository.bookPlaybackSpeeds.collect { speeds ->
                bookPlaybackSpeeds = speeds
                applyStoredSpeedForCurrentItem()
            }
        }
        viewModelScope.launch {
            playerController.state.collect { playerState ->
                val listenItemId = playerState.nowPlaying?.listenItemId
                val current = mutableState.value
                val effectiveSpeed = PlaybackSpeedPreferences.resolvePlaybackSpeed(
                    listenItemId = listenItemId,
                    globalSpeed = globalPlaybackSpeed,
                    bookSpeeds = bookPlaybackSpeeds
                )
                if (!playerState.playbackSpeed.isSameSpeed(effectiveSpeed)) {
                    playerController.setPlaybackSpeed(effectiveSpeed)
                }
                mutableState.value = PlayerScreenUiState(
                    playerState = playerController.state.value,
                    bookmarks = listenItemId?.let(bookmarkRepository::getBookmarks).orEmpty(),
                    segmentCount = (listenItemId?.let(::segmentCountFor) ?: 1).coerceAtLeast(1),
                    speedAppliesOnlyToCurrentBook = current.speedAppliesOnlyToCurrentBook,
                    editingBookmarkId = current.editingBookmarkId,
                    editingBookmarkNote = current.editingBookmarkNote
                )
            }
        }
    }

    fun refresh() {
        val playerState = playerController.state.value
        val listenItemId = playerState.nowPlaying?.listenItemId
        mutableState.value = PlayerScreenUiState(
            playerState = playerState,
            bookmarks = listenItemId?.let(bookmarkRepository::getBookmarks).orEmpty(),
            segmentCount = (listenItemId?.let(::segmentCountFor) ?: 1).coerceAtLeast(1),
            speedAppliesOnlyToCurrentBook = mutableState.value.speedAppliesOnlyToCurrentBook,
            editingBookmarkId = mutableState.value.editingBookmarkId,
            editingBookmarkNote = mutableState.value.editingBookmarkNote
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

    fun setPlaybackSpeed(speed: Float) {
        val safeSpeed = PlaybackSpeedPreferences.sanitizePlaybackSpeed(speed)
        playerController.setPlaybackSpeed(safeSpeed)
        viewModelScope.launch {
            val listenItemId = playerController.state.value.nowPlaying?.listenItemId
            if (mutableState.value.speedAppliesOnlyToCurrentBook && listenItemId != null) {
                playbackSettingsRepository.setBookPlaybackSpeed(listenItemId, safeSpeed)
            } else {
                playbackSettingsRepository.setGlobalPlaybackSpeed(safeSpeed)
            }
        }
        refresh()
    }

    fun setSpeedAppliesOnlyToCurrentBook(enabled: Boolean) {
        mutableState.value = mutableState.value.copy(speedAppliesOnlyToCurrentBook = enabled)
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
                note = "书签 ${state.value.bookmarks.size + 1}",
                createdAtEpochMs = System.currentTimeMillis()
            )
        )
        listeningSessionCoordinator.persistCurrentProgress()
        refresh()
    }

    fun jumpToBookmark(bookmark: PlaybackBookmark) {
        val listenItem = libraryRepository.getListenItems()
            .firstOrNull { it.id == bookmark.listenItemId }
            ?: return
        viewModelScope.launch {
            listeningSessionCoordinator.playSegment(
                listenItem = listenItem,
                segmentIndex = bookmark.segmentIndex,
                startPositionMs = bookmark.positionMs
            )
            refresh()
        }
    }

    fun deleteBookmark(bookmarkId: String) {
        bookmarkRepository.deleteBookmark(bookmarkId)
        refresh()
    }

    fun startRenameBookmark(bookmark: PlaybackBookmark) {
        mutableState.value = mutableState.value.copy(
            editingBookmarkId = bookmark.id,
            editingBookmarkNote = bookmark.note
        )
    }

    fun updateEditingBookmarkNote(note: String) {
        mutableState.value = mutableState.value.copy(editingBookmarkNote = note)
    }

    fun confirmRenameBookmark() {
        val current = mutableState.value
        val bookmarkId = current.editingBookmarkId ?: return
        val bookmark = current.bookmarks.firstOrNull { it.id == bookmarkId } ?: return
        bookmarkRepository.updateBookmark(
            bookmark.copy(note = current.editingBookmarkNote.ifBlank { "未命名书签" })
        )
        mutableState.value = current.copy(
            editingBookmarkId = null,
            editingBookmarkNote = ""
        )
        refresh()
    }

    fun cancelRenameBookmark() {
        mutableState.value = mutableState.value.copy(
            editingBookmarkId = null,
            editingBookmarkNote = ""
        )
    }

    fun playSegment(segmentIndex: Int) {
        val nowPlaying = playerController.state.value.nowPlaying ?: return
        val listenItem = libraryRepository.getListenItems()
            .firstOrNull { it.id == nowPlaying.listenItemId }
            ?: return
        viewModelScope.launch {
            listeningSessionCoordinator.playSegment(
                listenItem = listenItem,
                segmentIndex = segmentIndex,
                startPositionMs = 0L
            )
            refresh()
        }
    }

    fun leavePlayer() {
        viewModelScope.launch {
            listeningSessionCoordinator.persistCurrentProgress()
            if (!playbackSettingsRepository.backgroundPlaybackEnabled.first()) {
                playerController.pause()
                listeningSessionCoordinator.persistCurrentProgress()
            }
            refresh()
        }
    }

    private fun segmentCountFor(listenItemId: String): Int {
        return libraryRepository.getListenItems()
            .firstOrNull { it.id == listenItemId }
            ?.segmentCount
            ?: 1
    }

    private fun applyStoredSpeedForCurrentItem() {
        val listenItemId = playerController.state.value.nowPlaying?.listenItemId
        val speed = PlaybackSpeedPreferences.resolvePlaybackSpeed(
            listenItemId = listenItemId,
            globalSpeed = globalPlaybackSpeed,
            bookSpeeds = bookPlaybackSpeeds
        )
        if (!playerController.state.value.playbackSpeed.isSameSpeed(speed)) {
            playerController.setPlaybackSpeed(speed)
            refresh()
        }
    }

    private fun Float.isSameSpeed(other: Float): Boolean {
        return kotlin.math.abs(this - other) < 0.001f
    }
}
