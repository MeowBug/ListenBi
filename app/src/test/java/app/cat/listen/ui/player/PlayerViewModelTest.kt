package app.cat.listen.ui.player

import app.cat.listen.data.fake.FakeLibraryRepository
import app.cat.listen.data.local.InMemoryPlaybackLocalStore
import app.cat.listen.data.local.LocalBookmarkRepository
import app.cat.listen.data.local.LocalPlaybackProgressRepository
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.NowPlayingItem
import app.cat.listen.data.preferences.PlaybackSettingsStore
import app.cat.listen.player.ListeningSessionCoordinator
import app.cat.listen.player.PlayerController
import app.cat.listen.player.PlayerEvent
import app.cat.listen.player.PlayerUiState
import app.cat.listen.player.PlaybackSourceException
import app.cat.listen.player.PlaybackSourceResolver
import app.cat.listen.player.RecentListeningStore
import app.cat.listen.player.ResolvedPlaybackSource
import app.cat.listen.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PlayerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun addBookmark_refreshesBookmarksState() = runTest {
        val fixture = createFixture()
        val viewModel = fixture.viewModel

        viewModel.addBookmark()

        assertEquals(1, viewModel.state.value.bookmarks.size)
        assertEquals("书签 1", viewModel.state.value.bookmarks.first().note)
    }

    @Test
    fun confirmRenameBookmark_refreshesBookmarksState() = runTest {
        val fixture = createFixture()
        val viewModel = fixture.viewModel

        viewModel.addBookmark()
        val bookmark = viewModel.state.value.bookmarks.first()
        viewModel.startRenameBookmark(bookmark)
        viewModel.updateEditingBookmarkNote("新的书签名")
        viewModel.confirmRenameBookmark()

        assertEquals("新的书签名", viewModel.state.value.bookmarks.first().note)
        assertEquals(null, viewModel.state.value.editingBookmarkId)
        assertEquals("", viewModel.state.value.editingBookmarkNote)
    }

    @Test
    fun deleteBookmark_removesBookmarkFromState() = runTest {
        val fixture = createFixture()
        val viewModel = fixture.viewModel

        viewModel.addBookmark()
        val bookmarkId = viewModel.state.value.bookmarks.first().id
        viewModel.deleteBookmark(bookmarkId)

        assertTrue(viewModel.state.value.bookmarks.isEmpty())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun failedSegmentChangeKeepsCurrentPositionAndNextSelectionClearsError() = runTest {
        val fixture = createFixture(
            object : PlaybackSourceResolver {
                private val delegate = FakePlaybackSourceResolver()

                override suspend fun resolve(item: ListenItem, segmentIndex: Int): ResolvedPlaybackSource {
                    if (segmentIndex == 1) throw PlaybackSourceException("测试音源不可用")
                    return delegate.resolve(item, segmentIndex)
                }
            }
        )
        val viewModel = fixture.viewModel

        viewModel.playSegment(1)
        runCurrent()

        assertNotNull(viewModel.state.value.actionError)
        assertFalse(viewModel.state.value.isChangingSegment)
        assertEquals(0, viewModel.state.value.playerState.nowPlaying?.segmentIndex)
        assertEquals(15_000L, viewModel.state.value.playerState.positionMs)

        viewModel.playSegment(2)
        runCurrent()

        assertNull(viewModel.state.value.actionError)
        assertEquals(2, viewModel.state.value.playerState.nowPlaying?.segmentIndex)
        assertEquals(0L, viewModel.state.value.playerState.positionMs)
    }

    private fun createFixture(
        playbackSourceResolver: PlaybackSourceResolver = FakePlaybackSourceResolver()
    ): PlayerFixture {
        val playbackStore = InMemoryPlaybackLocalStore()
        val progressRepository = LocalPlaybackProgressRepository(playbackStore)
        val bookmarkRepository = LocalBookmarkRepository(playbackStore)
        val playerController = RecordingPlayerController()
        val libraryRepository = FakeLibraryRepository()
        val recentListeningStore = RecentListeningStore()
        val coordinator = ListeningSessionCoordinator(
            playerController = playerController,
            playbackSourceResolver = playbackSourceResolver,
            playbackProgressRepository = progressRepository,
            recentListeningStore = recentListeningStore
        )
        val listenItem = libraryRepository.getListenItems().first()
        playerController.play(
            nowPlayingItem = NowPlayingItem(
                listenItemId = listenItem.id,
                title = listenItem.title,
                subtitle = listenItem.authorName,
                coverUrl = listenItem.coverUrl,
                segmentIndex = 0,
                durationMs = listenItem.totalDurationMs
            ),
            startPositionMs = 15_000L,
            source = null
        )
        return PlayerFixture(
            viewModel = PlayerViewModel(
                playerController = playerController,
                libraryRepository = libraryRepository,
                bookmarkRepository = bookmarkRepository,
                playbackSettingsRepository = createPlaybackSettingsRepository(),
                listeningSessionCoordinator = coordinator
            )
        )
    }

    private fun createPlaybackSettingsRepository(): PlaybackSettingsStore {
        return FakePlaybackSettingsStore()
    }

    private data class PlayerFixture(
        val viewModel: PlayerViewModel
    )

    private class RecordingPlayerController : PlayerController {
        private val mutableState = MutableStateFlow(PlayerUiState())
        private val mutableEvents = MutableSharedFlow<PlayerEvent>(extraBufferCapacity = 1)

        override val state: StateFlow<PlayerUiState> = mutableState
        override val events: Flow<PlayerEvent> = mutableEvents

        override fun play(
            nowPlayingItem: NowPlayingItem,
            startPositionMs: Long,
            source: ResolvedPlaybackSource?
        ) {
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

    private class FakePlaybackSettingsStore : PlaybackSettingsStore {
        private val backgroundPlaybackEnabledState = MutableStateFlow(true)
        private val globalPlaybackSpeedState = MutableStateFlow(1f)
        private val bookPlaybackSpeedsState = MutableStateFlow<Map<String, Float>>(emptyMap())

        override val backgroundPlaybackEnabled: Flow<Boolean> = backgroundPlaybackEnabledState.asStateFlow()
        override val globalPlaybackSpeed: Flow<Float> = globalPlaybackSpeedState.asStateFlow()
        override val bookPlaybackSpeeds: Flow<Map<String, Float>> = bookPlaybackSpeedsState.asStateFlow()

        override suspend fun setBackgroundPlaybackEnabled(enabled: Boolean) {
            backgroundPlaybackEnabledState.value = enabled
        }

        override suspend fun setGlobalPlaybackSpeed(speed: Float) {
            globalPlaybackSpeedState.value = speed
        }

        override suspend fun setBookPlaybackSpeed(listenItemId: String, speed: Float) {
            bookPlaybackSpeedsState.value = bookPlaybackSpeedsState.value + (listenItemId to speed)
        }
    }
}
