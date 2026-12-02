package app.cat.listen.ui.home

import app.cat.listen.data.fake.FakeLibraryRepository
import app.cat.listen.data.model.NowPlayingItem
import app.cat.listen.data.model.PlaybackBookmark
import app.cat.listen.data.model.PlaybackProgress
import app.cat.listen.data.repository.PlaybackProgressRepository
import app.cat.listen.player.ListeningSessionCoordinator
import app.cat.listen.player.PlayerController
import app.cat.listen.player.PlayerEvent
import app.cat.listen.player.PlayerUiState
import app.cat.listen.player.PlaybackSourceResolver
import app.cat.listen.player.RecentListeningStore
import app.cat.listen.player.ResolvedPlaybackSource
import app.cat.listen.testing.MainDispatcherRule
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.remote.BilibiliPageDto
import app.cat.listen.data.remote.BilibiliPlayUrlDto
import app.cat.listen.data.remote.BilibiliRemoteDataSource
import app.cat.listen.data.remote.BilibiliVideoDetailDto
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun collapseExpandedItem_clearsExpandedItem() = runTest {
        val viewModel = createViewModel()
        val itemId = viewModel.state.value.shelfItems.first().listenItem.id

        viewModel.toggleExpandedItem(itemId)
        assertEquals(itemId, viewModel.state.value.expandedItemId)

        viewModel.collapseExpandedItem()

        assertNull(viewModel.state.value.expandedItemId)
    }

    @Test
    fun play_currentlyPlayingItemDoesNotRestartPlayback() = runTest {
        val playerController = RecordingPlayerController()
        val viewModel = createViewModel(playerController = playerController)
        val item = viewModel.state.value.shelfItems.first().listenItem

        playerController.play(
            nowPlayingItem = NowPlayingItem(
                listenItemId = item.id,
                title = item.title,
                subtitle = item.authorName,
                coverUrl = item.coverUrl,
                segmentIndex = 0,
                durationMs = item.totalDurationMs
            ),
            startPositionMs = 12_000L,
            source = null
        )
        val initialPlayCallCount = playerController.playCallCount

        viewModel.play(item)
        testScheduler.advanceUntilIdle()

        assertEquals(initialPlayCallCount, playerController.playCallCount)
        assertTrue(playerController.state.value.isPlaying)
        assertEquals(12_000L, playerController.state.value.positionMs)
    }

    @Test
    fun addVideoFromInput_emitsSnackbarMessageAndDoesNotPersistInlineFeedback() = runTest {
        val viewModel = createViewModel()
        val messageDeferred = backgroundScope.async {
            viewModel.uiMessages.first()
        }

        viewModel.showAddDialog()
        viewModel.onVideoInputChanged("BV1xx411c7mD")
        viewModel.addVideoFromInput()
        testScheduler.advanceUntilIdle()

        assertTrue(!viewModel.state.value.isAddDialogVisible)
        assertNull(viewModel.state.value.addErrorMessage)
        assertEquals("已添加：测试视频", messageDeferred.await())
    }

    @Test
    fun continueCardPrefersActiveSessionOverLatestSavedProgress() = runTest {
        val items = FakeLibraryRepository().getListenItems()
        val progressRepository = FakePlaybackProgressRepository().apply {
            savePlaybackProgress(PlaybackProgress(items[0].id, 0, 1_000L, 10L))
            savePlaybackProgress(PlaybackProgress(items[1].id, 0, 2_000L, 20L))
        }
        val playerController = RecordingPlayerController()
        val viewModel = createViewModel(playerController, progressRepository)

        assertEquals(items[1].id, viewModel.state.value.continueItem?.listenItem?.id)
        val item = items[0]
        playerController.play(
            NowPlayingItem(item.id, item.title, item.authorName, item.coverUrl, 1, 90_000L),
            startPositionMs = 15_000L,
            source = null
        )
        testScheduler.advanceUntilIdle()

        assertEquals(item.id, viewModel.state.value.continueItem?.listenItem?.id)
        assertEquals(1, viewModel.state.value.continueItem?.segmentIndex)
        viewModel.playOrPause(item)
        assertEquals(false, viewModel.state.value.continueItem?.isPlaying)
    }

    private fun createViewModel(
        playerController: PlayerController = RecordingPlayerController(),
        progressRepository: PlaybackProgressRepository = FakePlaybackProgressRepository()
    ): HomeViewModel {
        val recentListeningStore = RecentListeningStore()
        return HomeViewModel(
            libraryRepository = FakeLibraryRepository(),
            playbackProgressRepository = progressRepository,
            playerController = playerController,
            recentListeningStore = recentListeningStore,
            listeningSessionCoordinator = ListeningSessionCoordinator(
                playerController = playerController,
                playbackSourceResolver = FakePlaybackSourceResolver(),
                playbackProgressRepository = progressRepository,
                recentListeningStore = recentListeningStore
            ),
            remoteDataSource = FakeBilibiliRemoteDataSource()
        )
    }

    private class FakePlaybackProgressRepository : PlaybackProgressRepository {
        private val progressByItemId = mutableMapOf<String, PlaybackProgress>()

        override fun getPlaybackProgress(listenItemId: String): PlaybackProgress? {
            return progressByItemId[listenItemId]
        }

        override fun savePlaybackProgress(progress: PlaybackProgress) {
            progressByItemId[progress.listenItemId] = progress
        }
    }

    private class RecordingPlayerController : PlayerController {
        private val mutableState = MutableStateFlow(PlayerUiState())
        private val mutableEvents = MutableSharedFlow<PlayerEvent>(extraBufferCapacity = 1)
        var playCallCount: Int = 0
            private set

        override val state: StateFlow<PlayerUiState> = mutableState
        override val events: Flow<PlayerEvent> = mutableEvents

        override fun play(
            nowPlayingItem: NowPlayingItem,
            startPositionMs: Long,
            source: ResolvedPlaybackSource?
        ) {
            playCallCount += 1
            mutableState.value = PlayerUiState(
                nowPlaying = nowPlayingItem,
                isPlaying = true,
                positionMs = startPositionMs,
                canSeek = true,
                playbackSpeed = mutableState.value.playbackSpeed
            )
        }

        override fun pause() {
            mutableState.value = mutableState.value.copy(isPlaying = false)
        }

        override fun resume() {
            val current = mutableState.value
            if (current.nowPlaying != null) {
                mutableState.value = current.copy(isPlaying = true)
            }
        }

        override fun seekTo(positionMs: Long) {
            mutableState.value = mutableState.value.copy(positionMs = positionMs.coerceAtLeast(0L))
        }

        override fun skipForward() {
            mutableState.value = mutableState.value.copy(positionMs = mutableState.value.positionMs + 30_000L)
        }

        override fun skipBackward() {
            mutableState.value = mutableState.value.copy(positionMs = (mutableState.value.positionMs - 30_000L).coerceAtLeast(0L))
        }

        override fun setPlaybackSpeed(speed: Float) {
            mutableState.value = mutableState.value.copy(playbackSpeed = speed)
        }
    }

    private class FakePlaybackSourceResolver : PlaybackSourceResolver {
        override suspend fun resolve(item: ListenItem, segmentIndex: Int): ResolvedPlaybackSource {
            return ResolvedPlaybackSource(
                url = "https://example.com/audio.m4s",
                durationMs = item.totalDurationMs,
                segmentIndex = segmentIndex,
                segmentTitle = item.title,
                headers = emptyMap()
            )
        }
    }

    private class FakeBilibiliRemoteDataSource : BilibiliRemoteDataSource {
        override suspend fun getVideoDetail(bvid: String?, aid: Long?): BilibiliVideoDetailDto {
            return BilibiliVideoDetailDto(
                aid = aid,
                bvid = bvid,
                title = "测试视频",
                pages = listOf(BilibiliPageDto(cid = 1L, durationSeconds = 60L))
            )
        }

        override suspend fun getPlayUrl(bvid: String?, aid: Long?, cid: Long): BilibiliPlayUrlDto {
            return BilibiliPlayUrlDto()
        }
    }
}
