package nith.daily.videoplayerapp.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import nith.daily.videoplayerapp.Player
import nith.daily.videoplayerapp.player.VideoSurface
import nith.daily.videoplayerapp.player.rememberVideoPlayerController
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import videoplayerapp.shared.generated.resources.Res
import videoplayerapp.shared.generated.resources.back_icon
import videoplayerapp.shared.generated.resources.forward_ten_icon
import videoplayerapp.shared.generated.resources.pause_icon
import videoplayerapp.shared.generated.resources.play_icon
import videoplayerapp.shared.generated.resources.rewind_ten_icon
import kotlin.time.Duration.Companion.milliseconds

private const val SKIP_MS = 10_000L

@Composable
fun PlayerScreen(player: Player, onBack: () -> Unit, playerViewModel: PlayerViewModel = koinViewModel()) {
    val controller = rememberVideoPlayerController()
    var loaded by remember { mutableStateOf(false) }
    var pos by remember { mutableLongStateOf(0L) }
    var dur by remember { mutableLongStateOf(0L) }
    var playing by remember { mutableStateOf(false) }
    var scrubbing by remember { mutableStateOf(false) }
    var scrub by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(player.id) {
        controller.load(player.streamUrl, player.startMs)
        loaded = true
        /*playerViewModel.prepare(player.id)
        playerViewModel.item?.let { controller.load(it.streamUrl?:"", playerViewModel.startMs); loaded = true }*/
    }

    LaunchedEffect(loaded) {
        var tick = 0
        while (loaded) {
            delay(500.milliseconds)
            if (!scrubbing) pos = controller.positionMs
            dur = controller.durationMs
            playing = controller.isPlaying
            if (++tick % 5 == 0) playerViewModel.save(player.id, pos)
        }
    }


    val scope = rememberCoroutineScope()
    DisposableEffect(Unit) {
        onDispose {
            scope.launch {
                playerViewModel.save(player.id, controller.positionMs,)
            }
            controller.release()
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        VideoSurface(controller, Modifier.fillMaxSize())

        IconButton(onBack, Modifier.align(Alignment.TopStart).statusBarsPadding().padding(8.dp)) {
            Icon(painter = painterResource(Res.drawable.back_icon), "Back")
        }

        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(Color.Black.copy(0.5f)).navigationBarsPadding().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Slider(
                value = if (scrubbing) scrub else if (dur > 0) pos.toFloat() / dur else 0f,
                onValueChange = { scrubbing = true; scrub = it },
                onValueChangeFinished = {
                    val target = (scrub * dur).toLong()
                    controller.seekTo(target); pos = target; scrubbing = false
                }
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "")
                Text(fmt(if (scrubbing) (scrub * dur).toLong() else pos), style = MaterialTheme.typography.labelMedium)
                Text(fmt(dur), style = MaterialTheme.typography.labelMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.background(color = Color.White).fillMaxWidth()) {
                IconButton({
                    val t = (controller.positionMs - SKIP_MS).coerceAtLeast(0); controller.seekTo(t); pos = t
                },  Modifier.size(64.dp)) { Icon(painter = painterResource(Res.drawable.rewind_ten_icon), "Rewind 10s", Modifier.size(30.dp)) }
                FilledIconButton({
                    if (playing) controller.pause() else controller.play(); playing = !playing
                }, Modifier.size(64.dp)) {
                    Icon(painter =  painterResource(if (playing) Res.drawable.pause_icon else Res.drawable.play_icon), "play/pause", Modifier.size(30.dp))
                }
                IconButton({
                    val t = (controller.positionMs + SKIP_MS).coerceAtMost(dur); controller.seekTo(t); pos = t
                },  Modifier.size(64.dp)) { Icon(painter = painterResource(Res.drawable.forward_ten_icon), "Forward 10s", Modifier.size(30.dp)) }
            }
        }
    }
}

private fun fmt(ms: Long): String {
    val s = ms / 1000
    val h = s / 3600; val m = (s % 3600) / 60; val sec = s % 60
    fun p(n: Long) = n.toString().padStart(2, '0')
    return if (h > 0) "$h:${p(m)}:${p(sec)}" else "${p(m)}:${p(sec)}"
}
