package app.cat.listen.data.local

import app.cat.listen.data.model.ListenSourceType
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomLibraryRepositoryTest {

    @Test
    fun getListenItems_doesNotSeedFakeItemsForRealRoomRepository() {
        val repository = RoomLibraryRepository(FakeListenBiDao())

        val items = repository.getListenItems()

        assertTrue(items.isEmpty())
    }

    private class FakeListenBiDao : ListenBiDao {
        private val listenItems = mutableListOf<ListenItemEntity>()

        override suspend fun getListenItems(): List<ListenItemEntity> = listenItems

        override suspend fun getListenItemByFavoriteItemId(favoriteItemId: String): ListenItemEntity? {
            return listenItems.firstOrNull { it.sourceFavoriteItemId == favoriteItemId }
        }

        override suspend fun upsertListenItem(item: ListenItemEntity) {
            listenItems.removeAll { it.id == item.id }
            listenItems.add(item)
        }

        override suspend fun deleteListenItem(listenItemId: String) {
            listenItems.removeAll { it.id == listenItemId }
        }

        override suspend fun deletePlaybackProgress(listenItemId: String) = Unit

        override suspend fun deleteBookmarksForListenItem(listenItemId: String) = Unit

        override suspend fun getPlaybackProgress(listenItemId: String): PlaybackProgressEntity? = null

        override suspend fun upsertPlaybackProgress(progress: PlaybackProgressEntity) = Unit

        override suspend fun getBookmarks(listenItemId: String): List<PlaybackBookmarkEntity> = emptyList()

        override suspend fun upsertBookmark(bookmark: PlaybackBookmarkEntity) = Unit

        override suspend fun deleteBookmark(bookmarkId: String) = Unit
    }
}
