package app.cat.listen.data.model

data class PlaybackBookmark(
    val id: String,
    val listenItemId: String,
    val segmentIndex: Int,
    val positionMs: Long,
    val note: String,
    val createdAtEpochMs: Long
)
