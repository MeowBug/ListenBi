package app.cat.listen.data.local

import app.cat.listen.data.model.PlaybackBookmark
import app.cat.listen.data.model.PlaybackProgress
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

class RoomPlaybackLocalStore @Inject constructor(
    private val dao: ListenBiDao
) : PlaybackLocalStore {

    override fun getPlaybackProgress(listenItemId: String): PlaybackProgress? = runBlocking {
        dao.getPlaybackProgress(listenItemId)?.toModel()
    }

    override fun savePlaybackProgress(progress: PlaybackProgress) = runBlocking {
        dao.upsertPlaybackProgress(PlaybackProgressEntity.fromModel(progress))
    }

    override fun getBookmarks(listenItemId: String): List<PlaybackBookmark> = runBlocking {
        dao.getBookmarks(listenItemId).map { it.toModel() }
    }

    override fun addBookmark(bookmark: PlaybackBookmark) = runBlocking {
        dao.upsertBookmark(PlaybackBookmarkEntity.fromModel(bookmark))
    }

    override fun updateBookmark(bookmark: PlaybackBookmark) = runBlocking {
        dao.upsertBookmark(PlaybackBookmarkEntity.fromModel(bookmark))
    }

    override fun deleteBookmark(bookmarkId: String) = runBlocking {
        dao.deleteBookmark(bookmarkId)
    }
}
