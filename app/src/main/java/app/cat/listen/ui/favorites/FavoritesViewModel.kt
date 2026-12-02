package app.cat.listen.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cat.listen.data.remote.BilibiliLoginRequiredException
import app.cat.listen.data.model.FavoriteCollection
import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.data.preferences.FavoriteFilterPreferencesRepository
import app.cat.listen.data.preferences.applyFavoriteCollectionFilter
import app.cat.listen.data.repository.FavoritesRepository
import app.cat.listen.data.repository.LibraryRepository
import app.cat.listen.player.ListeningSessionCoordinator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import javax.inject.Inject

data class FavoritesUiState(
    val collections: List<FavoriteCollection> = emptyList(),
    val selectedCollectionId: String? = null,
    val selectedCollectionTitle: String? = null,
    val items: List<FavoriteItem> = emptyList(),
    val feedbackMessage: String? = null,
    val isLoadingCollections: Boolean = false,
    val isLoadingItems: Boolean = false,
    val isResolvingPlayback: Boolean = false,
    val errorMessage: String? = null,
    val isLoginRequired: Boolean = false
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val favoritesRepository: FavoritesRepository,
    private val libraryRepository: LibraryRepository,
    private val listeningSessionCoordinator: ListeningSessionCoordinator,
    private val favoriteFilterPreferencesRepository: FavoriteFilterPreferencesRepository
) : ViewModel() {

    private val mutableState = MutableStateFlow(FavoritesUiState(isLoadingCollections = true))

    private val mutablePlaybackStarted = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val playbackStarted = mutablePlaybackStarted.asSharedFlow()
    private var failedPlaybackItem: FavoriteItem? = null

    val state: StateFlow<FavoritesUiState> = mutableState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                favoriteFilterPreferencesRepository.favoriteFilterEnabled,
                favoriteFilterPreferencesRepository.selectedFavoriteCollectionIds
            ) { enabled, selectedIds -> enabled to selectedIds }
                .collect {
                    loadCollections()
                }
        }
    }

    fun refreshVisibleCollection() {
        val current = mutableState.value
        val item = failedPlaybackItem
        when {
            item != null -> playFromFavorite(item)
            current.selectedCollectionId != null -> loadItems(current.selectedCollectionId)
            else -> loadCollections()
        }
    }

    fun loadCollections() {
        failedPlaybackItem = null
        viewModelScope.launch {
            mutableState.value = mutableState.value.copy(
                isLoadingCollections = true,
                errorMessage = null,
                isLoginRequired = false
            )
            runCatching {
                val collections = favoritesRepository.getFavoriteCollections()
                val enabled = favoriteFilterPreferencesRepository.favoriteFilterEnabled.valueOnce()
                val selectedIds = favoriteFilterPreferencesRepository.selectedFavoriteCollectionIds.valueOnce()
                applyFavoriteCollectionFilter(collections, enabled, selectedIds)
            }.onSuccess { collections ->
                mutableState.value = mutableState.value.copy(
                    collections = collections,
                    selectedCollectionId = null,
                    selectedCollectionTitle = null,
                    items = emptyList(),
                    isLoadingCollections = false,
                    isLoadingItems = false
                )
            }.onFailure { throwable ->
                mutableState.value = mutableState.value.copy(
                    isLoadingCollections = false,
                    errorMessage = throwable.userMessage(),
                    isLoginRequired = throwable is BilibiliLoginRequiredException
                )
            }
        }
    }

    fun selectCollection(collectionId: String) {
        failedPlaybackItem = null
        val title = mutableState.value.collections.firstOrNull { it.id == collectionId }?.title
        mutableState.value = mutableState.value.copy(
            selectedCollectionId = collectionId,
            selectedCollectionTitle = title,
            items = emptyList(),
            feedbackMessage = null,
            errorMessage = null
        )
        loadItems(collectionId)
    }

    fun returnToCollections() {
        failedPlaybackItem = null
        mutableState.value = mutableState.value.copy(
            selectedCollectionId = null,
            selectedCollectionTitle = null,
            items = emptyList(),
            feedbackMessage = null,
            errorMessage = null,
            isLoadingItems = false
        )
    }

    fun playFromFavorite(item: FavoriteItem) {
        val current = mutableState.value
        if (current.isResolvingPlayback) return
        val origin = current.selectedCollectionId
        failedPlaybackItem = null
        viewModelScope.launch {
            mutableState.value = mutableState.value.copy(
                isResolvingPlayback = true,
                feedbackMessage = null,
                errorMessage = null
            )
            runCatching {
                val created = libraryRepository.addListenItemFromFavorite(item)
                listeningSessionCoordinator.play(created)
                created
            }.onSuccess { created ->
                mutableState.value = mutableState.value.copy(isResolvingPlayback = false)
                if (mutableState.value.selectedCollectionId == origin) {
                    mutableState.value = mutableState.value.copy(feedbackMessage = "开始收听：${created.title}")
                    mutablePlaybackStarted.tryEmit(Unit)
                }
            }.onFailure { throwable ->
                mutableState.value = mutableState.value.copy(isResolvingPlayback = false)
                if (mutableState.value.selectedCollectionId == origin) {
                    failedPlaybackItem = item
                    mutableState.value = mutableState.value.copy(
                        errorMessage = throwable.userMessage(),
                        isLoginRequired = throwable is BilibiliLoginRequiredException
                    )
                }
            }
        }
    }

    private fun loadItems(collectionId: String) {
        viewModelScope.launch {
            mutableState.value = mutableState.value.copy(
                isLoadingItems = true,
                feedbackMessage = null,
                errorMessage = null,
                isLoginRequired = false
            )
            runCatching {
                favoritesRepository.getFavoriteItems(collectionId = collectionId)
            }.onSuccess { items ->
                if (mutableState.value.selectedCollectionId != collectionId) return@onSuccess
                mutableState.value = mutableState.value.copy(
                    items = items,
                    isLoadingItems = false
                )
            }.onFailure { throwable ->
                if (mutableState.value.selectedCollectionId != collectionId) return@onFailure
                mutableState.value = mutableState.value.copy(
                    items = emptyList(),
                    isLoadingItems = false,
                    errorMessage = throwable.userMessage(),
                    isLoginRequired = throwable is BilibiliLoginRequiredException
                )
            }
        }
    }

    private fun Throwable.userMessage(): String {
        return message ?: "操作失败，请稍后重试"
    }

    private suspend fun <T> kotlinx.coroutines.flow.Flow<T>.valueOnce(): T {
        return first()
    }
}
