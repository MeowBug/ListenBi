package app.cat.listen.player

import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.PlaybackParameters
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import app.cat.listen.data.model.NowPlayingItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.min

@Singleton
class Media3PlayerController @Inject constructor(
    private val exoPlayer: ExoPlayer,
    private val playbackServiceStarter: PlaybackServiceStarter
) : PlayerController {

    private val mutableState = MutableStateFlow(PlayerUiState())
    private val mutableEvents = MutableSharedFlow<PlayerEvent>(extraBufferCapacity = 1)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var progressJob: Job? = null

    override val state: StateFlow<PlayerUiState> = mutableState.asStateFlow()
    override val events: Flow<PlayerEvent> = mutableEvents.asSharedFlow()

    init {
        exoPlayer.addListener(
            object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    updatePlaybackSnapshot(isPlaying = isPlaying)
                    if (isPlaying) {
                        startProgressUpdates()
                    } else {
                        stopProgressUpdates()
                    }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    mutableState.value = mutableState.value.copy(
                        isBuffering = playbackState == Player.STATE_BUFFERING
                    )
                    if (playbackState == Player.STATE_ENDED) {
                        stopProgressUpdates()
                        updatePlaybackSnapshot(isPlaying = false)
                        mutableEvents.tryEmit(PlayerEvent.PlaybackEnded)
                    }
                }

                override fun onPlayerError(error: PlaybackException) {
                    stopProgressUpdates()
                    mutableState.value = mutableState.value.copy(
                        isPlaying = false,
                        isBuffering = false,
                        hasPlaybackError = true
                    )
                }

                override fun onPositionDiscontinuity(
                    oldPosition: Player.PositionInfo,
                    newPosition: Player.PositionInfo,
                    reason: Int
                ) {
                    mutableState.value = mutableState.value.copy(positionMs = newPosition.positionMs)
                }
            }
        )
    }

    override fun play(
        nowPlayingItem: NowPlayingItem,
        startPositionMs: Long,
        source: ResolvedPlaybackSource?
    ) {
        playbackServiceStarter.start()
        if (source != null) {
            val mediaItem = PlaybackMediaItemFactory.create(nowPlayingItem, source)
            val dataSourceFactory = DefaultHttpDataSource.Factory()
                .setDefaultRequestProperties(source.headers)
            val mediaSource = DefaultMediaSourceFactory(dataSourceFactory)
                .createMediaSource(mediaItem)
            exoPlayer.setMediaSource(mediaSource)
            exoPlayer.prepare()
        }
        exoPlayer.seekTo(startPositionMs.coerceAtLeast(0L))
        exoPlayer.playbackParameters = PlaybackParameters(mutableState.value.playbackSpeed)
        exoPlayer.play()
        mutableState.value = PlayerUiState(
            nowPlaying = nowPlayingItem,
            isPlaying = true,
            positionMs = startPositionMs.coerceAtLeast(0L),
            canSeek = true,
            playbackSpeed = mutableState.value.playbackSpeed,
            isBuffering = exoPlayer.playbackState == Player.STATE_BUFFERING,
            hasPlaybackError = exoPlayer.playerError != null
        )
        startProgressUpdates()
    }

    override fun pause() {
        exoPlayer.pause()
        stopProgressUpdates()
        mutableState.value = mutableState.value.copy(
            isPlaying = false,
            positionMs = currentPosition()
        )
    }

    override fun resume() {
        val current = mutableState.value
        if (current.nowPlaying != null) {
            exoPlayer.play()
            mutableState.value = current.copy(
                isPlaying = true,
                positionMs = currentPosition()
            )
            startProgressUpdates()
        }
    }

    override fun seekTo(positionMs: Long) {
        val current = mutableState.value
        val durationMs = current.nowPlaying?.durationMs ?: return
        val coercedPosition = positionMs.coerceIn(0L, durationMs)
        exoPlayer.seekTo(coercedPosition)
        mutableState.value = current.copy(positionMs = coercedPosition)
    }

    override fun skipForward() {
        val current = mutableState.value
        val durationMs = current.nowPlaying?.durationMs ?: return
        seekTo(min(current.positionMs + SEEK_STEP_MS, durationMs))
    }

    override fun skipBackward() {
        val current = mutableState.value
        seekTo(max(current.positionMs - SEEK_STEP_MS, 0L))
    }

    override fun setPlaybackSpeed(speed: Float) {
        val safeSpeed = speed.coerceIn(MIN_SPEED, MAX_SPEED)
        exoPlayer.playbackParameters = PlaybackParameters(safeSpeed)
        mutableState.value = mutableState.value.copy(playbackSpeed = safeSpeed)
    }

    private fun currentPosition(): Long {
        return exoPlayer.currentPosition.coerceAtLeast(mutableState.value.positionMs)
    }

    private fun updatePlaybackSnapshot(isPlaying: Boolean) {
        mutableState.value = mutableState.value.copy(
            isPlaying = isPlaying,
            positionMs = currentPosition()
        )
    }

    private fun startProgressUpdates() {
        if (progressJob?.isActive == true) return
        progressJob = scope.launch {
            while (true) {
                delay(PROGRESS_UPDATE_INTERVAL_MS)
                val current = mutableState.value
                if (!current.isPlaying || current.nowPlaying == null) {
                    stopProgressUpdates()
                    return@launch
                }
                mutableState.value = current.copy(positionMs = currentPosition())
            }
        }
    }

    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    private companion object {
        const val SEEK_STEP_MS = 30_000L
        const val PROGRESS_UPDATE_INTERVAL_MS = 1_000L
        const val MIN_SPEED = 0.5f
        const val MAX_SPEED = 3f
    }
}
