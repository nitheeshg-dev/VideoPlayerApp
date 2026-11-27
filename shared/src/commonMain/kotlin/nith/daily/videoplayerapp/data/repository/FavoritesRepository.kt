package nith.daily.videoplayerapp.data.repository

import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {

    fun observeFavorites(): Flow<Set<String>>

    suspend fun toggleFavorite(videoId: String, isFav: Boolean)
}