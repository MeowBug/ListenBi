package app.cat.listen.player

import app.cat.listen.data.model.NowPlayingItem
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackMediaItemFactoryTest {

    @Test
    fun notificationMetadataFor_mapsNowPlayingToMediaNotificationFields() {
        val nowPlayingItem = NowPlayingItem(
            listenItemId = "listen-1",
            title = "长音频标题",
            subtitle = "UP 主",
            coverUrl = "https://example.com/cover.jpg",
            segmentIndex = 1,
            durationMs = 120_000L
        )
        val source = ResolvedPlaybackSource(
            url = "https://example.com/audio.m4s",
            durationMs = 120_000L,
            segmentIndex = 1,
            segmentTitle = "第二 P",
            headers = emptyMap()
        )

        val metadata = PlaybackMediaItemFactory.notificationMetadataFor(nowPlayingItem, source)

        assertEquals("listen-1:1", metadata.mediaId)
        assertEquals("长音频标题", metadata.title)
        assertEquals("UP 主", metadata.subtitle)
        assertEquals("https://example.com/cover.jpg", metadata.coverUrl)
    }
}
