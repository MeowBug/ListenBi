package app.cat.listen.data.local

import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.ListenSourceType
import app.cat.listen.data.remote.BilibiliVideoDetailDto
import app.cat.listen.data.remote.toListenItemInput
import app.cat.listen.data.repository.LibraryRepository
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

class RoomLibraryRepository @Inject constructor(
    private val dao: ListenBiDao
) : LibraryRepository {

    override fun getListenItems(): List<ListenItem> = runBlocking {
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
            },
            bvid = favoriteItem.bvid,
            aid = favoriteItem.aid
        )
        dao.upsertListenItem(ListenItemEntity.fromModel(created))
        created
    }

    override fun addListenItemFromVideoDetail(videoDetail: BilibiliVideoDetailDto): ListenItem = runBlocking {
        videoDetail.bvid?.takeIf { it.isNotBlank() }?.let { bvid ->
            dao.getListenItemByBvid(bvid)?.toModel()?.let { return@runBlocking it }
        }
        videoDetail.aid?.let { aid ->
            dao.getListenItemByAid(aid)?.toModel()?.let { return@runBlocking it }
        }

        val input = videoDetail.toListenItemInput()
        val created = ListenItem(
            id = input.id,
            sourceFavoriteItemId = input.sourceFavoriteItemId,
            title = input.title,
            authorName = input.authorName,
            coverUrl = input.coverUrl,
            totalDurationMs = input.totalDurationMs,
            segmentCount = input.segmentCount,
            sourceType = if (input.segmentCount > 1) {
                ListenSourceType.MULTI_PART_VIDEO
            } else {
                ListenSourceType.SINGLE_VIDEO
            },
            bvid = input.bvid,
            aid = input.aid
        )
        dao.upsertListenItem(ListenItemEntity.fromModel(created))
        created
    }

    override fun deleteListenItem(listenItemId: String) = runBlocking {
        dao.deleteBookmarksForListenItem(listenItemId)
        dao.deletePlaybackProgress(listenItemId)
        dao.deleteListenItem(listenItemId)
    }

}
