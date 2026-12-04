package nith.daily.videoplayerapp.data.usecase

import kotlinx.coroutines.flow.Flow
import nith.daily.videoplayerapp.data.CarouselSection
import nith.daily.videoplayerapp.data.repository.HomeRepository

class GetHomeCarouselsUseCase(
    private val homeRepository: HomeRepository
) {
    operator fun invoke(): Flow<List<CarouselSection>> {
        return homeRepository.getHomeCarousels()
    }

    suspend fun refreshHomeCarousel() {
        homeRepository.refreshHomeCarousels()
    }
}