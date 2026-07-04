package app.cat.listen.data.local

import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.ListenSourceType
import app.cat.listen.data.repository.LibraryRepository
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

class RoomLibraryRepository @Inject constructor(
    private val dao: ListenBiDao
) : LibraryRepository {

    override fun getListenItems(): List<ListenItem> = runBlocking {
        seedIfEmpty()
        dao.getListenItems().map { it.toModel() }
    }

    override fun addListenItemFromFavorite(favoriteItem: FavoriteItem): ListenItem = runBlocking {
        dao.getListenItemByFavoriteItemId(favoriteItem.id)?.toModel()?.let { return@runBlocking it }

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
        dao.upsertListenItem(ListenItemEntity.fromModel(created))
        created
    }

    private suspend fun seedIfEmpty() {
        if (dao.getListenItems().isNotEmpty()) return
        ListenItemSeeds.items.forEach { item ->
            dao.upsertListenItem(ListenItemEntity.fromModel(item))
        }
    }
}
