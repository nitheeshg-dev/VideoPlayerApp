package nith.daily.videoplayerapp.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class HomeResponseDto(
    val carousels: List<CarouselSelectionDto>
)
