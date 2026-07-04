package app.cat.listen.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import app.cat.listen.data.model.PlaybackBookmark

@Entity(tableName = "playback_bookmarks")
data class PlaybackBookmarkEntity(
    @PrimaryKey val id: String,
    val listenItemId: String,
    val segmentIndex: Int,
    val positionMs: Long,
    val note: String,
    val createdAtEpochMs: Long
) {
    fun toModel(): PlaybackBookmark {
        return PlaybackBookmark(
            id = id,
            listenItemId = listenItemId,
            segmentIndex = segmentIndex,
            positionMs = positionMs,
            note = note,
            createdAtEpochMs = createdAtEpochMs
        )
    }

    companion object {
        fun fromModel(bookmark: PlaybackBookmark): PlaybackBookmarkEntity {
            return PlaybackBookmarkEntity(
                id = bookmark.id,
                listenItemId = bookmark.listenItemId,
                segmentIndex = bookmark.segmentIndex,
                positionMs = bookmark.positionMs,
                note = bookmark.note,
                createdAtEpochMs = bookmark.createdAtEpochMs
            )
        }
    }
}
