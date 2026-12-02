package nith.daily.videoplayerapp.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import nith.daily.videoplayerapp.data.SubtitleTrack
import nith.daily.videoplayerapp.data.VideoQuality

class IosVideoPlayerController : VideoPlayerController {
    override var onError: ((String) -> Unit)? = null
    override val isPlaying: Boolean get() = false
    override val isBuffering: Boolean get() = false
    override val positionMs: Long get() = 0L
    override val durationMs: Long get() = 0L
    override val availableQualities: List<VideoQuality> get() = emptyList()
    override val availableSubtitles: List<SubtitleTrack> get() = emptyList()
    override fun load(url: String, startMs: Long) {}
    override fun play() {}
    override fun pause() {}
    override fun seekTo(ms: Long) {}
    override fun release() {}
    override fun qualitySet(height: Int) {}
    override fun selectSubtitle(subtitle: SubtitleTrack?) {}
}

@Composable
actual fun rememberVideoPlayerController(): VideoPlayerController {
    return remember { IosVideoPlayerController() }
}

@Composable
actual fun VideoSurface(controller: VideoPlayerController, modifier: Modifier) {
}
