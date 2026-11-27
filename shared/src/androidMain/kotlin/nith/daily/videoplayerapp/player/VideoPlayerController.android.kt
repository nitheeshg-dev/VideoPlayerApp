package nith.daily.videoplayerapp.player

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class AndroidVideoPlayerController(context: Context) : VideoPlayerController {
    val player = ExoPlayer.Builder(context).build()

    override val isPlaying: Boolean
        get() = player.isPlaying

    override val positionMs: Long
        get() = player.currentPosition

    override val durationMs: Long
        get() = player.duration.coerceAtLeast(0L)

    override fun load(url: String, startMs: Long) {
        if (url.isBlank()) return
        val mediaItem = MediaItem.fromUri(url)
        player.setMediaItem(mediaItem, startMs)
        player.prepare()
        player.playWhenReady = true
    }

    override fun play() {
        player.play()
    }

    override fun pause() {
        player.pause()
    }

    override fun seekTo(ms: Long) {
        player.seekTo(ms)
    }

    override fun release() {
        player.release()
    }
}

@Composable
actual fun rememberVideoPlayerController(): VideoPlayerController {
    val context = LocalContext.current.applicationContext
    return remember { AndroidVideoPlayerController(context) }
}

@Composable
actual fun VideoSurface(controller: VideoPlayerController, modifier: Modifier) {
    val androidController = controller as? AndroidVideoPlayerController
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                player = androidController?.player
                useController = false
            }
        },
        modifier = modifier
    )
}
