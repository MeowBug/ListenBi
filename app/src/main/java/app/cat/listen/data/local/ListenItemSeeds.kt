package app.cat.listen.data.local

import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.model.ListenSourceType

object ListenItemSeeds {
    val items = listOf(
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
}
