package app.cat.listen.player

import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.ListenSourceType
import app.cat.listen.data.model.NowPlayingItem
import app.cat.listen.data.model.PlaybackProgress
import app.cat.listen.data.repository.PlaybackProgressRepository
import app.cat.listen.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.newSingleThreadContext
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ListeningSessionCoordinatorTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(UnconfinedTestDispatcher())

    @Test
    fun autoPersist_savesEverySecondWhilePlaying_andStopsAfterPause() = runTest {
        val playerController = CapturingPlayerController()
        val progressRepository = FakePlaybackProgressRepository(null)
        val coordinator = ListeningSessionCoordinator(
            playerController = playerController,
            playbackSourceResolver = FakePlaybackSourceResolver(),
            playbackProgressRepository = progressRepository,
            recentListeningStore = RecentListeningStore(),
            coroutineScope = this
        )

        try {
            playerController.setState(playerState(positionMs = 1_000L, isPlaying = true))
            runCurrent()

            advanceTimeBy(1_000L)
            runCurrent()
            assertSavedPositions(progressRepository, 1_000L)

            playerController.setState(playerState(positionMs = 2_000L, isPlaying = true))
            runCurrent()

            advanceTimeBy(1_000L)
            runCurrent()
            assertSavedPositions(progressRepository, 1_000L, 2_000L)

            playerController.setState(playerState(positionMs = 2_500L, isPlaying = false))
            runCurrent()
            assertSavedPositions(progressRepository, 1_000L, 2_000L, 2_500L)

            advanceTimeBy(2_000L)
            runCurrent()
            assertSavedPositions(progressRepository, 1_000L, 2_000L, 2_500L)
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun autoPersist_skipsDuplicatePositionSnapshots() = runTest {
        val playerController = CapturingPlayerController()
        val progressRepository = FakePlaybackProgressRepository(null)
        val coordinator = ListeningSessionCoordinator(
            playerController = playerController,
            playbackSourceResolver = FakePlaybackSourceResolver(),
            playbackProgressRepository = progressRepository,
            recentListeningStore = RecentListeningStore(),
            coroutineScope = this
        )

        try {
            playerController.setState(playerState(positionMs = 1_000L, isPlaying = true))
            runCurrent()

            advanceTimeBy(1_000L)
            runCurrent()
            advanceTimeBy(1_000L)
            runCurrent()

            assertSavedPositions(progressRepository, 1_000L)
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun persistCurrentProgress_forcesSaveEvenWhenPositionMatchesLastAutoPersist() = runTest {
        val playerController = CapturingPlayerController()
        val progressRepository = FakePlaybackProgressRepository(null)
        val coordinator = ListeningSessionCoordinator(
            playerController = playerController,
            playbackSourceResolver = FakePlaybackSourceResolver(),
            playbackProgressRepository = progressRepository,
            recentListeningStore = RecentListeningStore(),
            coroutineScope = this
        )

        try {
            playerController.setState(playerState(positionMs = 3_000L, isPlaying = true))
            runCurrent()

            advanceTimeBy(1_000L)
            runCurrent()

            coordinator.persistCurrentProgress()

            assertSavedPositions(progressRepository, 3_000L, 3_000L)
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun play_sameItemAlreadyPlayingKeepsCurrentPlaybackWithoutRestart() = runTest {
        val playerController = CapturingPlayerController()
        val progressRepository = FakePlaybackProgressRepository(
            PlaybackProgress(
                listenItemId = "listen-1",
                segmentIndex = 0,
                positionMs = 10_000L,
                updatedAtEpochMs = 1L
            )
        )
        val coordinator = ListeningSessionCoordinator(
            playerController = playerController,
            playbackSourceResolver = FakePlaybackSourceResolver(),
            playbackProgressRepository = progressRepository,
            recentListeningStore = RecentListeningStore(),
            coroutineScope = this,
            playerDispatcher = Dispatchers.Unconfined
        )
        try {
            playerController.setState(
                PlayerUiState(
                    nowPlaying = NowPlayingItem(
                        listenItemId = "listen-1",
                        title = "正在播放",
                        subtitle = "UP",
                        coverUrl = "",
                        segmentIndex = 0,
                        durationMs = 100_000L
                    ),
                    isPlaying = true,
                    positionMs = 45_000L
                )
            )

            coordinator.play(listenItem())

            assertEquals(0, playerController.playCallCount)
            assertEquals(45_000L, playerController.state.value.positionMs)
            assertTrue(playerController.state.value.isPlaying)
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun play_doesNotRestartWhenSameItemIsAlreadyPlaying() = runTest {
        val playerController = CapturingPlayerController()
        val coordinator = ListeningSessionCoordinator(
            playerController = playerController,
            playbackSourceResolver = FakePlaybackSourceResolver(),
            playbackProgressRepository = FakePlaybackProgressRepository(null),
            recentListeningStore = RecentListeningStore(),
            coroutineScope = this
        )
        playerController.setState(
            playerState(
                positionMs = 45_000L,
                isPlaying = true
            )
        )

        try {
            coordinator.play(listenItem())

            assertEquals(0, playerController.playCallCount)
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun playbackEnded_advancesToNextSegmentWhenAvailable() = runTest {
        val playerController = CapturingPlayerController()
        val playbackSourceResolver = FakePlaybackSourceResolver()
        val progressRepository = FakePlaybackProgressRepository(null)
        val coordinator = ListeningSessionCoordinator(
            playerController = playerController,
            playbackSourceResolver = playbackSourceResolver,
            playbackProgressRepository = progressRepository,
            recentListeningStore = RecentListeningStore(),
            coroutineScope = this
        )
        val listenItem = listenItem(segmentCount = 2)

        try {
            runCurrent()
            coordinator.playSegment(listenItem, segmentIndex = 0, startPositionMs = 95_000L)

            playerController.emitPlaybackEnded()
            runCurrent()

            assertEquals(1, playerController.lastNowPlayingItem?.segmentIndex)
            assertEquals(0L, playerController.lastStartPositionMs)
            assertEquals(1, playbackSourceResolver.lastSegmentIndex)

            playerController.setState(playerState(positionMs = 4_000L, isPlaying = true, segmentIndex = 1))
            runCurrent()
            advanceTimeBy(1_000L)
            runCurrent()

            assertTrue(progressRepository.savedProgresses.any {
                it.segmentIndex == 1 && it.positionMs == 4_000L
            })
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun playbackEnded_lastSegmentPersistsFinalProgress() = runTest {
        val playerController = CapturingPlayerController()
        val progressRepository = FakePlaybackProgressRepository(null)
        val coordinator = ListeningSessionCoordinator(
            playerController = playerController,
            playbackSourceResolver = FakePlaybackSourceResolver(),
            playbackProgressRepository = progressRepository,
            recentListeningStore = RecentListeningStore(),
            coroutineScope = this
        )

        try {
            playerController.setState(playerState(positionMs = 87_000L, isPlaying = false))
            runCurrent()

            playerController.emitPlaybackEnded()
            advanceUntilIdle()

            assertEquals(87_000L, progressRepository.savedProgresses.last().positionMs)
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun playbackEnded_runsNextSegmentOnPlayerDispatcher() = runTest {
        val playerDispatcher = newSingleThreadContext("player-thread")
        val playerController = CapturingPlayerController(expectedPlayThread = "player-thread")
        val coordinator = ListeningSessionCoordinator(
            playerController = playerController,
            playbackSourceResolver = FakePlaybackSourceResolver(),
            playbackProgressRepository = FakePlaybackProgressRepository(null),
            recentListeningStore = RecentListeningStore(),
            coroutineScope = this,
            playerDispatcher = playerDispatcher
        )

        try {
            coordinator.playSegment(listenItem(segmentCount = 2), segmentIndex = 0)
            playerController.emitPlaybackEnded()
            runCurrent()
            withContext(playerDispatcher) { }
            runCurrent()

            assertEquals(1, playerController.lastNowPlayingItem?.segmentIndex)
            assertTrue(playerController.lastPlayThread?.startsWith("player-thread") == true)
        } finally {
            coordinator.close()
            playerDispatcher.close()
        }
    }

    @Test
    fun play_readsProgressForSelectedBookAfterSwitchingFromAnotherBook() = runTest {
        val firstItem = listenItem()
        val secondItem = firstItem.copy(id = "listen-2", title = "另一本书")
        val progressRepository = FakePlaybackProgressRepository(
            progressByItemId = mapOf(
                secondItem.id to PlaybackProgress(
                    listenItemId = secondItem.id,
                    segmentIndex = 1,
                    positionMs = 7_000L,
                    updatedAtEpochMs = 1L
                )
            )
        )
        val playerController = CapturingPlayerController()
        val coordinator = ListeningSessionCoordinator(
            playerController = playerController,
            playbackSourceResolver = FakePlaybackSourceResolver(),
            playbackProgressRepository = progressRepository,
            recentListeningStore = RecentListeningStore(),
            coroutineScope = this,
            playerDispatcher = Dispatchers.Unconfined
        )

        try {
            playerController.setState(playerState(positionMs = 50_000L, isPlaying = true))
            coordinator.play(firstItem)
            coordinator.play(secondItem)

            assertEquals(secondItem.id, playerController.lastNowPlayingItem?.listenItemId)
            assertEquals(1, playerController.lastNowPlayingItem?.segmentIndex)
            assertEquals(7_000L, playerController.lastStartPositionMs)
            assertTrue(progressRepository.savedProgresses.any {
                it.listenItemId == firstItem.id && it.positionMs == 50_000L
            })
        } finally {
            coordinator.close()
        }
    }

    private fun listenItem(segmentCount: Int = 1): ListenItem {
        return ListenItem(
            id = "listen-1",
            sourceFavoriteItemId = "BV1",
            title = "正在播放",
            authorName = "UP",
            coverUrl = "",
            totalDurationMs = 100_000L,
            segmentCount = segmentCount,
            sourceType = ListenSourceType.SINGLE_VIDEO,
            bvid = "BV1",
            aid = 1L
        )
    }

    private fun playerState(
        positionMs: Long,
        isPlaying: Boolean,
        segmentIndex: Int = 0
    ): PlayerUiState {
        return PlayerUiState(
            nowPlaying = NowPlayingItem(
                listenItemId = "listen-1",
                title = "正在播放",
                subtitle = "UP",
                coverUrl = "",
                segmentIndex = segmentIndex,
                durationMs = 100_000L
            ),
            isPlaying = isPlaying,
            positionMs = positionMs
        )
    }

    private fun assertSavedPositions(
        repository: FakePlaybackProgressRepository,
        vararg positionsMs: Long
    ) {
        assertEquals(positionsMs.toList(), repository.savedProgresses.map { it.positionMs })
    }

    private class CapturingPlayerController(
        private val expectedPlayThread: String? = null
    ) : PlayerController {
        private val mutableState = MutableStateFlow(PlayerUiState())
        private val mutableEvents = Channel<PlayerEvent>(Channel.UNLIMITED)
        var lastStartPositionMs: Long = -1L
        var lastNowPlayingItem: NowPlayingItem? = null
        var playCallCount: Int = 0
        var lastPlayThread: String? = null

        override val state: StateFlow<PlayerUiState> = mutableState
        override val events: Flow<PlayerEvent> = mutableEvents.receiveAsFlow()

        fun setState(state: PlayerUiState) {
            mutableState.value = state
        }

        override fun play(
            nowPlayingItem: NowPlayingItem,
            startPositionMs: Long,
            source: ResolvedPlaybackSource?
        ) {
            if (expectedPlayThread != null) {
                assertTrue(Thread.currentThread().name.startsWith(expectedPlayThread))
            }
            playCallCount += 1
            lastPlayThread = Thread.currentThread().name
            lastStartPositionMs = startPositionMs
            lastNowPlayingItem = nowPlayingItem
            mutableState.value = mutableState.value.copy(
                nowPlaying = nowPlayingItem,
                isPlaying = true,
                positionMs = startPositionMs
            )
        }

        override fun pause() {
            mutableState.value = mutableState.value.copy(isPlaying = false)
        }

        override fun resume() = Unit

        override fun seekTo(positionMs: Long) = Unit

        override fun skipForward() = Unit

        override fun skipBackward() = Unit

        override fun setPlaybackSpeed(speed: Float) {
            mutableState.value = mutableState.value.copy(playbackSpeed = speed)
        }

        fun emitPlaybackEnded() {
            mutableEvents.trySend(PlayerEvent.PlaybackEnded)
        }
    }

    private class FakePlaybackSourceResolver : PlaybackSourceResolver {
        var lastSegmentIndex: Int = -1

        override suspend fun resolve(item: ListenItem, segmentIndex: Int): ResolvedPlaybackSource {
            lastSegmentIndex = segmentIndex
            return ResolvedPlaybackSource(
                url = "https://example.com/audio.m4s",
                durationMs = item.totalDurationMs,
                segmentIndex = segmentIndex,
                segmentTitle = item.title,
                headers = emptyMap()
            )
        }
    }

    private class FakePlaybackProgressRepository(
        private var progress: PlaybackProgress? = null,
        private val progressByItemId: Map<String, PlaybackProgress> = emptyMap()
    ) : PlaybackProgressRepository {
        val savedProgresses = mutableListOf<PlaybackProgress>()

        override fun getPlaybackProgress(listenItemId: String): PlaybackProgress? =
            progressByItemId[listenItemId] ?: progress?.takeIf { it.listenItemId == listenItemId }

        override fun savePlaybackProgress(progress: PlaybackProgress) {
            this.progress = progress
            savedProgresses += progress
        }
    }
}
