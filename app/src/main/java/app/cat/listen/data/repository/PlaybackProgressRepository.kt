package app.cat.listen.data.repository

import app.cat.listen.data.model.PlaybackProgress

interface PlaybackProgressRepository {
    fun getPlaybackProgress(listenItemId: String): PlaybackProgress?

    fun savePlaybackProgress(progress: PlaybackProgress)
}
