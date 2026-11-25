package nith.daily.videoplayerapp.data

data class CarouselItem(
    val id: String? = null,
    val title: String? = null,
    val subTitle: String? = null,
    val imageUrl: String? = null,
    val streamUrl: String? = null,
    val isFavorite: Boolean = false,
    val resumePositionMs: Long = 0L
)
