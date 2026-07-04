package app.cat.listen.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.repository.LibraryRepository
import app.cat.listen.data.repository.PlaybackProgressRepository
import app.cat.listen.player.ListeningSessionCoordinator
import app.cat.listen.player.PlayerController
import app.cat.listen.player.RecentListeningStore
import app.cat.listen.player.PlayerUiState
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
    val isNowPlaying: Boolean
)

data class HomeUiState(
    val nowPlaying: HomeListenItemUiModel? = null,
    val recentItems: List<HomeListenItemUiModel> = emptyList(),
    val libraryItems: List<HomeListenItemUiModel> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val libraryRepository: LibraryRepository,
    private val playbackProgressRepository: PlaybackProgressRepository,
    private val playerController: PlayerController,
    private val recentListeningStore: RecentListeningStore,
    private val listeningSessionCoordinator: ListeningSessionCoordinator
) : ViewModel() {

    private val mutableState = MutableStateFlow(loadState())

    val state: StateFlow<HomeUiState> = mutableState.asStateFlow()

    fun play(listenItem: ListenItem) {
        viewModelScope.launch {
            runCatching {
                listeningSessionCoordinator.play(listenItem)
            }
            refresh()
        }
    }

    fun refresh() {
        mutableState.value = loadState()
    }

    private fun loadState(): HomeUiState {
        val items = libraryRepository.getListenItems()
        val playerState = playerController.state.value
        val recentIds = recentListeningStore.recentIds.value
        val recentItems = recentIds.mapNotNull { id -> items.firstOrNull { it.id == id } }
        val nowPlaying = playerState.nowPlaying?.listenItemId?.let { id ->
            items.firstOrNull { it.id == id }?.toUiModel(playerState)
        }

        return HomeUiState(
            nowPlaying = nowPlaying,
            recentItems = recentItems.map { it.toUiModel(playerState) },
            libraryItems = items.map { it.toUiModel(playerState) }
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
            isNowPlaying = isNowPlaying
        )
    }

    private fun formatMinutes(durationMs: Long): Long = durationMs / 60_000L
}
