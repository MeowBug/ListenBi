package app.cat.listen.data.local

import app.cat.listen.data.remote.BilibiliPageDto
import app.cat.listen.data.remote.BilibiliVideoDetailDto
import app.cat.listen.data.model.ListenSourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomLibraryRepositoryTest {

    @Test
    fun getListenItems_doesNotSeedFakeItemsForRealRoomRepository() {
        val repository = RoomLibraryRepository(FakeListenBiDao())

        val items = repository.getListenItems()

        assertTrue(items.isEmpty())
    }

    @Test
    fun addListenItemFromVideoDetail_createsSinglePartListenItem() {
        val repository = RoomLibraryRepository(FakeListenBiDao())
        val detail = BilibiliVideoDetailDto(
            aid = 170001L,
            bvid = "BV1xx411c7mD",
            title = "测试视频",
            owner = app.cat.listen.data.remote.BilibiliOwnerDto(name = "测试 UP"),
            pic = "http://i0.hdslb.com/bfs/archive/cover.jpg",
            pages = listOf(BilibiliPageDto(cid = 1L, durationSeconds = 120L))
        )

        val created = repository.addListenItemFromVideoDetail(detail)

        assertEquals("listen-bv-BV1xx411c7mD", created.id)
        assertEquals("测试视频", created.title)
        assertEquals("测试 UP", created.authorName)
        assertEquals("https://i0.hdslb.com/bfs/archive/cover.jpg", created.coverUrl)
        assertEquals(120_000L, created.totalDurationMs)
        assertEquals(1, created.segmentCount)
        assertEquals(ListenSourceType.SINGLE_VIDEO, created.sourceType)
    }

    @Test
    fun addListenItemFromVideoDetail_reusesExistingItemForSameVideo() {
        val repository = RoomLibraryRepository(FakeListenBiDao())
        val detail = BilibiliVideoDetailDto(
            aid = 170001L,
            bvid = "BV1xx411c7mD",
            title = "测试视频",
            pages = listOf(BilibiliPageDto(cid = 1L, durationSeconds = 120L))
        )

        val first = repository.addListenItemFromVideoDetail(detail)
        val second = repository.addListenItemFromVideoDetail(detail)

        assertEquals(first, second)
        assertEquals(1, repository.getListenItems().size)
    }

    private class FakeListenBiDao : ListenBiDao {
        private val listenItems = mutableListOf<ListenItemEntity>()

        override suspend fun getListenItems(): List<ListenItemEntity> = listenItems

        override suspend fun getListenItemByFavoriteItemId(favoriteItemId: String): ListenItemEntity? {
            return listenItems.firstOrNull { it.sourceFavoriteItemId == favoriteItemId }
        }

        override suspend fun getListenItemByBvid(bvid: String): ListenItemEntity? {
            return listenItems.firstOrNull { it.bvid == bvid }
        }

        override suspend fun getListenItemByAid(aid: Long): ListenItemEntity? {
            return listenItems.firstOrNull { it.aid == aid }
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
