package app.cat.listen.data.repository

import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.data.model.ListenItem

interface LibraryRepository {
    fun getListenItems(): List<ListenItem>

    fun addListenItemFromFavorite(favoriteItem: FavoriteItem): ListenItem

    fun deleteListenItem(listenItemId: String)
}
