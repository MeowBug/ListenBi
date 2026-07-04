package app.cat.listen.player

import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.data.remote.BilibiliDashAudioDto
import app.cat.listen.data.remote.BilibiliDashDto
import app.cat.listen.data.remote.BilibiliPageDto
import app.cat.listen.data.remote.BilibiliPlayUrlDto
import app.cat.listen.data.remote.BilibiliRemoteDataSource
import app.cat.listen.data.remote.BilibiliVideoDetailDto
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class BilibiliPlaybackSourceResolverTest {

    @Test
    fun resolve_selectsAudioUrlForRequestedSegment() = runTest {
        val resolver = BilibiliPlaybackSourceResolver.forTesting(
            remoteDataSource = FakePlaybackRemoteDataSource(
                detail = BilibiliVideoDetailDto(
                    aid = 1001L,
                    bvid = "BV1xx411c7mD",
                    title = "长篇小说",
                    pages = listOf(
                        BilibiliPageDto(cid = 11L, page = 1, part = "上", durationSeconds = 60L),
                        BilibiliPageDto(cid = 22L, page = 2, part = "下", durationSeconds = 90L)
                    )
                ),
                playUrl = BilibiliPlayUrlDto(
                    dash = BilibiliDashDto(
                        audio = listOf(
                            BilibiliDashAudioDto(baseUrl = "https://audio.example.com/low.m4s", bandwidth = 64_000),
                            BilibiliDashAudioDto(baseUrl = "https://audio.example.com/high.m4s", bandwidth = 128_000)
                        )
                    )
                )
            ),
            requestHeadersProvider = { mapOf("Referer" to "https://www.bilibili.com") }
        )

        val source = resolver.resolve(
            item = favoriteItem(),
            segmentIndex = 1
        )

        assertEquals("https://audio.example.com/high.m4s", source.url)
        assertEquals(1, source.segmentIndex)
        assertEquals("下", source.segmentTitle)
        assertEquals(90_000L, source.durationMs)
        assertEquals("https://www.bilibili.com/video/BV1xx411c7mD", source.headers["Referer"])
    }

    @Test
    fun resolve_addsCdnPlaybackHeadersWithVideoReferer() = runTest {
        val resolver = BilibiliPlaybackSourceResolver.forTesting(
            remoteDataSource = FakePlaybackRemoteDataSource(
                detail = BilibiliVideoDetailDto(
                    aid = 1001L,
                    bvid = "BV1xx411c7mD",
                    title = "长篇小说",
                    pages = listOf(BilibiliPageDto(cid = 11L, page = 1, part = "上", durationSeconds = 60L))
                ),
                playUrl = BilibiliPlayUrlDto(
                    dash = BilibiliDashDto(
                        audio = listOf(
                            BilibiliDashAudioDto(baseUrl = "https://audio.example.com/high.m4s", bandwidth = 128_000)
                        )
                    )
                )
            ),
            requestHeadersProvider = { mapOf("Cookie" to "SESSDATA=test") }
        )

        val source = resolver.resolve(favoriteItem(), segmentIndex = 0)

        assertEquals("https://www.bilibili.com/video/BV1xx411c7mD", source.headers["Referer"])
        assertEquals("https://www.bilibili.com", source.headers["Origin"])
        assertEquals("bytes=0-", source.headers["Range"])
        assertTrue(source.headers["User-Agent"].orEmpty().contains("Mozilla"))
        assertEquals("SESSDATA=test", source.headers["Cookie"])
    }

    @Test
    fun resolve_throwsWhenNoAudioStreamExists() = runTest {
        val resolver = BilibiliPlaybackSourceResolver.forTesting(
            remoteDataSource = FakePlaybackRemoteDataSource(
                detail = BilibiliVideoDetailDto(
                    aid = 1001L,
                    bvid = "BV1xx411c7mD",
                    title = "长篇小说",
                    pages = listOf(BilibiliPageDto(cid = 11L, page = 1, part = "上", durationSeconds = 60L))
                ),
                playUrl = BilibiliPlayUrlDto(dash = BilibiliDashDto(audio = emptyList()))
            ),
            requestHeadersProvider = { emptyMap() }
        )

        try {
            resolver.resolve(favoriteItem(), segmentIndex = 0)
            fail("Expected PlaybackSourceException")
        } catch (expected: PlaybackSourceException) {
            assertEquals("未找到可播放音频流", expected.message)
        }
    }

    private fun favoriteItem(): FavoriteItem {
        return FavoriteItem(
            id = "BV1xx411c7mD",
            collectionId = "42",
            title = "长篇小说",
            uploaderName = "故事电台",
            coverUrl = "",
            durationMs = 150_000L,
            publishedAtEpochMs = 0L,
            isMultiPart = true,
            partCount = 2,
            bvid = "BV1xx411c7mD",
            aid = 1001L
        )
    }

    private class FakePlaybackRemoteDataSource(
        private val detail: BilibiliVideoDetailDto,
        private val playUrl: BilibiliPlayUrlDto
    ) : BilibiliRemoteDataSource {
        override suspend fun getVideoDetail(bvid: String?, aid: Long?): BilibiliVideoDetailDto = detail

        override suspend fun getPlayUrl(bvid: String?, aid: Long?, cid: Long): BilibiliPlayUrlDto = playUrl
    }
}
