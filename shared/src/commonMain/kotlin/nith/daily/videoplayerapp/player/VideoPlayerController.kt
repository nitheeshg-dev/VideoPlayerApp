package nith.daily.videoplayerapp.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import nith.daily.videoplayerapp.data.SubtitleTrack
import nith.daily.videoplayerapp.data.VideoQuality

/** Platform-agnostic player. Getters read live values from the native player. */
interface VideoPlayerController {
    val isPlaying: Boolean
    val isBuffering: Boolean
    val positionMs: Long
    val durationMs: Long
    val availableQualities: List<VideoQuality>
    val availableSubtitles: List<SubtitleTrack>
    var onError: ((String) -> Unit)?
    fun load(url: String, startMs: Long)
    fun play()
    fun pause()
    fun seekTo(ms: Long)
    fun release()
    fun qualitySet(height: Int)
    fun selectSubtitle(subtitle: SubtitleTrack?)
}

@Composable expect fun rememberVideoPlayerController(): VideoPlayerController
@Composable expect fun VideoSurface(controller: VideoPlayerController, modifier: Modifier)
