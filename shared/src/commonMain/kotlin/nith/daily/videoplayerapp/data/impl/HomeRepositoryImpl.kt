package nith.daily.videoplayerapp.data.impl

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onStart
import kotlinx.serialization.json.Json
import nith.daily.videoplayerapp.MockData.homeJson
import nith.daily.videoplayerapp.data.CarouselItem
import nith.daily.videoplayerapp.data.CarouselSection
import nith.daily.videoplayerapp.data.SectionType
import nith.daily.videoplayerapp.data.dto.HomeResponseDto
import nith.daily.videoplayerapp.data.repository.HomeRepository
import kotlin.time.Duration.Companion.milliseconds

class HomeRepositoryImpl : HomeRepository {
    override fun getHomeCarousels(): Flow<List<CarouselSection>> {

        val response = Json {
            ignoreUnknownKeys = true
        }.decodeFromString<HomeResponseDto>(homeJson)

        return flowOf(
            response.carousels.map { dto ->
                CarouselSection(
                    railId = dto.railId,
                    title = dto.title,
                    layoutType = SectionType.valueOf(dto.layoutType),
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
        ).onStart { delay(3000.milliseconds) }
    }
}