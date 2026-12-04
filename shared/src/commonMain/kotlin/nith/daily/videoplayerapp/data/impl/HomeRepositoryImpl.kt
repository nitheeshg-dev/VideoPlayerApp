package nith.daily.videoplayerapp.data.impl

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive
import kotlinx.serialization.json.Json
import nith.daily.videoplayerapp.data.CarouselItem
import nith.daily.videoplayerapp.data.CarouselSection
import nith.daily.videoplayerapp.data.SectionType
import nith.daily.videoplayerapp.data.dto.HomeResponseDto
import nith.daily.videoplayerapp.data.repository.HomeRepository
import kotlin.time.Duration.Companion.milliseconds

class HomeRepositoryImpl(
    private val json: Json,
    private val railsApi: RailsApi
) : HomeRepository {

    companion object {
        const val REFRESH_INTERVAL_MS = 15 * 60 * 1000L // 15 minutes
    }

    private val refreshTrigger = MutableSharedFlow<Unit>(replay = 1).apply {
        tryEmit(Unit)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getHomeCarousels(): Flow<List<CarouselSection>> = refreshTrigger.flatMapLatest {
        flow {
            while (currentCoroutineContext().isActive) {
                val response = railsApi.getHomeData()
                val result = json.decodeFromString<HomeResponseDto>(response)
                val carousels = result.carousels.map { dto ->
                    CarouselSection(
                        railId = dto.railId,
                        title = dto.title,
                        layoutType = runCatching { SectionType.valueOf(dto.layoutType) }.getOrDefault(
                            SectionType.LANDSCAPE
                        ),
                        items = dto.items.map { itemDto ->
                            CarouselItem(
                                id = itemDto.id,
                                title = itemDto.title,
                                subTitle = itemDto.subtitle,
                                imageUrl = itemDto.imageUrl,
                                streamUrl = itemDto.streamUrl
                            )
                        }
                    )
                }
                emit(carousels)
                //This delay added only to test the api call every mentioned duration to know UI updating or not
                delay(REFRESH_INTERVAL_MS.milliseconds)
            }
        }
    }

    override suspend fun refreshHomeCarousels() {
        refreshTrigger.emit(Unit)
    }
}