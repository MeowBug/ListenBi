package app.cat.listen.data.preferences

import app.cat.listen.data.model.FavoriteCollection
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteFilterPreferencesTest {

    @Test
    fun applyFavoriteCollectionFilter_returnsAllWhenDisabled() {
        val collections = collections()

        val filtered = applyFavoriteCollectionFilter(
            collections = collections,
            enabled = false,
            selectedIds = setOf("2")
        )

        assertEquals(collections, filtered)
    }

    @Test
    fun applyFavoriteCollectionFilter_returnsSelectedWhenEnabled() {
        val filtered = applyFavoriteCollectionFilter(
            collections = collections(),
            enabled = true,
            selectedIds = setOf("2")
        )

        assertEquals(listOf(collections()[1]), filtered)
    }

    @Test
    fun applyFavoriteCollectionFilter_returnsEmptyWhenEnabledWithoutSelection() {
        val filtered = applyFavoriteCollectionFilter(
            collections = collections(),
            enabled = true,
            selectedIds = emptySet()
        )

        assertEquals(emptyList<FavoriteCollection>(), filtered)
    }

    private fun collections(): List<FavoriteCollection> {
        return listOf(
            FavoriteCollection("1", "收藏夹 A", "Bilibili 收藏夹", "", 1),
            FavoriteCollection("2", "收藏夹 B", "Bilibili 收藏夹", "", 2)
        )
    }
}
