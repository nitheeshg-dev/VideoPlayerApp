package nith.daily.videoplayerapp.data.usecase

import kotlinx.coroutines.flow.Flow
import nith.daily.videoplayerapp.data.repository.FavoritesRepository

class ObserveFavoritesUseCase(
    private val favoritesRepository: FavoritesRepository
) {
    operator fun invoke(): Flow<Set<String>> {
        return favoritesRepository.observeFavorites()
    }
}