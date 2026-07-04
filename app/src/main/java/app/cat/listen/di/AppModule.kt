package app.cat.listen.di

import android.content.Context
import androidx.media3.exoplayer.ExoPlayer
import androidx.room.Room
import app.cat.listen.data.fake.FakeFavoritesRepository
import app.cat.listen.data.local.ListenBiDao
import app.cat.listen.data.local.ListenBiDatabase
import app.cat.listen.data.local.LocalBookmarkRepository
import app.cat.listen.data.local.LocalPlaybackProgressRepository
import app.cat.listen.data.local.PlaybackLocalStore
import app.cat.listen.data.local.RoomLibraryRepository
import app.cat.listen.data.local.RoomPlaybackLocalStore
import app.cat.listen.data.repository.BookmarkRepository
import app.cat.listen.data.repository.FavoritesRepository
import app.cat.listen.data.repository.LibraryRepository
import app.cat.listen.data.repository.PlaybackProgressRepository
import app.cat.listen.player.ListeningSessionCoordinator
import app.cat.listen.player.Media3PlayerController
import app.cat.listen.player.PlayerController
import app.cat.listen.player.RecentListeningStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindsModule {
    @Binds
    @Singleton
    abstract fun bindFavoritesRepository(repository: FakeFavoritesRepository): FavoritesRepository

    @Binds
    @Singleton
    abstract fun bindLibraryRepository(repository: RoomLibraryRepository): LibraryRepository

    @Binds
    @Singleton
    abstract fun bindPlaybackLocalStore(store: RoomPlaybackLocalStore): PlaybackLocalStore

    @Binds
    @Singleton
    abstract fun bindPlaybackProgressRepository(
        repository: LocalPlaybackProgressRepository
    ): PlaybackProgressRepository

    @Binds
    @Singleton
    abstract fun bindBookmarkRepository(repository: LocalBookmarkRepository): BookmarkRepository

    @Binds
    @Singleton
    abstract fun bindPlayerController(controller: Media3PlayerController): PlayerController
}

@Module
@InstallIn(SingletonComponent::class)
object AppProvidesModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ListenBiDatabase {
        return Room.databaseBuilder(
            context,
            ListenBiDatabase::class.java,
            "listenbi.db"
        ).build()
    }

    @Provides
    fun provideListenBiDao(database: ListenBiDatabase): ListenBiDao {
        return database.listenBiDao()
    }

    @Provides
    @Singleton
    fun provideExoPlayer(@ApplicationContext context: Context): ExoPlayer {
        return ExoPlayer.Builder(context).build()
    }

    @Provides
    @Singleton
    fun provideRecentListeningStore(): RecentListeningStore {
        return RecentListeningStore()
    }

    @Provides
    @Singleton
    fun provideListeningSessionCoordinator(
        playerController: PlayerController,
        playbackProgressRepository: PlaybackProgressRepository,
        recentListeningStore: RecentListeningStore
    ): ListeningSessionCoordinator {
        return ListeningSessionCoordinator(
            playerController = playerController,
            playbackProgressRepository = playbackProgressRepository,
            recentListeningStore = recentListeningStore
        )
    }
}
