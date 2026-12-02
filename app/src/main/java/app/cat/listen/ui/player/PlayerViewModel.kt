package app.cat.listen.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cat.listen.data.preferences.PlaybackSettingsStore
import app.cat.listen.data.preferences.PlaybackSpeedPreferences
import app.cat.listen.data.model.PlaybackBookmark
import app.cat.listen.data.repository.LibraryRepository
import app.cat.listen.data.repository.BookmarkRepository
import app.cat.listen.player.ListeningSessionCoordinator
import app.cat.listen.player.PlayerController
import app.cat.listen.player.PlayerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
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
    val editingBookmarkNote: String = "",
    val isChangingSegment: Boolean = false,
    val actionError: String? = null
)

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playerController: PlayerController,
    private val libraryRepository: LibraryRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val playbackSettingsRepository: PlaybackSettingsStore,
    private val listeningSessionCoordinator: ListeningSessionCoordinator
) : ViewModel() {

    private val mutableState = MutableStateFlow(
        PlayerScreenUiState(playerState = playerController.state.value)
    )

    val state: StateFlow<PlayerScreenUiState> = mutableState.asStateFlow()
    private var globalPlaybackSpeed = 1f
    private var bookPlaybackSpeeds: Map<String, Float> = emptyMap()
    private var pendingSegmentChanges = 0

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
                val effectiveSpeed = PlaybackSpeedPreferences.resolvePlaybackSpeed(
                    listenItemId = listenItemId,
                    globalSpeed = globalPlaybackSpeed,
                    bookSpeeds = bookPlaybackSpeeds
                )
                if (!playerState.playbackSpeed.isSameSpeed(effectiveSpeed)) {
                    playerController.setPlaybackSpeed(effectiveSpeed)
                }
                refresh()
            }
        }
    }

    fun refresh() {
        val playerState = playerController.state.value
        val listenItemId = playerState.nowPlaying?.listenItemId
        val current = mutableState.value
        val bookmarks = listenItemId?.let(bookmarkRepository::getBookmarks).orEmpty()
        val editingBookmarkId = current.editingBookmarkId?.takeIf { id ->
            bookmarks.any { it.id == id }
        }
        mutableState.value = current.copy(
            playerState = playerState,
            bookmarks = bookmarks,
            segmentCount = (listenItemId?.let(::segmentCountFor) ?: 1).coerceAtLeast(1),
            editingBookmarkId = editingBookmarkId,
            editingBookmarkNote = if (editingBookmarkId == null) "" else current.editingBookmarkNote,
            actionError = current.actionError.takeIf {
                current.playerState.nowPlaying?.listenItemId == listenItemId
            }
        )
    }

    fun togglePlayback() {
        listeningSessionCoordinator.togglePlayback()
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
        playSegment(bookmark.listenItemId, bookmark.segmentIndex, bookmark.positionMs)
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
        playSegment(nowPlaying.listenItemId, segmentIndex, startPositionMs = 0L)
    }

    private fun playSegment(listenItemId: String, segmentIndex: Int, startPositionMs: Long) {
        val listenItem = libraryRepository.getListenItems()
            .firstOrNull { it.id == listenItemId }
            ?: return

        viewModelScope.launch {
            pendingSegmentChanges++
            mutableState.value = mutableState.value.copy(isChangingSegment = true, actionError = null)
            try {
                listeningSessionCoordinator.playSegment(listenItem, segmentIndex, startPositionMs)
                mutableState.value = mutableState.value.copy(actionError = null)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                mutableState.value = mutableState.value.copy(
                    actionError = "无法打开所选分 P 或书签，请稍后再试。"
                )
            } finally {
                pendingSegmentChanges--
                mutableState.value = mutableState.value.copy(isChangingSegment = pendingSegmentChanges > 0)
                refresh()
            }
        }
    }

    suspend fun leavePlayer() {
        if (!playbackSettingsRepository.backgroundPlaybackEnabled.first()) {
            playerController.pause()
        }
        listeningSessionCoordinator.persistCurrentProgress()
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
