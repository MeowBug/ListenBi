package app.cat.listen.player

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RecentListeningStore {
    private val mutableRecentIds = MutableStateFlow<List<String>>(emptyList())

    val recentIds: StateFlow<List<String>> = mutableRecentIds.asStateFlow()

    fun markPlayed(listenItemId: String) {
        mutableRecentIds.value = (listOf(listenItemId) + mutableRecentIds.value)
            .distinct()
            .take(MAX_RECENT_ITEMS)
    }

    private companion object {
        const val MAX_RECENT_ITEMS = 8
    }
}
