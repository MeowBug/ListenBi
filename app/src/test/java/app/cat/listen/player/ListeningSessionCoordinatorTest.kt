package app.cat.listen.player

import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.ListenSourceType
import app.cat.listen.data.model.NowPlayingItem
import app.cat.listen.data.model.PlaybackProgress
import app.cat.listen.data.repository.PlaybackProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ListeningSessionCoordinatorTest {

    @Test
    fun play_reusesCurrentLivePositionWhenSameItemIsAlreadyPlaying() = runTest {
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
            recentListeningStore = RecentListeningStore()
        )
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

        assertEquals(45_000L, playerController.lastStartPositionMs)
    }

    private fun listenItem(): ListenItem {
        return ListenItem(
            id = "listen-1",
            sourceFavoriteItemId = "BV1",
            title = "正在播放",
            authorName = "UP",
            coverUrl = "",
            totalDurationMs = 100_000L,
            segmentCount = 1,
            sourceType = ListenSourceType.SINGLE_VIDEO,
            bvid = "BV1",
            aid = 1L
        )
    }

    private class CapturingPlayerController : PlayerController {
        private val mutableState = MutableStateFlow(PlayerUiState())
        var lastStartPositionMs: Long = -1L

        override val state: StateFlow<PlayerUiState> = mutableState

        fun setState(state: PlayerUiState) {
            mutableState.value = state
        }

        override fun play(
            nowPlayingItem: NowPlayingItem,
            startPositionMs: Long,
            source: ResolvedPlaybackSource?
        ) {
            lastStartPositionMs = startPositionMs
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

    private class FakePlaybackProgressRepository(
        private var progress: PlaybackProgress?
    ) : PlaybackProgressRepository {
        override fun getPlaybackProgress(listenItemId: String): PlaybackProgress? = progress

        override fun savePlaybackProgress(progress: PlaybackProgress) {
            this.progress = progress
        }
    }
}
