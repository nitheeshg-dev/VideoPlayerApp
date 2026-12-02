package nith.daily.videoplayerapp.data.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import nith.daily.videoplayerapp.data.local.db.FavouriteDao
import nith.daily.videoplayerapp.data.local.db.FavouriteEntity
import nith.daily.videoplayerapp.data.repository.FavoritesRepository

class FavoritesRepositoryImpl(private val dao: FavouriteDao) : FavoritesRepository {

    override fun observeFavorites(): Flow<Set<String>> =
        dao.observeAll().map { list -> list.map { it.vodId }.toSet() }

    override fun observeFavoriteEntities(): Flow<List<FavouriteEntity>> = dao.observeAll()

    override suspend fun toggleFavorite(favInfo: FavouriteEntity, isFav: Boolean) {
        if (isFav) {
            dao.delete(favInfo.vodId)
        } else {
            dao.upsert(favInfo)
        }
    }
}
