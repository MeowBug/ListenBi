package app.cat.listen.data.repository

import app.cat.listen.data.model.PlaybackBookmark

interface BookmarkRepository {
    fun getBookmarks(listenItemId: String): List<PlaybackBookmark>

    fun addBookmark(bookmark: PlaybackBookmark)
}
