package nith.daily.videoplayerapp.data.usecase

import nith.daily.videoplayerapp.data.repository.FavoritesRepository

class ToggleFavoriteUseCase(
    private val favoritesRepository: FavoritesRepository
) {
    suspend operator fun invoke(videoId: String, isFav: Boolean) {
        favoritesRepository.toggleFavorite(videoId, isFav)
    }
}