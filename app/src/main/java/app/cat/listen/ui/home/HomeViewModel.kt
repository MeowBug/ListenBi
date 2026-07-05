package app.cat.listen.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.repository.LibraryRepository
import app.cat.listen.data.repository.PlaybackProgressRepository
import app.cat.listen.player.ListeningSessionCoordinator
import app.cat.listen.player.PlayerController
import app.cat.listen.player.PlayerUiState
import app.cat.listen.player.RecentListeningStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeListenItemUiModel(
    val listenItem: ListenItem,
    val progressText: String,
    val progressFraction: Float,
    val isNowPlaying: Boolean,
    val isPlaying: Boolean,
    val shouldShowProgress: Boolean
)

data class HomeUiState(
    val shelfItems: List<HomeListenItemUiModel> = emptyList(),
    val expandedItemId: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val libraryRepository: LibraryRepository,
    private val playbackProgressRepository: PlaybackProgressRepository,
    private val playerController: PlayerController,
    private val recentListeningStore: RecentListeningStore,
    private val listeningSessionCoordinator: ListeningSessionCoordinator
) : ViewModel() {

    private val mutableState = MutableStateFlow(loadState(expandedItemId = null))

    val state: StateFlow<HomeUiState> = mutableState.asStateFlow()

    fun playOrPause(listenItem: ListenItem) {
        val playerState = playerController.state.value
        if (playerState.nowPlaying?.listenItemId == listenItem.id && playerState.isPlaying) {
            playerController.pause()
            listeningSessionCoordinator.persistCurrentProgress()
            refresh()
            return
        }
        play(listenItem)
    }

    fun play(listenItem: ListenItem) {
        viewModelScope.launch {
            runCatching {
                listeningSessionCoordinator.play(listenItem)
            }
            refresh()
        }
    }

    fun refresh() {
        mutableState.value = loadState(expandedItemId = mutableState.value.expandedItemId)
    }

    fun toggleExpandedItem(listenItemId: String) {
        mutableState.value = mutableState.value.copy(
            expandedItemId = if (mutableState.value.expandedItemId == listenItemId) null else listenItemId
        )
    }

    fun collapseExpandedItem() {
        if (mutableState.value.expandedItemId != null) {
            mutableState.value = mutableState.value.copy(expandedItemId = null)
        }
    }

    fun deleteListenItem(listenItemId: String) {
        val playerState = playerController.state.value
        if (playerState.nowPlaying?.listenItemId == listenItemId) {
            playerController.pause()
            listeningSessionCoordinator.persistCurrentProgress()
        }
        libraryRepository.deleteListenItem(listenItemId)
        mutableState.value = loadState(expandedItemId = null)
    }

    private fun loadState(expandedItemId: String?): HomeUiState {
        val items = libraryRepository.getListenItems()
        val playerState = playerController.state.value
        val recentRank = recentListeningStore.recentIds.value
            .withIndex()
            .associate { it.value to it.index }
        val sortedItems = items.sortedWith(
            compareBy<ListenItem> { recentRank[it.id] ?: Int.MAX_VALUE }
                .thenBy { it.title }
        )
        return HomeUiState(
            shelfItems = sortedItems.map { it.toUiModel(playerState) },
            expandedItemId = expandedItemId?.takeIf { id -> sortedItems.any { it.id == id } }
        )
    }

    private fun ListenItem.toUiModel(playerState: PlayerUiState): HomeListenItemUiModel {
        val isNowPlaying = playerState.nowPlaying?.listenItemId == id
        val progress = playbackProgressRepository.getPlaybackProgress(id)
        val positionMs = if (isNowPlaying) playerState.positionMs else progress?.positionMs ?: 0L
        val segmentIndex = if (isNowPlaying) {
            playerState.nowPlaying?.segmentIndex ?: 0
        } else {
            progress?.segmentIndex ?: 0
        }
        val fraction = if (totalDurationMs > 0L) {
            (positionMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        return HomeListenItemUiModel(
            listenItem = this,
            progressText = "第 ${segmentIndex + 1}/${segmentCount} 段 · ${formatMinutes(positionMs)}/${formatMinutes(totalDurationMs)} 分钟",
            progressFraction = fraction,
            isNowPlaying = isNowPlaying,
            isPlaying = isNowPlaying && playerState.isPlaying,
            shouldShowProgress = isNowPlaying
        )
    }

    private fun formatMinutes(durationMs: Long): Long = durationMs / 60_000L
}
