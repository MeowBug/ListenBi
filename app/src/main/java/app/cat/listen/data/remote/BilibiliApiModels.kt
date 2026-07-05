package app.cat.listen.data.remote

import app.cat.listen.data.model.FavoriteCollection
import app.cat.listen.data.model.FavoriteItem
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BilibiliResponse<T>(
    val code: Int = 0,
    val message: String? = null,
    val data: T? = null
)

@Serializable
data class BilibiliNavDto(
    @SerialName("isLogin") val isLogin: Boolean = false,
    val uname: String? = null,
    val mid: Long? = null,
    val face: String? = null,
    @SerialName("wbi_img") val wbiImage: BilibiliWbiImageDto? = null
)

@Serializable
data class BilibiliWbiImageDto(
    @SerialName("img_url") val imgUrl: String? = null,
    @SerialName("sub_url") val subUrl: String? = null
)

@Serializable
data class BilibiliFavoriteFolderListDto(
    val list: List<BilibiliFavoriteFolderDto> = emptyList()
)

@Serializable
data class BilibiliFavoriteFolderDto(
    val id: Long,
    val title: String = "",
    @SerialName("media_count") val mediaCount: Int = 0,
    val cover: String? = null
)

fun BilibiliFavoriteFolderDto.toFavoriteCollection(): FavoriteCollection {
    return FavoriteCollection(
        id = id.toString(),
        title = title.ifBlank { "未命名收藏夹" },
        description = "Bilibili 收藏夹",
        coverUrl = cover.toHttpsUrl(),
        itemCount = mediaCount
    )
}

@Serializable
data class BilibiliFavoriteResourcePageDto(
    val medias: List<BilibiliFavoriteResourceDto> = emptyList()
)

@Serializable
data class BilibiliFavoriteResourceDto(
    val id: Long,
    val bvid: String? = null,
    val title: String = "",
    val cover: String? = null,
    val intro: String? = null,
    val upper: BilibiliUpperDto? = null,
    @SerialName("duration") val durationSeconds: Long? = null,
    @SerialName("pubtime") val pubtimeSeconds: Long? = null,
    @SerialName("page") val pageCount: Int? = null,
    val attr: Int? = null
)

@Serializable
data class BilibiliUpperDto(
    val name: String? = null
)

fun BilibiliFavoriteResourceDto.toFavoriteItem(collectionId: String): FavoriteItem {
    val safeBvid = bvid?.takeIf { it.isNotBlank() }
    val safePartCount = pageCount?.coerceAtLeast(1) ?: 1
    return FavoriteItem(
        id = safeBvid ?: "av$id",
        collectionId = collectionId,
        title = title.ifBlank { "未命名视频" },
        uploaderName = upper?.name?.takeIf { it.isNotBlank() } ?: "未知 UP 主",
        coverUrl = cover.toHttpsUrl(),
        durationMs = (durationSeconds ?: 0L).coerceAtLeast(0L) * 1_000L,
        publishedAtEpochMs = (pubtimeSeconds ?: 0L).coerceAtLeast(0L) * 1_000L,
        isMultiPart = safePartCount > 1,
        partCount = safePartCount,
        bvid = safeBvid,
        aid = id
    )
}

private fun String?.toHttpsUrl(): String {
    val rawUrl = this?.trim().orEmpty()
    return when {
        rawUrl.startsWith("//") -> "https:$rawUrl"
        rawUrl.startsWith("http://") -> "https://${rawUrl.removePrefix("http://")}"
        else -> rawUrl
    }
}

@Serializable
data class BilibiliVideoDetailDto(
    val aid: Long? = null,
    val bvid: String? = null,
    val title: String? = null,
    val pic: String? = null,
    val owner: BilibiliOwnerDto? = null,
    val pages: List<BilibiliPageDto> = emptyList()
)

@Serializable
data class BilibiliOwnerDto(
    val name: String? = null
)

fun BilibiliVideoDetailDto.toListenItemInput(): ListenItemInput {
    val safeBvid = bvid?.takeIf { it.isNotBlank() }
    val safeAid = aid
    val sourceId = safeBvid?.let { "bv-$it" } ?: safeAid?.let { "av-$it" }
        ?: throw BilibiliApiException("视频详情缺少 bvid/aid")
    val safePages = pages.ifEmpty { listOf(BilibiliPageDto(cid = 0L, durationSeconds = 0L)) }
    val totalDurationMs = safePages.sumOf { it.durationSeconds.coerceAtLeast(0L) } * 1_000L
    return ListenItemInput(
        id = "listen-$sourceId",
        sourceFavoriteItemId = "video-$sourceId",
        title = title?.takeIf { it.isNotBlank() } ?: "未命名视频",
        authorName = owner?.name?.takeIf { it.isNotBlank() } ?: "未知 UP 主",
        coverUrl = pic.toHttpsUrl(),
        totalDurationMs = totalDurationMs,
        segmentCount = safePages.size.coerceAtLeast(1),
        bvid = safeBvid,
        aid = safeAid
    )
}

data class ListenItemInput(
    val id: String,
    val sourceFavoriteItemId: String,
    val title: String,
    val authorName: String,
    val coverUrl: String,
    val totalDurationMs: Long,
    val segmentCount: Int,
    val bvid: String?,
    val aid: Long?
)

@Serializable
data class BilibiliPageDto(
    val cid: Long,
    val page: Int = 1,
    val part: String? = null,
    @SerialName("duration") val durationSeconds: Long = 0L
)

@Serializable
data class BilibiliPlayUrlDto(
    val dash: BilibiliDashDto? = null
)

@Serializable
data class BilibiliDashDto(
    val audio: List<BilibiliDashAudioDto> = emptyList()
)

@Serializable
data class BilibiliDashAudioDto(
    @SerialName("baseUrl") val baseUrl: String? = null,
    @SerialName("base_url") val baseUrlFallback: String? = null,
    val bandwidth: Int = 0
) {
    val playableUrl: String?
        get() = baseUrl ?: baseUrlFallback
}
