package app.cat.listen.data.fake

import app.cat.listen.data.local.ListenItemSeeds
import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.ListenSourceType
import app.cat.listen.data.repository.LibraryRepository
import javax.inject.Inject

class FakeLibraryRepository @Inject constructor() : LibraryRepository {

    private val listenItems = ListenItemSeeds.items.toMutableList()

    override fun getListenItems(): List<ListenItem> = listenItems.toList()

    override fun addListenItemFromFavorite(favoriteItem: FavoriteItem): ListenItem {
        listenItems.firstOrNull { it.sourceFavoriteItemId == favoriteItem.id }?.let {
            return it
        }

        val created = ListenItem(
            id = "listen-${favoriteItem.id}",
            sourceFavoriteItemId = favoriteItem.id,
            title = favoriteItem.title,
            authorName = favoriteItem.uploaderName,
            coverUrl = favoriteItem.coverUrl,
            totalDurationMs = favoriteItem.durationMs,
            segmentCount = favoriteItem.partCount,
            sourceType = if (favoriteItem.isMultiPart) {
                ListenSourceType.MULTI_PART_VIDEO
            } else {
                ListenSourceType.SINGLE_VIDEO
            }
        )
        listenItems.add(created)
        return created
    }

    override fun deleteListenItem(listenItemId: String) {
        listenItems.removeAll { it.id == listenItemId }
    }
}
