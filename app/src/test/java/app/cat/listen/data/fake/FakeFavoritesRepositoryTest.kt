package app.cat.listen.data.fake

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FakeFavoritesRepositoryTest {

    @Test
    fun getFavoriteCollections_returnsSeededCollections() = runTest {
        val repository = FakeFavoritesRepository()

        val collections = repository.getFavoriteCollections()

        assertEquals(2, collections.size)
        assertEquals("fav-tech-talks", collections.first().id)
        assertTrue(collections.all { it.itemCount > 0 })
    }

    @Test
    fun getFavoriteItems_returnsItemsForRequestedCollection() = runTest {
        val repository = FakeFavoritesRepository()

        val items = repository.getFavoriteItems(collectionId = "fav-tech-talks")

        assertEquals(2, items.size)
        assertTrue(items.all { it.collectionId == "fav-tech-talks" })
        assertTrue(items.any { it.isMultiPart })
    }
}
