package app.cat.listen.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.repository.LibraryRepository
import app.cat.listen.data.repository.PlaybackProgressRepository
import app.cat.listen.data.remote.BilibiliRemoteDataSource
import app.cat.listen.player.ListeningSessionCoordinator
import app.cat.listen.player.PlayerController
import app.cat.listen.player.PlayerUiState
import app.cat.listen.player.RecentListeningStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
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
    val expandedItemId: String? = null,
    val isAddDialogVisible: Boolean = false,
    val videoInput: String = "",
    val addErrorMessage: String? = null,
    val isAddingVideo: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val libraryRepository: LibraryRepository,
    private val playbackProgressRepository: PlaybackProgressRepository,
    private val playerController: PlayerController,
    private val recentListeningStore: RecentListeningStore,
    private val listeningSessionCoordinator: ListeningSessionCoordinator,
    private val remoteDataSource: BilibiliRemoteDataSource
) : ViewModel() {

    private val mutableState = MutableStateFlow(loadState(expandedItemId = null, previous = null))
    private val uiMessageChannel = Channel<String>(capacity = Channel.BUFFERED)

    val state: StateFlow<HomeUiState> = mutableState.asStateFlow()
    val uiMessages: Flow<String> = uiMessageChannel.receiveAsFlow()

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
        val playerState = playerController.state.value
        if (playerState.nowPlaying?.listenItemId == listenItem.id) {
            if (!playerState.isPlaying) {
                playerController.resume()
                listeningSessionCoordinator.persistCurrentProgress()
                refresh()
            }
            return
        }
        viewModelScope.launch {
            runCatching {
                listeningSessionCoordinator.play(listenItem)
            }
            refresh()
        }
    }

    fun refresh() {
        mutableState.value = loadState(
            expandedItemId = mutableState.value.expandedItemId,
            previous = mutableState.value
        )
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

    fun showAddDialog() {
        mutableState.value = mutableState.value.copy(
            isAddDialogVisible = true,
            videoInput = "",
            addErrorMessage = null
        )
    }

    fun hideAddDialog() {
        if (!mutableState.value.isAddingVideo) {
            mutableState.value = mutableState.value.copy(
                isAddDialogVisible = false,
                videoInput = "",
                addErrorMessage = null
            )
        }
    }

    fun onVideoInputChanged(input: String) {
        mutableState.value = mutableState.value.copy(videoInput = input, addErrorMessage = null)
    }

    fun addVideoFromInput() {
        val parsed = BilibiliVideoInputParser.parse(mutableState.value.videoInput)
        if (parsed is BilibiliVideoInput.Invalid) {
            mutableState.value = mutableState.value.copy(addErrorMessage = parsed.message)
            return
        }
        viewModelScope.launch {
            mutableState.value = mutableState.value.copy(
                isAddingVideo = true,
                addErrorMessage = null
            )
            runCatching {
                val detail = when (parsed) {
                    is BilibiliVideoInput.Bvid -> remoteDataSource.getVideoDetail(
                        bvid = parsed.value,
                        aid = null
                    )
                    is BilibiliVideoInput.Aid -> remoteDataSource.getVideoDetail(
                        bvid = null,
                        aid = parsed.value
                    )
                    is BilibiliVideoInput.Invalid -> error(parsed.message)
                }
                val beforeIds = libraryRepository.getListenItems().map { it.id }.toSet()
                val created = libraryRepository.addListenItemFromVideoDetail(detail)
                val wasExisting = created.id in beforeIds
                created to wasExisting
            }.onSuccess { (created, wasExisting) ->
                val refreshed = loadState(expandedItemId = null, previous = mutableState.value)
                mutableState.value = refreshed.copy(
                    isAddDialogVisible = false,
                    videoInput = "",
                    isAddingVideo = false
                )
                uiMessageChannel.send(
                    if (wasExisting) {
                        "已在书架中：${created.title}"
                    } else {
                        "已添加：${created.title}"
                    }
                )
            }.onFailure { throwable ->
                mutableState.value = mutableState.value.copy(
                    isAddingVideo = false,
                    addErrorMessage = throwable.message ?: "添加失败，请稍后重试"
                )
            }
        }
    }

    fun deleteListenItem(listenItemId: String) {
        val playerState = playerController.state.value
        if (playerState.nowPlaying?.listenItemId == listenItemId) {
            playerController.pause()
            listeningSessionCoordinator.persistCurrentProgress()
        }
        libraryRepository.deleteListenItem(listenItemId)
        mutableState.value = loadState(expandedItemId = null, previous = mutableState.value)
    }

    private fun loadState(expandedItemId: String?, previous: HomeUiState?): HomeUiState {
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
            expandedItemId = expandedItemId?.takeIf { id -> sortedItems.any { it.id == id } },
            isAddDialogVisible = previous?.isAddDialogVisible ?: false,
            videoInput = previous?.videoInput.orEmpty(),
            addErrorMessage = previous?.addErrorMessage,
            isAddingVideo = previous?.isAddingVideo ?: false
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
