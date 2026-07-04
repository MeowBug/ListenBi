package app.cat.listen.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import app.cat.listen.data.model.PlaybackProgress

@Entity(tableName = "playback_progress")
data class PlaybackProgressEntity(
    @PrimaryKey val listenItemId: String,
    val segmentIndex: Int,
    val positionMs: Long,
    val updatedAtEpochMs: Long
) {
    fun toModel(): PlaybackProgress {
        return PlaybackProgress(
            listenItemId = listenItemId,
            segmentIndex = segmentIndex,
            positionMs = positionMs,
            updatedAtEpochMs = updatedAtEpochMs
        )
    }

    companion object {
        fun fromModel(progress: PlaybackProgress): PlaybackProgressEntity {
            return PlaybackProgressEntity(
                listenItemId = progress.listenItemId,
                segmentIndex = progress.segmentIndex,
                positionMs = progress.positionMs,
                updatedAtEpochMs = progress.updatedAtEpochMs
            )
        }
    }
}
