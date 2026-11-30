package nith.daily.videoplayerapp.data

data class SubtitleTrack(
    val id: String,
    val name: String,
    val groupIndex: Int = -1,
    val trackIndex: Int = -1,
    val isOff: Boolean = false,
    val isDefaultSelected: Boolean = false
)
