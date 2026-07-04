package app.cat.listen.ui.favorites

import androidx.lifecycle.ViewModel
import app.cat.listen.data.model.FavoriteCollection
import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.data.repository.FavoritesRepository
import app.cat.listen.data.repository.LibraryRepository
import app.cat.listen.player.ListeningSessionCoordinator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class FavoritesUiState(
    val collections: List<FavoriteCollection> = emptyList(),
    val selectedCollectionId: String? = null,
    val items: List<FavoriteItem> = emptyList(),
    val feedbackMessage: String? = null
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val favoritesRepository: FavoritesRepository,
    private val libraryRepository: LibraryRepository,
    private val listeningSessionCoordinator: ListeningSessionCoordinator
) : ViewModel() {

    private val mutableState = MutableStateFlow(createInitialState())

    val state: StateFlow<FavoritesUiState> = mutableState.asStateFlow()

    fun selectCollection(collectionId: String) {
        mutableState.value = mutableState.value.copy(
            selectedCollectionId = collectionId,
            items = favoritesRepository.getFavoriteItems(collectionId),
            feedbackMessage = null
        )
    }

    fun playFromFavorite(item: FavoriteItem) {
        val created = libraryRepository.addListenItemFromFavorite(item)
        listeningSessionCoordinator.play(created)
        mutableState.value = mutableState.value.copy(
            feedbackMessage = "开始收听：${created.title}"
        )
    }

    private fun createInitialState(): FavoritesUiState {
        val collections = favoritesRepository.getFavoriteCollections()
        val selectedCollectionId = collections.firstOrNull()?.id
        return FavoritesUiState(
            collections = collections,
            selectedCollectionId = selectedCollectionId,
            items = selectedCollectionId?.let(favoritesRepository::getFavoriteItems).orEmpty()
        )
    }
}
