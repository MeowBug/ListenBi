package app.cat.listen.data.remote

import app.cat.listen.data.model.FavoriteCollection
import app.cat.listen.data.model.FavoriteItem
import app.cat.listen.data.repository.FavoritesRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BilibiliFavoritesRepository @Inject constructor(
    private val remoteDataSource: RetrofitBilibiliRemoteDataSource
) : FavoritesRepository {
    override suspend fun getFavoriteCollections(): List<FavoriteCollection> {
        return remoteDataSource.getFavoriteCollections().map { it.toFavoriteCollection() }
    }

    override suspend fun getFavoriteItems(
        collectionId: String,
        page: Int,
        pageSize: Int
    ): List<FavoriteItem> {
        return remoteDataSource.getFavoriteItems(collectionId, page, pageSize)
            .map { it.toFavoriteItem(collectionId) }
    }
}
