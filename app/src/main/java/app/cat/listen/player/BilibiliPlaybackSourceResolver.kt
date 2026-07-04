package app.cat.listen.player

import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.data.model.ListenItem
import app.cat.listen.data.remote.BilibiliRemoteDataSource
import app.cat.listen.data.remote.RetrofitBilibiliRemoteDataSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BilibiliPlaybackSourceResolver(
    private val remoteDataSource: BilibiliRemoteDataSource,
    private val requestHeadersProvider: suspend () -> Map<String, String>
) : PlaybackSourceResolver {

    @Inject
    constructor(
        remoteDataSource: RetrofitBilibiliRemoteDataSource
    ) : this(
        remoteDataSource = remoteDataSource,
        requestHeadersProvider = { remoteDataSource.getPlaybackHeaders() }
    )

    companion object {
        fun forTesting(
            remoteDataSource: BilibiliRemoteDataSource,
            requestHeadersProvider: suspend () -> Map<String, String>
        ): BilibiliPlaybackSourceResolver {
            return BilibiliPlaybackSourceResolver(remoteDataSource, requestHeadersProvider)
        }
    }

    override suspend fun resolve(item: ListenItem, segmentIndex: Int): ResolvedPlaybackSource {
        return resolve(
            bvid = item.bvid,
            aid = item.aid,
            fallbackTitle = item.title,
            segmentIndex = segmentIndex
        )
    }

    suspend fun resolve(item: FavoriteItem, segmentIndex: Int): ResolvedPlaybackSource {
        return resolve(
            bvid = item.bvid,
            aid = item.aid,
            fallbackTitle = item.title,
            segmentIndex = segmentIndex
        )
    }

    private suspend fun resolve(
        bvid: String?,
        aid: Long?,
        fallbackTitle: String,
        segmentIndex: Int
    ): ResolvedPlaybackSource {
        val detail = remoteDataSource.getVideoDetail(bvid = bvid, aid = aid)
        val pages = detail.pages.ifEmpty {
            throw PlaybackSourceException("视频没有可播放分 P")
        }
        val safeSegmentIndex = segmentIndex.coerceIn(0, pages.lastIndex)
        val page = pages[safeSegmentIndex]
        val playUrl = remoteDataSource.getPlayUrl(
            bvid = detail.bvid ?: bvid,
            aid = detail.aid ?: aid,
            cid = page.cid
        )
        val audio = playUrl.dash?.audio
            .orEmpty()
            .filter { !it.playableUrl.isNullOrBlank() }
            .maxByOrNull { it.bandwidth }
            ?: throw PlaybackSourceException("未找到可播放音频流")
        return ResolvedPlaybackSource(
            url = audio.playableUrl.orEmpty(),
            durationMs = page.durationSeconds.coerceAtLeast(0L) * 1_000L,
            segmentIndex = safeSegmentIndex,
            segmentTitle = page.part?.takeIf { it.isNotBlank() } ?: fallbackTitle,
            headers = buildPlaybackHeaders(
                baseHeaders = requestHeadersProvider(),
                bvid = detail.bvid ?: bvid,
                aid = detail.aid ?: aid
            )
        )
    }

    private fun buildPlaybackHeaders(
        baseHeaders: Map<String, String>,
        bvid: String?,
        aid: Long?
    ): Map<String, String> {
        val referer = when {
            !bvid.isNullOrBlank() -> "https://www.bilibili.com/video/$bvid"
            aid != null -> "https://www.bilibili.com/video/av$aid"
            else -> "https://www.bilibili.com/"
        }
        return baseHeaders + mapOf(
            "User-Agent" to (
                baseHeaders["User-Agent"]
                    ?: "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                        "(KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"
                ),
            "Referer" to referer,
            "Origin" to "https://www.bilibili.com",
            "Accept" to "*/*",
            "Accept-Encoding" to "identity",
            "Connection" to "keep-alive",
            "Range" to "bytes=0-"
        )
    }
}
