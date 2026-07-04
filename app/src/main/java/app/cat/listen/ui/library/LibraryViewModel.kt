package app.cat.listen.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.repository.BookmarkRepository
import app.cat.listen.data.repository.LibraryRepository
import app.cat.listen.data.repository.PlaybackProgressRepository
import app.cat.listen.player.ListeningSessionCoordinator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LibraryEntryUiModel(
    val listenItem: ListenItem,
    val progressSummary: String,
    val bookmarkCount: Int
)

data class LibraryUiState(
    val entries: List<LibraryEntryUiModel> = emptyList()
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val libraryRepository: LibraryRepository,
    private val playbackProgressRepository: PlaybackProgressRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val listeningSessionCoordinator: ListeningSessionCoordinator
) : ViewModel() {

    private val mutableState = MutableStateFlow(loadState())

    val state: StateFlow<LibraryUiState> = mutableState.asStateFlow()

    fun play(listenItem: ListenItem) {
        viewModelScope.launch {
            runCatching {
                listeningSessionCoordinator.play(listenItem)
            }
        }
    }

    private fun loadState(): LibraryUiState {
        val entries = libraryRepository.getListenItems().map { item ->
            val progress = playbackProgressRepository.getPlaybackProgress(item.id)
            val bookmarks = bookmarkRepository.getBookmarks(item.id)
            LibraryEntryUiModel(
                listenItem = item,
                progressSummary = progress?.let {
                    "第 ${it.segmentIndex + 1} 段 · ${it.positionMs / 60_000L} 分钟"
                } ?: "尚未开始",
                bookmarkCount = bookmarks.size
            )
        }
        return LibraryUiState(entries = entries)
    }
}
