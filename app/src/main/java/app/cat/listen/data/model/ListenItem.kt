package app.cat.listen.data.model

data class ListenItem(
    val id: String,
    val sourceFavoriteItemId: String,
    val title: String,
    val authorName: String,
    val coverUrl: String,
    val totalDurationMs: Long,
    val segmentCount: Int,
    val sourceType: ListenSourceType,
    val bvid: String? = null,
    val aid: Long? = null
)

enum class ListenSourceType {
    SINGLE_VIDEO,
    MULTI_PART_VIDEO,
    SERIES
}
