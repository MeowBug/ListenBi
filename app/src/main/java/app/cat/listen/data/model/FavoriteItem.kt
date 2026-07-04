package app.cat.listen.data.model

data class FavoriteItem(
    val id: String,
    val collectionId: String,
    val title: String,
    val uploaderName: String,
    val coverUrl: String,
    val durationMs: Long,
    val publishedAtEpochMs: Long,
    val isMultiPart: Boolean,
    val partCount: Int,
    val bvid: String? = null,
    val aid: Long? = null
)
