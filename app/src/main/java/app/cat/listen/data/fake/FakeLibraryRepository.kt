package app.cat.listen.data.fake

import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.ListenSourceType
import app.cat.listen.data.repository.LibraryRepository

class FakeLibraryRepository : LibraryRepository {

    private val listenItems = mutableListOf(
        ListenItem(
            id = "listen-android-architecture",
            sourceFavoriteItemId = "video-android-architecture",
            title = "Android 架构漫谈：从页面到播放器",
            authorName = "移动开发茶话会",
            coverUrl = "https://example.com/items/android-architecture.jpg",
            totalDurationMs = 4_800_000L,
            segmentCount = 3,
            sourceType = ListenSourceType.MULTI_PART_VIDEO
        ),
        ListenItem(
            id = "listen-history-night",
            sourceFavoriteItemId = "video-history-night",
            title = "夜航史记：海上贸易与港口故事",
            authorName = "人文档案馆",
            coverUrl = "https://example.com/items/history-night.jpg",
            totalDurationMs = 5_100_000L,
            segmentCount = 1,
            sourceType = ListenSourceType.SINGLE_VIDEO
        )
    )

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
}
