package app.cat.listen.data.model

data class PlaybackProgress(
    val listenItemId: String,
    val segmentIndex: Int,
    val positionMs: Long,
    val updatedAtEpochMs: Long
)
