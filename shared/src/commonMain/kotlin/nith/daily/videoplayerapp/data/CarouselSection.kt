package nith.daily.videoplayerapp.data

data class CarouselSection(
    val railId:String? = null,
    val title:String?= null,
    val layoutType: String? = null,
    val items:List<CarouselItem> = listOf()
)
