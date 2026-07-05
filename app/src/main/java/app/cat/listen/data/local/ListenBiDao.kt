package app.cat.listen.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ListenBiDao {
    @Query("SELECT * FROM listen_items ORDER BY title ASC")
    suspend fun getListenItems(): List<ListenItemEntity>

    @Query("SELECT * FROM listen_items WHERE sourceFavoriteItemId = :favoriteItemId LIMIT 1")
    suspend fun getListenItemByFavoriteItemId(favoriteItemId: String): ListenItemEntity?

    @Query("SELECT * FROM listen_items WHERE bvid = :bvid LIMIT 1")
    suspend fun getListenItemByBvid(bvid: String): ListenItemEntity?

    @Query("SELECT * FROM listen_items WHERE aid = :aid LIMIT 1")
    suspend fun getListenItemByAid(aid: Long): ListenItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertListenItem(item: ListenItemEntity)

    @Query("DELETE FROM listen_items WHERE id = :listenItemId")
    suspend fun deleteListenItem(listenItemId: String)

    @Query("DELETE FROM playback_progress WHERE listenItemId = :listenItemId")
    suspend fun deletePlaybackProgress(listenItemId: String)

    @Query("DELETE FROM playback_bookmarks WHERE listenItemId = :listenItemId")
    suspend fun deleteBookmarksForListenItem(listenItemId: String)

    @Query("SELECT * FROM playback_progress WHERE listenItemId = :listenItemId LIMIT 1")
    suspend fun getPlaybackProgress(listenItemId: String): PlaybackProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaybackProgress(progress: PlaybackProgressEntity)

    @Query(
        """
        SELECT * FROM playback_bookmarks
        WHERE listenItemId = :listenItemId
        ORDER BY positionMs ASC, createdAtEpochMs ASC
        """
    )
    suspend fun getBookmarks(listenItemId: String): List<PlaybackBookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: PlaybackBookmarkEntity)

    @Query("DELETE FROM playback_bookmarks WHERE id = :bookmarkId")
    suspend fun deleteBookmark(bookmarkId: String)
}
