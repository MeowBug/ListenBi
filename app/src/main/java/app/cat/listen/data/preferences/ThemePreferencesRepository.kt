package app.cat.listen.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.themePreferencesDataStore by preferencesDataStore(name = "theme_settings")

enum class AppThemeMode(
    val storageValue: String,
    val label: String
) {
    DEFAULT("default", "默认方案"),
    NIGHT("night", "黑夜模式");

    companion object {
        fun fromStorageValue(value: String?): AppThemeMode {
            return entries.firstOrNull { it.storageValue == value } ?: DEFAULT
        }
    }
}

@Singleton
class ThemePreferencesRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    val themeMode: Flow<AppThemeMode> = context.themePreferencesDataStore.data
        .map { preferences -> AppThemeMode.fromStorageValue(preferences[THEME_MODE]) }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.themePreferencesDataStore.edit { preferences ->
            preferences[THEME_MODE] = mode.storageValue
        }
    }

    private companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }
}
