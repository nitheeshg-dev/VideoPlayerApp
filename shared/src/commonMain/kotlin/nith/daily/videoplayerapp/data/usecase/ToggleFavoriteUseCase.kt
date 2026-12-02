package nith.daily.videoplayerapp.data.usecase

import nith.daily.videoplayerapp.data.local.db.FavouriteEntity
import nith.daily.videoplayerapp.data.repository.FavoritesRepository

class ToggleFavoriteUseCase(
    private val favoritesRepository: FavoritesRepository
) {
    suspend operator fun invoke(favInfo: FavouriteEntity, isFav: Boolean) {
        favoritesRepository.toggleFavorite(favInfo, isFav)
    }
}