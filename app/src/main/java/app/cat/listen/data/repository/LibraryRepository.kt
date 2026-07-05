package app.cat.listen.data.repository

import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.remote.BilibiliVideoDetailDto

interface LibraryRepository {
    fun getListenItems(): List<ListenItem>

    fun addListenItemFromFavorite(favoriteItem: FavoriteItem): ListenItem

    fun addListenItemFromVideoDetail(videoDetail: BilibiliVideoDetailDto): ListenItem

    fun deleteListenItem(listenItemId: String)
}
