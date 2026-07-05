package app.cat.listen.di

import android.content.Context
import androidx.media3.exoplayer.ExoPlayer
import androidx.room.Room
import app.cat.listen.data.local.ListenBiDao
import app.cat.listen.data.local.ListenBiDatabase
import app.cat.listen.data.local.LocalBookmarkRepository
import app.cat.listen.data.local.LocalPlaybackProgressRepository
import app.cat.listen.data.local.PlaybackLocalStore
import app.cat.listen.data.preferences.PlaybackSettingsStore
import app.cat.listen.data.local.RoomLibraryRepository
import app.cat.listen.data.local.RoomPlaybackLocalStore
import app.cat.listen.data.remote.BilibiliApiService
import app.cat.listen.data.remote.BilibiliAuthInterceptor
import app.cat.listen.data.remote.BilibiliFavoritesRepository
import app.cat.listen.data.remote.BilibiliNetworkConstants
import app.cat.listen.data.remote.BilibiliPassportApiService
import app.cat.listen.data.remote.BilibiliRemoteDataSource
import app.cat.listen.data.remote.BilibiliWbiKeyProvider
import app.cat.listen.data.remote.DefaultBilibiliWbiKeyProvider
import app.cat.listen.data.remote.RetrofitBilibiliRemoteDataSource
import app.cat.listen.data.repository.BookmarkRepository
import app.cat.listen.data.repository.FavoritesRepository
import app.cat.listen.data.repository.LibraryRepository
import app.cat.listen.data.repository.PlaybackProgressRepository
import app.cat.listen.player.BilibiliPlaybackSourceResolver
import app.cat.listen.player.ListeningSessionCoordinator
import app.cat.listen.player.Media3PlayerController
import app.cat.listen.player.PlaybackSourceResolver
import app.cat.listen.player.PlayerController
import app.cat.listen.player.RecentListeningStore
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindsModule {
    @Binds
    @Singleton
    abstract fun bindFavoritesRepository(repository: BilibiliFavoritesRepository): FavoritesRepository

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
    abstract fun bindPlaybackSettingsStore(
        repository: app.cat.listen.data.preferences.PlaybackSettingsRepository
    ): PlaybackSettingsStore

    @Binds
    @Singleton
    abstract fun bindPlayerController(controller: Media3PlayerController): PlayerController

    @Binds
    @Singleton
    abstract fun bindPlaybackSourceResolver(
        resolver: BilibiliPlaybackSourceResolver
    ): PlaybackSourceResolver

    @Binds
    @Singleton
    abstract fun bindBilibiliRemoteDataSource(
        dataSource: RetrofitBilibiliRemoteDataSource
    ): BilibiliRemoteDataSource

    @Binds
    @Singleton
    abstract fun bindWbiKeyProvider(provider: DefaultBilibiliWbiKeyProvider): BilibiliWbiKeyProvider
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
        )
            .addMigrations(ListenBiDatabase.MIGRATION_1_2)
            .addMigrations(ListenBiDatabase.MIGRATION_2_3)
            .build()
    }

    @Provides
    fun provideListenBiDao(database: ListenBiDatabase): ListenBiDao {
        return database.listenBiDao()
    }

    @Provides
    @Singleton
    fun provideExoPlayer(@ApplicationContext context: Context): ExoPlayer {
        return ExoPlayer.Builder(context)
            .setSeekBackIncrementMs(30_000L)
            .setSeekForwardIncrementMs(30_000L)
            .build()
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
        playbackSourceResolver: PlaybackSourceResolver,
        playbackProgressRepository: PlaybackProgressRepository,
        recentListeningStore: RecentListeningStore
    ): ListeningSessionCoordinator {
        return ListeningSessionCoordinator(
            playerController = playerController,
            playbackSourceResolver = playbackSourceResolver,
            playbackProgressRepository = playbackProgressRepository,
            recentListeningStore = recentListeningStore
        )
    }

    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: BilibiliAuthInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideBilibiliApiService(
        okHttpClient: OkHttpClient,
        json: Json
    ): BilibiliApiService {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(BilibiliNetworkConstants.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(BilibiliApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideBilibiliPassportApiService(
        okHttpClient: OkHttpClient,
        json: Json
    ): BilibiliPassportApiService {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(BilibiliNetworkConstants.PASSPORT_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(BilibiliPassportApiService::class.java)
    }
}
