package app.cat.listen.data.local

import app.cat.listen.data.model.PlaybackBookmark
import app.cat.listen.data.model.PlaybackProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class InMemoryPlaybackLocalStoreTest {

    @Test
    fun savePlaybackProgress_canReadBackStoredValue() {
        val store = InMemoryPlaybackLocalStore()
        val progress = PlaybackProgress(
            listenItemId = "listen-1",
            segmentIndex = 1,
            positionMs = 120_000L,
            updatedAtEpochMs = 1_720_000_000_000L
        )

        store.savePlaybackProgress(progress)

        val saved = store.getPlaybackProgress("listen-1")
        assertNotNull(saved)
        assertEquals(120_000L, saved?.positionMs)
    }

    @Test
    fun addBookmark_canReadBackStoredList() {
        val store = InMemoryPlaybackLocalStore()
        val bookmark = PlaybackBookmark(
            id = "bookmark-1",
            listenItemId = "listen-1",
            segmentIndex = 0,
            positionMs = 90_000L,
            note = "开头重点",
            createdAtEpochMs = 1_720_000_100_000L
        )

        store.addBookmark(bookmark)

        val bookmarks = store.getBookmarks("listen-1")
        assertEquals(1, bookmarks.size)
        assertEquals("开头重点", bookmarks.first().note)
    }

    @Test
    fun updateBookmark_replacesExistingBookmark() {
        val store = InMemoryPlaybackLocalStore()
        val bookmark = PlaybackBookmark(
            id = "bookmark-1",
            listenItemId = "listen-1",
            segmentIndex = 0,
            positionMs = 90_000L,
            note = "旧名称",
            createdAtEpochMs = 1_720_000_100_000L
        )
        store.addBookmark(bookmark)

        store.updateBookmark(bookmark.copy(note = "新名称"))

        val bookmarks = store.getBookmarks("listen-1")
        assertEquals(1, bookmarks.size)
        assertEquals("新名称", bookmarks.first().note)
    }

    @Test
    fun deleteBookmark_removesMatchingBookmark() {
        val store = InMemoryPlaybackLocalStore()
        store.addBookmark(
            PlaybackBookmark(
                id = "bookmark-1",
                listenItemId = "listen-1",
                segmentIndex = 0,
                positionMs = 90_000L,
                note = "要删除",
                createdAtEpochMs = 1_720_000_100_000L
            )
        )

        store.deleteBookmark("bookmark-1")

        assertEquals(emptyList<PlaybackBookmark>(), store.getBookmarks("listen-1"))
    }
}
