package app.cat.listen.player

import app.cat.listen.data.model.NowPlayingItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.max
import kotlin.math.min

class FakePlayerController : PlayerController {

    private val mutableState = MutableStateFlow(PlayerUiState())

    override val state: StateFlow<PlayerUiState> = mutableState.asStateFlow()

    override fun play(
        nowPlayingItem: NowPlayingItem,
        startPositionMs: Long,
        source: ResolvedPlaybackSource?
    ) {
        mutableState.value = PlayerUiState(
            nowPlaying = nowPlayingItem,
            isPlaying = true,
            positionMs = startPositionMs.coerceAtLeast(0L),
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
        val current = mutableState.value
        val durationMs = current.nowPlaying?.durationMs ?: return
        mutableState.value = current.copy(
            positionMs = positionMs.coerceIn(0L, durationMs)
        )
    }

    override fun skipForward() {
        val current = mutableState.value
        val durationMs = current.nowPlaying?.durationMs ?: return
        mutableState.value = current.copy(
            positionMs = min(current.positionMs + SEEK_STEP_MS, durationMs)
        )
    }

    override fun skipBackward() {
        val current = mutableState.value
        mutableState.value = current.copy(
            positionMs = max(current.positionMs - SEEK_STEP_MS, 0L)
        )
    }

    override fun setPlaybackSpeed(speed: Float) {
        mutableState.value = mutableState.value.copy(playbackSpeed = speed.coerceIn(MIN_SPEED, MAX_SPEED))
    }

    private companion object {
        const val SEEK_STEP_MS = 30_000L
        const val MIN_SPEED = 0.5f
        const val MAX_SPEED = 3f
    }
}
