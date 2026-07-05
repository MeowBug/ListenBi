package app.cat.listen.player

import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import app.cat.listen.data.model.NowPlayingItem

object PlaybackMediaItemFactory {
    fun create(
        nowPlayingItem: NowPlayingItem,
        source: ResolvedPlaybackSource
    ): MediaItem {
        val notificationMetadata = notificationMetadataFor(nowPlayingItem, source)
        return MediaItem.Builder()
            .setUri(source.url)
            .setMediaId(notificationMetadata.mediaId)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(notificationMetadata.title)
                    .setArtist(notificationMetadata.subtitle)
                    .setArtworkUri(notificationMetadata.coverUrl.takeIf { it.isNotBlank() }?.let(Uri::parse))
                    .build()
            )
            .build()
    }

    fun notificationMetadataFor(
        nowPlayingItem: NowPlayingItem,
        source: ResolvedPlaybackSource
    ): PlaybackNotificationMetadata {
        return PlaybackNotificationMetadata(
            mediaId = "${nowPlayingItem.listenItemId}:${source.segmentIndex}",
            title = nowPlayingItem.title,
            subtitle = nowPlayingItem.subtitle,
            coverUrl = nowPlayingItem.coverUrl
        )
    }
}

data class PlaybackNotificationMetadata(
    val mediaId: String,
    val title: String,
    val subtitle: String,
    val coverUrl: String
)
