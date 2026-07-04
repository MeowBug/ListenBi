package app.cat.listen.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.ListenSourceType

@Entity(tableName = "listen_items")
data class ListenItemEntity(
    @PrimaryKey val id: String,
    val sourceFavoriteItemId: String,
    val title: String,
    val authorName: String,
    val coverUrl: String,
    val totalDurationMs: Long,
    val segmentCount: Int,
    val sourceType: ListenSourceType,
    val bvid: String?,
    val aid: Long?
) {
    fun toModel(): ListenItem {
        return ListenItem(
            id = id,
            sourceFavoriteItemId = sourceFavoriteItemId,
            title = title,
            authorName = authorName,
            coverUrl = coverUrl,
            totalDurationMs = totalDurationMs,
            segmentCount = segmentCount,
            sourceType = sourceType,
            bvid = bvid,
            aid = aid
        )
    }

    companion object {
        fun fromModel(item: ListenItem): ListenItemEntity {
            return ListenItemEntity(
                id = item.id,
                sourceFavoriteItemId = item.sourceFavoriteItemId,
                title = item.title,
                authorName = item.authorName,
                coverUrl = item.coverUrl,
                totalDurationMs = item.totalDurationMs,
                segmentCount = item.segmentCount,
                sourceType = item.sourceType,
                bvid = item.bvid,
                aid = item.aid
            )
        }
    }
}
