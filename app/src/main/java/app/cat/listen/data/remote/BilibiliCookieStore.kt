package app.cat.listen.data.remote

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.bilibiliDataStore by preferencesDataStore(name = "bilibili_session")

@Singleton
class BilibiliCookieStore @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    suspend fun getCookie(): String {
        return BilibiliCookieNormalizer.normalize(
            context.bilibiliDataStore.data.first()[COOKIE_KEY].orEmpty()
        )
    }

    suspend fun saveCookie(cookie: String) {
        context.bilibiliDataStore.edit { preferences ->
            preferences[COOKIE_KEY] = BilibiliCookieNormalizer.normalize(cookie)
        }
    }

    suspend fun clearCookie() {
        context.bilibiliDataStore.edit { preferences ->
            preferences.remove(COOKIE_KEY)
        }
    }

    private companion object {
        val COOKIE_KEY = stringPreferencesKey("cookie")
    }
}
