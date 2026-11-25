package nith.daily.videoplayerapp.data

import kotlinx.serialization.Serializable

@Serializable
data class CarouselSection(
    val railId:String? = null,
    val title:String?= null,
    val layoutType: SectionType,
    val items:List<CarouselItem> = listOf()
)
