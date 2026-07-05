package app.cat.listen.data.fake

import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.data.local.ListenItemSeeds
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeLibraryRepositoryTest {

    @Test
    fun getListenItems_returnsSeededLibraryItems() {
        val repository = FakeLibraryRepository()

        val items = repository.getListenItems()

        assertEquals(ListenItemSeeds.items, items)
        assertTrue(items.all { it.sourceFavoriteItemId.isNotBlank() })
        assertTrue(items.any { it.coverUrl.isNotBlank() })
    }

    @Test
    fun addListenItemFromFavorite_addsNewLibraryItem() {
        val repository = FakeLibraryRepository()
        val favoriteItem = FavoriteItem(
            id = "video-new-story",
            collectionId = "fav-stories",
            title = "长篇故事会：山海夜航",
            uploaderName = "听书研究所",
            coverUrl = "https://example.com/story-cover.jpg",
            durationMs = 5_400_000L,
            publishedAtEpochMs = 1_720_100_000_000L,
            isMultiPart = false,
            partCount = 1
        )

        val created = repository.addListenItemFromFavorite(favoriteItem)
        val allItems = repository.getListenItems()

        assertNotNull(created)
        assertEquals(favoriteItem.id, created.sourceFavoriteItemId)
        assertEquals(3, allItems.size)
        assertTrue(allItems.any { it.id == created.id })
        assertFalse(allItems.any { it.title.isBlank() })
    }

    @Test
    fun addListenItemFromFavorite_reusesExistingItemForSameFavorite() {
        val repository = FakeLibraryRepository()
        val favoriteItem = FavoriteItem(
            id = "video-new-story",
            collectionId = "fav-stories",
            title = "长篇故事会：山海夜航",
            uploaderName = "听书研究所",
            coverUrl = "https://example.com/story-cover.jpg",
            durationMs = 5_400_000L,
            publishedAtEpochMs = 1_720_100_000_000L,
            isMultiPart = false,
            partCount = 1
        )

        val first = repository.addListenItemFromFavorite(favoriteItem)
        val second = repository.addListenItemFromFavorite(favoriteItem)
        val allItems = repository.getListenItems()

        assertEquals(first, second)
        assertEquals(3, allItems.size)
    }

    @Test
    fun deleteListenItem_removesItemFromLibrary() {
        val repository = FakeLibraryRepository()
        val item = repository.getListenItems().first()

        repository.deleteListenItem(item.id)

        assertFalse(repository.getListenItems().any { it.id == item.id })
    }
}
