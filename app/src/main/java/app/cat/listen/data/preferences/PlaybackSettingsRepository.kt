package app.cat.listen.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.playbackSettingsDataStore by preferencesDataStore(name = "playback_settings")

interface PlaybackSettingsStore {
    val backgroundPlaybackEnabled: Flow<Boolean>
    val globalPlaybackSpeed: Flow<Float>
    val bookPlaybackSpeeds: Flow<Map<String, Float>>

    suspend fun setBackgroundPlaybackEnabled(enabled: Boolean)

    suspend fun setGlobalPlaybackSpeed(speed: Float)

    suspend fun setBookPlaybackSpeed(listenItemId: String, speed: Float)
}

@Singleton
class PlaybackSettingsRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) : PlaybackSettingsStore {
    override val backgroundPlaybackEnabled: Flow<Boolean> = context.playbackSettingsDataStore.data
        .map { preferences ->
            preferences[BACKGROUND_PLAYBACK_ENABLED] ?: PlaybackSettingsDefaults.BACKGROUND_PLAYBACK_ENABLED
        }

    override val globalPlaybackSpeed: Flow<Float> = context.playbackSettingsDataStore.data
        .map { preferences ->
            PlaybackSpeedPreferences.sanitizePlaybackSpeed(preferences[GLOBAL_PLAYBACK_SPEED] ?: 1f)
        }

    override val bookPlaybackSpeeds: Flow<Map<String, Float>> = context.playbackSettingsDataStore.data
        .map { preferences ->
            PlaybackSpeedPreferences.decodeBookSpeeds(preferences[BOOK_PLAYBACK_SPEEDS].orEmpty())
        }

    override suspend fun setBackgroundPlaybackEnabled(enabled: Boolean) {
        context.playbackSettingsDataStore.edit { preferences ->
            preferences[BACKGROUND_PLAYBACK_ENABLED] = enabled
        }
    }

    override suspend fun setGlobalPlaybackSpeed(speed: Float) {
        context.playbackSettingsDataStore.edit { preferences ->
            preferences[GLOBAL_PLAYBACK_SPEED] = PlaybackSpeedPreferences.sanitizePlaybackSpeed(speed)
        }
    }

    override suspend fun setBookPlaybackSpeed(listenItemId: String, speed: Float) {
        if (listenItemId.isBlank()) return
        context.playbackSettingsDataStore.edit { preferences ->
            val current = PlaybackSpeedPreferences.decodeBookSpeeds(preferences[BOOK_PLAYBACK_SPEEDS].orEmpty())
            val next = current + (listenItemId to PlaybackSpeedPreferences.sanitizePlaybackSpeed(speed))
            preferences[BOOK_PLAYBACK_SPEEDS] = PlaybackSpeedPreferences.encodeBookSpeeds(next)
        }
    }

    private companion object {
        val BACKGROUND_PLAYBACK_ENABLED = booleanPreferencesKey("background_playback_enabled")
        val GLOBAL_PLAYBACK_SPEED = floatPreferencesKey("global_playback_speed")
        val BOOK_PLAYBACK_SPEEDS = stringPreferencesKey("book_playback_speeds")
    }
}

object PlaybackSettingsDefaults {
    const val BACKGROUND_PLAYBACK_ENABLED = true
}

object PlaybackSpeedPreferences {
    private const val MIN_SPEED = 0.5f
    private const val MAX_SPEED = 3f

    fun sanitizePlaybackSpeed(speed: Float): Float {
        return (kotlin.math.floor(speed.coerceIn(MIN_SPEED, MAX_SPEED).toDouble() * 10.0 + 0.5) / 10.0).toFloat()
    }

    fun resolvePlaybackSpeed(
        listenItemId: String?,
        globalSpeed: Float,
        bookSpeeds: Map<String, Float>
    ): Float {
        return sanitizePlaybackSpeed(
            listenItemId?.let { bookSpeeds[it] } ?: globalSpeed
        )
    }

    fun encodeBookSpeeds(speeds: Map<String, Float>): String {
        return speeds.entries
            .sortedBy { it.key }
            .joinToString(separator = "|") { (id, speed) ->
                "${id.escape()}=${sanitizePlaybackSpeed(speed)}"
            }
    }

    fun decodeBookSpeeds(raw: String): Map<String, Float> {
        if (raw.isBlank()) return emptyMap()
        return raw.split("|")
            .mapNotNull { entry ->
                val id = entry.substringBefore("=", missingDelimiterValue = "").unescape()
                val speed = entry.substringAfter("=", missingDelimiterValue = "").toFloatOrNull()
                if (id.isBlank() || speed == null) {
                    null
                } else {
                    id to sanitizePlaybackSpeed(speed)
                }
            }
            .toMap()
    }

    private fun String.escape(): String {
        return replace("%", "%25").replace("|", "%7C").replace("=", "%3D")
    }

    private fun String.unescape(): String {
        return replace("%3D", "=").replace("%7C", "|").replace("%25", "%")
    }
}
