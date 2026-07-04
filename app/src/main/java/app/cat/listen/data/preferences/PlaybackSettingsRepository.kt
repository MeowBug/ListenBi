package app.cat.listen.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.playbackSettingsDataStore by preferencesDataStore(name = "playback_settings")

@Singleton
class PlaybackSettingsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    val backgroundPlaybackEnabled: Flow<Boolean> = context.playbackSettingsDataStore.data
        .map { preferences -> preferences[BACKGROUND_PLAYBACK_ENABLED] ?: false }

    suspend fun setBackgroundPlaybackEnabled(enabled: Boolean) {
        context.playbackSettingsDataStore.edit { preferences ->
            preferences[BACKGROUND_PLAYBACK_ENABLED] = enabled
        }
    }

    private companion object {
        val BACKGROUND_PLAYBACK_ENABLED = booleanPreferencesKey("background_playback_enabled")
    }
}
