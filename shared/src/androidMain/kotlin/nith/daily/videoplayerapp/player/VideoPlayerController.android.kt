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
    private var isReleased = false

    override val isPlaying: Boolean
        get() = !isReleased && player.isPlaying

    override val isBuffering: Boolean
        get() {
            if (isReleased) return false
            val state = player.playbackState
            return state == androidx.media3.common.Player.STATE_BUFFERING ||
                   (state == androidx.media3.common.Player.STATE_IDLE && player.playWhenReady)
        }

    override val positionMs: Long
        get() = if (isReleased) 0L else player.currentPosition

    override val durationMs: Long
        get() = if (isReleased) 0L else player.duration.coerceAtLeast(0L)

    override fun load(url: String, startMs: Long) {
        if (isReleased || url.isBlank()) return
        val mediaItem = MediaItem.fromUri(url)
        player.setMediaItem(mediaItem, startMs)
        player.prepare()
        player.playWhenReady = true
    }

    override fun play() {
        if (!isReleased) player.play()
    }

    override fun pause() {
        if (!isReleased) player.pause()
    }

    override fun seekTo(ms: Long) {
        if (!isReleased) player.seekTo(ms)
    }

    override fun release() {
        if (!isReleased) {
            isReleased = true
            try {
                player.clearVideoSurface()
                player.stop()
                player.clearMediaItems()
                player.release()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun qualitySet(height: Int) {
        val parametersManual = player.trackSelectionParameters.buildUpon()
            .setMaxVideoSize(Int.MAX_VALUE, height)
            .build()
        val parametersAuto =player.trackSelectionParameters.buildUpon()
            .clearVideoSizeConstraints()
            .build()

            player.trackSelectionParameters = if (height == -1) parametersAuto else parametersManual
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
        update = { playerView ->
            playerView.player = androidController?.player
        },
        onRelease = { playerView ->
            playerView.player = null
        },
        modifier = modifier
    )
}
