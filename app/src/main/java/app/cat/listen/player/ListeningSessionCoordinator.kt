package app.cat.listen.player

import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.NowPlayingItem
import app.cat.listen.data.model.PlaybackProgress
import app.cat.listen.data.repository.PlaybackProgressRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class ListeningSessionCoordinator(
    private val playerController: PlayerController,
    private val playbackSourceResolver: PlaybackSourceResolver,
    private val playbackProgressRepository: PlaybackProgressRepository,
    private val recentListeningStore: RecentListeningStore,
    private val coroutineScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
    private val playerDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate
) {
    private var currentListenItem: ListenItem? = null
    private val eventsJob: Job
    private val stateJob: Job
    private var lastPersistedSnapshot: ProgressSnapshot? = null
    private val sessionMutex = Mutex()

    init {
        eventsJob = coroutineScope.launch {
            playerController.events.collect { event ->
                if (event is PlayerEvent.PlaybackEnded) {
                    playNextSegmentIfAvailable()
                }
            }
        }
        stateJob = coroutineScope.launch {
            playerController.state.collectLatest { state ->
                val nowPlaying = state.nowPlaying
                if (nowPlaying == null) {
                    return@collectLatest
                }
                if (!state.isPlaying) {
                    persistProgress(force = true)
                    return@collectLatest
                }
                while (true) {
                    delay(PROGRESS_PERSIST_INTERVAL_MS)
                    persistProgress(force = false)
                }
            }
        }
    }

    fun close() {
        eventsJob.cancel()
        stateJob.cancel()
    }

    suspend fun play(listenItem: ListenItem) {
        sessionMutex.withLock {
            val currentPlayerState = playerController.state.value
            val currentNowPlaying = currentPlayerState.nowPlaying
            currentListenItem = listenItem
            if (currentNowPlaying?.listenItemId == listenItem.id) {
                if (!currentPlayerState.isPlaying) {
                    withContext(playerDispatcher) {
                        playerController.resume()
                    }
                    persistCurrentProgress()
                }
                return@withLock
            }
            if (currentNowPlaying != null) {
                currentPlaybackProgress()?.let(::saveProgress)
            }

            val progress = playbackProgressRepository.getPlaybackProgress(listenItem.id)
            val source = playbackSourceResolver.resolve(
                item = listenItem,
                segmentIndex = progress?.segmentIndex ?: 0
            )
            withContext(playerDispatcher) {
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
            }
        }
    }

    fun togglePlayback() {
        val state = playerController.state.value
        if (state.nowPlaying == null) return
        if (state.isPlaying) {
            playerController.pause()
        } else {
            playerController.resume()
        }
        persistCurrentProgress()
    }

    fun persistCurrentProgress() {
        persistProgress(force = true)
    }

    suspend fun playSegment(listenItem: ListenItem, segmentIndex: Int, startPositionMs: Long = 0L) {
        sessionMutex.withLock {
            currentListenItem = listenItem
            val source = playbackSourceResolver.resolve(
                item = listenItem,
                segmentIndex = segmentIndex
            )
            withContext(playerDispatcher) {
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
            }
            saveProgress(
                PlaybackProgress(
                    listenItemId = listenItem.id,
                    segmentIndex = source.segmentIndex,
                    positionMs = startPositionMs.coerceAtLeast(0L),
                    updatedAtEpochMs = System.currentTimeMillis()
                )
            )
        }
    }

    private suspend fun playNextSegmentIfAvailable() {
        val listenItem = currentListenItem ?: return
        val nowPlaying = playerController.state.value.nowPlaying ?: return
        val nextSegmentIndex = nowPlaying.segmentIndex + 1
        if (nextSegmentIndex >= listenItem.segmentCount) {
            persistCurrentProgress()
            return
        }
        playSegment(
            listenItem = listenItem,
            segmentIndex = nextSegmentIndex,
            startPositionMs = 0L
        )
    }

    private fun persistProgress(force: Boolean) {
        val progress = currentPlaybackProgress() ?: return
        val snapshot = progress.toSnapshot()
        if (!force && snapshot == lastPersistedSnapshot) return
        saveProgress(progress)
    }

    private fun saveProgress(progress: PlaybackProgress) {
        playbackProgressRepository.savePlaybackProgress(progress)
        lastPersistedSnapshot = progress.toSnapshot()
        recentListeningStore.markPlayed(progress.listenItemId)
    }

    private fun currentPlaybackProgress(): PlaybackProgress? {
        val playerState = playerController.state.value
        val nowPlaying = playerState.nowPlaying ?: return null
        return PlaybackProgress(
            listenItemId = nowPlaying.listenItemId,
            segmentIndex = nowPlaying.segmentIndex,
            positionMs = playerState.positionMs,
            updatedAtEpochMs = System.currentTimeMillis()
        )
    }

    private fun PlaybackProgress.toSnapshot(): ProgressSnapshot {
        return ProgressSnapshot(
            listenItemId = listenItemId,
            segmentIndex = segmentIndex,
            positionMs = positionMs
        )
    }

    private data class ProgressSnapshot(
        val listenItemId: String,
        val segmentIndex: Int,
        val positionMs: Long
    )

    private companion object {
        const val PROGRESS_PERSIST_INTERVAL_MS = 1_000L
    }
}
