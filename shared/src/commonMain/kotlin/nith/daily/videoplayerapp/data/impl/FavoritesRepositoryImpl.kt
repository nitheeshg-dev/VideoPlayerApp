package nith.daily.videoplayerapp.data.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import nith.daily.videoplayerapp.data.local.db.FavouriteDao
import nith.daily.videoplayerapp.data.repository.FavoritesRepository

class FavoritesRepositoryImpl(private val dao: FavouriteDao) : FavoritesRepository {

    override fun observeFavorites(): Flow<Set<String>> =
        flowOf(emptySet())

    override suspend fun toggleFavorite(videoId: String) {
//        if (isFav) dao.delete(videoId) else dao.upsert(FavouriteEntity.toEntity())
    }
}
