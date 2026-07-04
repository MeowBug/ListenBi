package app.cat.listen.player

import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.NowPlayingItem
import app.cat.listen.data.model.PlaybackProgress
import app.cat.listen.data.repository.PlaybackProgressRepository

class ListeningSessionCoordinator(
    private val playerController: PlayerController,
    private val playbackSourceResolver: PlaybackSourceResolver,
    private val playbackProgressRepository: PlaybackProgressRepository,
    private val recentListeningStore: RecentListeningStore
) {
    suspend fun play(listenItem: ListenItem) {
        val currentPlayerState = playerController.state.value
        val currentNowPlaying = currentPlayerState.nowPlaying
        val liveProgress = if (currentNowPlaying?.listenItemId == listenItem.id) {
            PlaybackProgress(
                listenItemId = listenItem.id,
                segmentIndex = currentNowPlaying.segmentIndex,
                positionMs = currentPlayerState.positionMs,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        } else {
            null
        }
        val progress = liveProgress ?: playbackProgressRepository.getPlaybackProgress(listenItem.id)
        val source = playbackSourceResolver.resolve(
            item = listenItem,
            segmentIndex = progress?.segmentIndex ?: 0
        )
        playerController.play(
            nowPlayingItem = NowPlayingItem(
                listenItemId = listenItem.id,
                title = listenItem.title,
                subtitle = listenItem.authorName,
                coverUrl = listenItem.coverUrl,
                segmentIndex = source.segmentIndex,
                durationMs = source.durationMs.takeIf { it > 0L } ?: listenItem.totalDurationMs
            ),
            startPositionMs = progress?.positionMs ?: 0L,
            source = source
        )
        liveProgress?.let(playbackProgressRepository::savePlaybackProgress)
        recentListeningStore.markPlayed(listenItem.id)
    }

    fun persistCurrentProgress() {
        val playerState = playerController.state.value
        val nowPlaying = playerState.nowPlaying ?: return
        playbackProgressRepository.savePlaybackProgress(
            PlaybackProgress(
                listenItemId = nowPlaying.listenItemId,
                segmentIndex = nowPlaying.segmentIndex,
                positionMs = playerState.positionMs,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        )
        recentListeningStore.markPlayed(nowPlaying.listenItemId)
    }

    suspend fun playSegment(listenItem: ListenItem, segmentIndex: Int, startPositionMs: Long = 0L) {
        val source = playbackSourceResolver.resolve(
            item = listenItem,
            segmentIndex = segmentIndex
        )
        playerController.play(
            nowPlayingItem = NowPlayingItem(
                listenItemId = listenItem.id,
                title = listenItem.title,
                subtitle = listenItem.authorName,
                coverUrl = listenItem.coverUrl,
                segmentIndex = source.segmentIndex,
                durationMs = source.durationMs.takeIf { it > 0L } ?: listenItem.totalDurationMs
            ),
            startPositionMs = startPositionMs.coerceAtLeast(0L),
            source = source
        )
        playbackProgressRepository.savePlaybackProgress(
            PlaybackProgress(
                listenItemId = listenItem.id,
                segmentIndex = source.segmentIndex,
                positionMs = startPositionMs.coerceAtLeast(0L),
                updatedAtEpochMs = System.currentTimeMillis()
            )
        )
        recentListeningStore.markPlayed(listenItem.id)
    }
}
