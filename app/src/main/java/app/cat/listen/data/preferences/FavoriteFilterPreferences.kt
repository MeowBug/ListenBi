package app.cat.listen.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.cat.listen.data.model.FavoriteCollection
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.favoriteFilterDataStore by preferencesDataStore(name = "favorite_filter_settings")

@Singleton
class FavoriteFilterPreferencesRepository @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    val favoriteFilterEnabled: Flow<Boolean> = context.favoriteFilterDataStore.data
        .map { preferences -> preferences[FAVORITE_FILTER_ENABLED] ?: false }

    val selectedFavoriteCollectionIds: Flow<Set<String>> = context.favoriteFilterDataStore.data
        .map { preferences -> preferences[SELECTED_FAVORITE_COLLECTION_IDS] ?: emptySet() }

    suspend fun setFavoriteFilterEnabled(enabled: Boolean) {
        context.favoriteFilterDataStore.edit { preferences ->
            preferences[FAVORITE_FILTER_ENABLED] = enabled
        }
    }

    suspend fun setSelectedFavoriteCollectionIds(ids: Set<String>) {
        context.favoriteFilterDataStore.edit { preferences ->
            preferences[SELECTED_FAVORITE_COLLECTION_IDS] = ids
        }
    }

    private companion object {
        val FAVORITE_FILTER_ENABLED = booleanPreferencesKey("favorite_filter_enabled")
        val SELECTED_FAVORITE_COLLECTION_IDS = stringSetPreferencesKey("selected_favorite_collection_ids")
    }
}

fun applyFavoriteCollectionFilter(
    collections: List<FavoriteCollection>,
    enabled: Boolean,
    selectedIds: Set<String>
): List<FavoriteCollection> {
    if (!enabled) {
        return collections
    }
    return collections.filter { it.id in selectedIds }
}
