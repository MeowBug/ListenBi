package app.cat.listen.player

import app.cat.listen.data.model.ListenItem

data class ResolvedPlaybackSource(
    val url: String,
    val durationMs: Long,
    val segmentIndex: Int,
    val segmentTitle: String,
    val headers: Map<String, String>
)

interface PlaybackSourceResolver {
    suspend fun resolve(item: ListenItem, segmentIndex: Int): ResolvedPlaybackSource
}

class PlaybackSourceException(message: String) : Exception(message)
