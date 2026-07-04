package app.cat.listen.data.model

data class NowPlayingItem(
    val listenItemId: String,
    val title: String,
    val subtitle: String,
    val coverUrl: String,
    val segmentIndex: Int,
    val durationMs: Long
)
