package app.cat.listen.player

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaybackServiceStarter @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    fun start() {
        val intent = Intent(context, ListenBiPlaybackService::class.java)
        runCatching {
            ContextCompat.startForegroundService(context, intent)
        }.onFailure { throwable ->
            Log.w(TAG, "Failed to start playback service", throwable)
        }
    }

    private companion object {
        const val TAG = "PlaybackServiceStarter"
    }
}
