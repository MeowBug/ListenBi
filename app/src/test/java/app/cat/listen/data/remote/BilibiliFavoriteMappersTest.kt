package app.cat.listen.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BilibiliFavoriteMappersTest {

    @Test
    fun favoriteFolderDto_mapsToFavoriteCollection() {
        val dto = BilibiliFavoriteFolderDto(
            id = 42L,
            title = "稍后听",
            mediaCount = 18,
            cover = "//i0.hdslb.com/bfs/cover.jpg"
        )

        val collection = dto.toFavoriteCollection()

        assertEquals("42", collection.id)
        assertEquals("稍后听", collection.title)
        assertEquals("Bilibili 收藏夹", collection.description)
        assertEquals("https://i0.hdslb.com/bfs/cover.jpg", collection.coverUrl)
        assertEquals(18, collection.itemCount)
    }

    @Test
    fun favoriteResourceDto_mapsVideoFieldsAndSourceIds() {
        val dto = BilibiliFavoriteResourceDto(
            id = 1001L,
            bvid = "BV1xx411c7mD",
            title = "长篇小说 第一集",
            cover = "http://i1.hdslb.com/bfs/video.jpg",
            intro = "简介",
            upper = BilibiliUpperDto(name = "故事电台"),
            durationSeconds = 3_661L,
            pubtimeSeconds = 1_700_000_000L,
            pageCount = 3
        )

        val item = dto.toFavoriteItem(collectionId = "42")

        assertEquals("BV1xx411c7mD", item.id)
        assertEquals("42", item.collectionId)
        assertEquals("长篇小说 第一集", item.title)
        assertEquals("故事电台", item.uploaderName)
        assertEquals("https://i1.hdslb.com/bfs/video.jpg", item.coverUrl)
        assertEquals(3_661_000L, item.durationMs)
        assertEquals(1_700_000_000_000L, item.publishedAtEpochMs)
        assertTrue(item.isMultiPart)
        assertEquals(3, item.partCount)
        assertEquals("BV1xx411c7mD", item.bvid)
        assertEquals(1001L, item.aid)
    }

    @Test
    fun favoriteResourceDto_usesSafeDefaultsForMissingFields() {
        val dto = BilibiliFavoriteResourceDto(
            id = 1001L,
            bvid = null,
            title = "",
            cover = null,
            intro = null,
            upper = null,
            durationSeconds = null,
            pubtimeSeconds = null,
            pageCount = null
        )

        val item = dto.toFavoriteItem(collectionId = "42")

        assertEquals("av1001", item.id)
        assertEquals("未命名视频", item.title)
        assertEquals("未知 UP 主", item.uploaderName)
        assertEquals("", item.coverUrl)
        assertEquals(0L, item.durationMs)
        assertEquals(0L, item.publishedAtEpochMs)
        assertFalse(item.isMultiPart)
        assertEquals(1, item.partCount)
        assertEquals(null, item.bvid)
        assertEquals(1001L, item.aid)
    }
}
