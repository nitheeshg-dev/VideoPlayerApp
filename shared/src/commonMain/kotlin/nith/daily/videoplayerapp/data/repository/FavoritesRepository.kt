package nith.daily.videoplayerapp.data.repository

import kotlinx.coroutines.flow.Flow
import nith.daily.videoplayerapp.data.local.db.FavouriteEntity

interface FavoritesRepository {

    fun observeFavorites(): Flow<Set<String>>

    fun observeFavoriteEntities(): Flow<List<FavouriteEntity>>

    suspend fun toggleFavorite(favInfo: FavouriteEntity, isFav: Boolean)
}