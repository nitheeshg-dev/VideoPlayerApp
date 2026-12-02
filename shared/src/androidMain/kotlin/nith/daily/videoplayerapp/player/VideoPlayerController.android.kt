package nith.daily.videoplayerapp.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import nith.daily.videoplayerapp.data.SubtitleTrack
import nith.daily.videoplayerapp.data.VideoQuality
import nith.daily.videoplayerapp.shared.R
import java.net.UnknownHostException

private fun Throwable.findCause(predicate: (Throwable) -> Boolean): Throwable? {
    var current: Throwable? = this
    while (current != null) {
        if (predicate(current)) return current
        current = current.cause
    }
    return null
}

class AndroidVideoPlayerController(private val appContext: Context) : VideoPlayerController {
    override var onError: ((String) -> Unit)? = null

    val player = ExoPlayer.Builder(appContext).build().apply {
        addListener(object : Player.Listener {
            @OptIn(UnstableApi::class)
            override fun onPlayerError(error: PlaybackException) {

                val isUnknownHost = error.findCause {
                    it is UnknownHostException ||
                    it.message?.contains(appContext.getString(R.string.unable_to_resolve_host_text), ignoreCase = true) == true ||
                    it.message?.contains(appContext.getString(R.string.no_address_associated_with_hostname_text), ignoreCase = true) == true
                } != null ||
                error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
                error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT

                val invalidResponseException = error.findCause {
                    it is HttpDataSource.InvalidResponseCodeException
                } as? HttpDataSource.InvalidResponseCodeException

                val errorMsg = when {
                    isUnknownHost -> {
                        appContext.getString(R.string.network_error_text)
                    }

                    invalidResponseException != null -> {
                        appContext.getString(R.string.http_error_text, invalidResponseException.responseCode, invalidResponseException.message)
                    }

                    else -> {
                        error.message ?: appContext.getString(R.string.playback_error_occurred_text)
                    }
                }
                println(appContext.getString(R.string.playererror_text, errorMsg))
                error.printStackTrace()
                onError?.invoke(errorMsg)
            }
        })
    }
    private var isReleased = false

    override val isPlaying: Boolean
        get() = !isReleased && player.isPlaying

    override val isBuffering: Boolean
        get() {
            if (isReleased) return false
            val state = player.playbackState
            return state == Player.STATE_BUFFERING ||
                   (state == Player.STATE_IDLE && player.playWhenReady)
        }

    override val positionMs: Long
        get() = if (isReleased) 0L else player.currentPosition

    override val durationMs: Long
        get() = if (isReleased) 0L else player.duration.coerceAtLeast(0L)

    override val availableQualities: List<VideoQuality>
        get() {
            if (isReleased) return emptyList()
            val qualities = mutableMapOf<Int, VideoQuality>()
            qualities[-1] = VideoQuality(appContext.getString(R.string.auto_text), -1)
            val tracks = player.currentTracks
            for (group in tracks.groups) {
                if (group.type == C.TRACK_TYPE_VIDEO) {
                    for (i in 0 until group.length) {
                        if (group.isTrackSupported(i)) {
                            val format = group.getTrackFormat(i)
                            val height = format.height
                            if (height > 0) {
                                val label = "${height}p"
                                qualities[height] = VideoQuality(label, height)
                            }
                        }
                    }
                }
            }
            return qualities.values.sortedWith ( compareByDescending<VideoQuality> { it.height == -1 }.thenByDescending { it.height })
        }

    override val availableSubtitles: List<SubtitleTrack>
        get() {
            if (isReleased) return emptyList()
            val list = mutableListOf<SubtitleTrack>()
            list.add(SubtitleTrack(id = "off", name = appContext.getString(R.string.off_text), isOff = true))
            val tracks = player.currentTracks
            for ((groupIndex, element) in tracks.groups.withIndex()) {
                val group = element
                if (group.type == C.TRACK_TYPE_TEXT) {
                    for (trackIndex in 0 until group.length) {
                        var defaultSelectedId = ""
                        if (group.isTrackSelected(trackIndex)){
                            defaultSelectedId = "$groupIndex-$trackIndex"
                        }
                        if (group.isTrackSupported(trackIndex)) {
                            val format = group.getTrackFormat(trackIndex)
                            val name = format.label ?: format.language ?: "Subtitle ${list.size}"
                            val id = "$groupIndex-$trackIndex"
                            list.add(
                                SubtitleTrack(
                                    id = id,
                                    name = name,
                                    groupIndex = groupIndex,
                                    trackIndex = trackIndex,
                                    isOff = false,
                                    isDefaultSelected = id == defaultSelectedId
                                )
                            )
                        }
                    }
                }
            }
            return list
        }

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
        val parametersAuto = player.trackSelectionParameters.buildUpon()
            .clearVideoSizeConstraints()
            .build()

        player.trackSelectionParameters = if (height == -1) parametersAuto else parametersManual
    }

    override fun selectSubtitle(subtitle: SubtitleTrack?) {
        if (isReleased) return
        val builder = player.trackSelectionParameters.buildUpon()
        if (subtitle == null || subtitle.isOff) {
            builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
        } else {
            builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            val tracks = player.currentTracks
            if (subtitle.groupIndex >= 0 && subtitle.groupIndex < tracks.groups.size) {
                val group = tracks.groups[subtitle.groupIndex]
                val override = TrackSelectionOverride(group.mediaTrackGroup, listOf(subtitle.trackIndex))
                builder.addOverride(override)
            }
        }
        player.trackSelectionParameters = builder.build()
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
