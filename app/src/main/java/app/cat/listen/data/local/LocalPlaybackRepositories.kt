package app.cat.listen.data.local

import app.cat.listen.data.model.PlaybackBookmark
import app.cat.listen.data.model.PlaybackProgress
import app.cat.listen.data.repository.BookmarkRepository
import app.cat.listen.data.repository.PlaybackProgressRepository
import javax.inject.Inject

class LocalPlaybackProgressRepository @Inject constructor(
    private val store: PlaybackLocalStore
) : PlaybackProgressRepository {

    override fun getPlaybackProgress(listenItemId: String): PlaybackProgress? {
        return store.getPlaybackProgress(listenItemId)
    }

    override fun savePlaybackProgress(progress: PlaybackProgress) {
        store.savePlaybackProgress(progress)
    }
}

class LocalBookmarkRepository @Inject constructor(
    private val store: PlaybackLocalStore
) : BookmarkRepository {

    override fun getBookmarks(listenItemId: String): List<PlaybackBookmark> {
        return store.getBookmarks(listenItemId)
    }

    override fun addBookmark(bookmark: PlaybackBookmark) {
        store.addBookmark(bookmark)
    }

    override fun updateBookmark(bookmark: PlaybackBookmark) {
        store.updateBookmark(bookmark)
    }

    override fun deleteBookmark(bookmarkId: String) {
        store.deleteBookmark(bookmarkId)
    }
}
