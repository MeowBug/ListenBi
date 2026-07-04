package app.cat.listen.data.local

import app.cat.listen.data.model.PlaybackBookmark
import app.cat.listen.data.model.PlaybackProgress

interface PlaybackLocalStore {
    fun getPlaybackProgress(listenItemId: String): PlaybackProgress?

    fun savePlaybackProgress(progress: PlaybackProgress)

    fun getBookmarks(listenItemId: String): List<PlaybackBookmark>

    fun addBookmark(bookmark: PlaybackBookmark)

    fun updateBookmark(bookmark: PlaybackBookmark)

    fun deleteBookmark(bookmarkId: String)
}
