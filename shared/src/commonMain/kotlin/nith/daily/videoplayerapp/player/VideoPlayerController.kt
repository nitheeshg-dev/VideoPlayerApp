package nith.daily.videoplayerapp.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Platform-agnostic player. Getters read live values from the native player. */
interface VideoPlayerController {
    val isPlaying: Boolean
    val isBuffering: Boolean
    val positionMs: Long
    val durationMs: Long
    fun load(url: String, startMs: Long)
    fun play()
    fun pause()
    fun seekTo(ms: Long)
    fun release()
    fun qualitySet(height: Int)
}

@Composable expect fun rememberVideoPlayerController(): VideoPlayerController
@Composable expect fun VideoSurface(controller: VideoPlayerController, modifier: Modifier)