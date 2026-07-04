package app.cat.listen.data.repository

import app.cat.listen.data.model.FavoriteCollection
import app.cat.listen.data.model.FavoriteItem

interface FavoritesRepository {
    fun getFavoriteCollections(): List<FavoriteCollection>

    fun getFavoriteItems(collectionId: String): List<FavoriteItem>
}
