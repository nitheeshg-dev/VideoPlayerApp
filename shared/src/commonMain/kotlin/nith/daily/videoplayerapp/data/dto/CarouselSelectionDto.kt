package nith.daily.videoplayerapp.data.dto

import kotlinx.serialization.Serializable


@Serializable
data class CarouselSelectionDto(
    val railId: String,
    val title: String,
    val layoutType: String,
    val items: List<CarouselItemDto>
)