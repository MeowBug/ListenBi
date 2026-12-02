package app.cat.listen.player

import app.cat.listen.data.model.NowPlayingItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

sealed interface PlayerEvent {
    data object PlaybackEnded : PlayerEvent
}

data class PlayerUiState(
    val nowPlaying: NowPlayingItem? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val canSeek: Boolean = true,
    val playbackSpeed: Float = 1f,
    val isBuffering: Boolean = false,
    val hasPlaybackError: Boolean = false
)

interface PlayerController {
    val state: StateFlow<PlayerUiState>
    val events: Flow<PlayerEvent>

    fun play(
        nowPlayingItem: NowPlayingItem,
        startPositionMs: Long = 0L,
        source: ResolvedPlaybackSource? = null
    )

    fun pause()

    fun resume()

    fun seekTo(positionMs: Long)

    fun skipForward()

    fun skipBackward()

    fun setPlaybackSpeed(speed: Float)
}
