package app.cat.listen.data.local

import app.cat.listen.data.model.PlaybackBookmark
import app.cat.listen.data.model.PlaybackProgress

class InMemoryPlaybackLocalStore : PlaybackLocalStore {

    private val progressByListenItemId = linkedMapOf<String, PlaybackProgress>()
    private val bookmarksByListenItemId = linkedMapOf<String, MutableList<PlaybackBookmark>>()

    override fun getPlaybackProgress(listenItemId: String): PlaybackProgress? {
        return progressByListenItemId[listenItemId]
    }

    override fun savePlaybackProgress(progress: PlaybackProgress) {
        progressByListenItemId[progress.listenItemId] = progress
    }

    override fun getBookmarks(listenItemId: String): List<PlaybackBookmark> {
        return bookmarksByListenItemId[listenItemId].orEmpty().toList()
    }

    override fun addBookmark(bookmark: PlaybackBookmark) {
        val items = bookmarksByListenItemId.getOrPut(bookmark.listenItemId) { mutableListOf() }
        items.add(bookmark)
    }

    override fun updateBookmark(bookmark: PlaybackBookmark) {
        val items = bookmarksByListenItemId.getOrPut(bookmark.listenItemId) { mutableListOf() }
        val index = items.indexOfFirst { it.id == bookmark.id }
        if (index >= 0) {
            items[index] = bookmark
        } else {
            items.add(bookmark)
        }
    }

    override fun deleteBookmark(bookmarkId: String) {
        bookmarksByListenItemId.values.forEach { items ->
            items.removeAll { it.id == bookmarkId }
        }
    }
}
