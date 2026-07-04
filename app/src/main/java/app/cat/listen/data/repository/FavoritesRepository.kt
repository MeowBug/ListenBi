package app.cat.listen.data.repository

import app.cat.listen.data.model.FavoriteCollection
import app.cat.listen.data.model.FavoriteItem

interface FavoritesRepository {
    suspend fun getFavoriteCollections(): List<FavoriteCollection>

    suspend fun getFavoriteItems(
        collectionId: String,
        page: Int = 1,
        pageSize: Int = 20
    ): List<FavoriteItem>
}
