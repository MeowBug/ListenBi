package app.cat.listen.player

import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.NowPlayingItem
import app.cat.listen.data.model.PlaybackProgress
import app.cat.listen.data.repository.PlaybackProgressRepository

class ListeningSessionCoordinator(
    private val playerController: PlayerController,
    private val playbackProgressRepository: PlaybackProgressRepository,
    private val recentListeningStore: RecentListeningStore
) {
    fun play(listenItem: ListenItem) {
        val progress = playbackProgressRepository.getPlaybackProgress(listenItem.id)
        playerController.play(
            nowPlayingItem = NowPlayingItem(
                listenItemId = listenItem.id,
                title = listenItem.title,
                subtitle = listenItem.authorName,
                coverUrl = listenItem.coverUrl,
                segmentIndex = progress?.segmentIndex ?: 0,
                durationMs = listenItem.totalDurationMs
            ),
            startPositionMs = progress?.positionMs ?: 0L
        )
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
}
