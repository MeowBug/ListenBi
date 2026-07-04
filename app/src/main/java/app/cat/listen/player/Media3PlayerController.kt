package app.cat.listen.player

import androidx.media3.exoplayer.ExoPlayer
import app.cat.listen.data.model.NowPlayingItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.min

@Singleton
class Media3PlayerController @Inject constructor(
    private val exoPlayer: ExoPlayer
) : PlayerController {

    private val mutableState = MutableStateFlow(PlayerUiState())

    override val state: StateFlow<PlayerUiState> = mutableState.asStateFlow()

    override fun play(nowPlayingItem: NowPlayingItem, startPositionMs: Long) {
        exoPlayer.seekTo(startPositionMs.coerceAtLeast(0L))
        mutableState.value = PlayerUiState(
            nowPlaying = nowPlayingItem,
            isPlaying = true,
            positionMs = startPositionMs.coerceAtLeast(0L),
            canSeek = true
        )
    }

    override fun pause() {
        exoPlayer.pause()
        mutableState.value = mutableState.value.copy(
            isPlaying = false,
            positionMs = currentPosition()
        )
    }

    override fun resume() {
        val current = mutableState.value
        if (current.nowPlaying != null) {
            mutableState.value = current.copy(
                isPlaying = true,
                positionMs = currentPosition()
            )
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

    private fun currentPosition(): Long {
        return exoPlayer.currentPosition.coerceAtLeast(mutableState.value.positionMs)
    }

    private companion object {
        const val SEEK_STEP_MS = 30_000L
    }
}
