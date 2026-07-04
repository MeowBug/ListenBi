package app.cat.listen.ui

import app.cat.listen.data.fake.FakeFavoritesRepository
import app.cat.listen.data.fake.FakeLibraryRepository
import app.cat.listen.data.local.InMemoryPlaybackLocalStore
import app.cat.listen.data.local.LocalBookmarkRepository
import app.cat.listen.data.local.LocalPlaybackProgressRepository
import app.cat.listen.data.repository.BookmarkRepository
import app.cat.listen.data.repository.FavoritesRepository
import app.cat.listen.data.repository.LibraryRepository
import app.cat.listen.data.repository.PlaybackProgressRepository
import app.cat.listen.player.FakePlayerController
import app.cat.listen.player.ListeningSessionCoordinator
import app.cat.listen.player.PlayerController
import app.cat.listen.player.RecentListeningStore

class AppContainer(
    val favoritesRepository: FavoritesRepository,
    val libraryRepository: LibraryRepository,
    val playbackProgressRepository: PlaybackProgressRepository,
    val bookmarkRepository: BookmarkRepository,
    val playerController: PlayerController,
    val recentListeningStore: RecentListeningStore,
    val listeningSessionCoordinator: ListeningSessionCoordinator
) {
    companion object {
        fun create(): AppContainer {
            val playbackLocalStore = InMemoryPlaybackLocalStore()
            val playbackProgressRepository = LocalPlaybackProgressRepository(playbackLocalStore)
            val playerController = FakePlayerController()
            val recentListeningStore = RecentListeningStore()
            return AppContainer(
                favoritesRepository = FakeFavoritesRepository(),
                libraryRepository = FakeLibraryRepository(),
                playbackProgressRepository = playbackProgressRepository,
                bookmarkRepository = LocalBookmarkRepository(playbackLocalStore),
                playerController = playerController,
                recentListeningStore = recentListeningStore,
                listeningSessionCoordinator = ListeningSessionCoordinator(
                    playerController = playerController,
                    playbackProgressRepository = playbackProgressRepository,
                    recentListeningStore = recentListeningStore
                )
            )
        }
    }
}
