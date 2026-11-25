package nith.daily.videoplayerapp.data.dto
import kotlinx.serialization.Serializable

@Serializable
data class CarouselItemDto(
    val id: String,
    val title: String,
    val subtitle: String,
    val imageUrl: String,
    val streamUrl: String
)