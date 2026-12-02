package app.cat.listen.data.fake

import app.cat.listen.data.model.FavoriteCollection
import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.data.repository.FavoritesRepository
import javax.inject.Inject

class FakeFavoritesRepository @Inject constructor() : FavoritesRepository {

    private val collections = listOf(
        FavoriteCollection(
            id = "fav-tech-talks",
            title = "技术长谈",
            description = "适合通勤时收听的技术与产品访谈。",
            coverUrl = "https://example.com/favorites/tech-talks.jpg",
            itemCount = 2
        ),
        FavoriteCollection(
            id = "fav-stories",
            title = "故事与人文",
            description = "偏长时长的人文、历史与故事类内容。",
            coverUrl = "https://example.com/favorites/stories.jpg",
            itemCount = 2
        )
    )

    private val itemsByCollectionId = mapOf(
        "fav-tech-talks" to listOf(
            FavoriteItem(
                id = "video-android-architecture",
                collectionId = "fav-tech-talks",
                title = "Android 架构漫谈：从页面到播放器",
                uploaderName = "移动开发茶话会",
                coverUrl = "https://example.com/items/android-architecture.jpg",
                durationMs = 4_800_000L,
                publishedAtEpochMs = 1_720_000_000_000L,
                isMultiPart = true,
                partCount = 3
            ),
            FavoriteItem(
                id = "video-compose-state",
                collectionId = "fav-tech-talks",
                title = "Compose 状态管理复盘",
                uploaderName = "Kotlin 夜读",
                coverUrl = "https://example.com/items/compose-state.jpg",
                durationMs = 3_300_000L,
                publishedAtEpochMs = 1_719_700_000_000L,
                isMultiPart = false,
                partCount = 1
            )
        ),
        "fav-stories" to listOf(
            FavoriteItem(
                id = "video-history-night",
                collectionId = "fav-stories",
                title = "夜航史记：海上贸易与港口故事",
                uploaderName = "人文档案馆",
                coverUrl = "https://example.com/items/history-night.jpg",
                durationMs = 5_100_000L,
                publishedAtEpochMs = 1_719_300_000_000L,
                isMultiPart = false,
                partCount = 1
            ),
            FavoriteItem(
                id = "video-fiction-series",
                collectionId = "fav-stories",
                title = "架空长篇广播剧合辑",
                uploaderName = "深夜故事电台",
                coverUrl = "https://example.com/items/fiction-series.jpg",
                durationMs = 7_200_000L,
                publishedAtEpochMs = 1_718_800_000_000L,
                isMultiPart = true,
                partCount = 5
            )
        )
    )

    override suspend fun getFavoriteCollections(): List<FavoriteCollection> = collections

    override suspend fun getFavoriteItems(
        collectionId: String,
        page: Int,
        pageSize: Int
    ): List<FavoriteItem> {
        return itemsByCollectionId[collectionId].orEmpty()
    }
}
