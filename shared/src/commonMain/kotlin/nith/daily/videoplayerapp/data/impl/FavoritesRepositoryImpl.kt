package nith.daily.videoplayerapp.data.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import nith.daily.videoplayerapp.data.repository.FavoritesRepository

class FavoritesRepositoryImpl : FavoritesRepository {

    override fun observeFavorites(): Flow<Set<String>> =
        flowOf(emptySet())

    override suspend fun toggleFavorite(videoId: String) {
        // no-op
    }

    override suspend fun addFavorite(videoId: String) {
        //
    }

    override suspend fun removeFavorite(videoId: String) {
        //
    }
}