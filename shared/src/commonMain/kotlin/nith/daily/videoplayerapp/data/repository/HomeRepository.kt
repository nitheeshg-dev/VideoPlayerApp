package nith.daily.videoplayerapp.data.repository

import kotlinx.coroutines.flow.Flow
import nith.daily.videoplayerapp.data.CarouselSection

interface HomeRepository {
    fun getHomeCarousels(): Flow<List<CarouselSection>>
    suspend fun refreshHomeCarousels()
}