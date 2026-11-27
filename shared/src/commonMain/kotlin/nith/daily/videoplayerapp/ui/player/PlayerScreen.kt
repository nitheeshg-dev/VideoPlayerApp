package nith.daily.videoplayerapp.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import nith.daily.videoplayerapp.MockData.qualities
import nith.daily.videoplayerapp.Player
import nith.daily.videoplayerapp.player.VideoSurface
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import videoplayerapp.shared.generated.resources.Res
import videoplayerapp.shared.generated.resources.back_icon
import videoplayerapp.shared.generated.resources.forward_ten_icon
import videoplayerapp.shared.generated.resources.ic_fullscreen
import videoplayerapp.shared.generated.resources.ic_fullscreen_exit
import videoplayerapp.shared.generated.resources.ic_video_quality
import videoplayerapp.shared.generated.resources.pause_icon
import videoplayerapp.shared.generated.resources.play_icon
import videoplayerapp.shared.generated.resources.rewind_ten_icon
import kotlin.time.Duration.Companion.milliseconds

private const val SKIP_MS = 10_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    player: Player,
    onBack: () -> Unit,
    playerViewModel: PlayerViewModel = koinViewModel()
) {
    val controller = playerViewModel.controller
    var isBuffering by retain { mutableStateOf(false) }
    var currentPosition by retain { mutableLongStateOf(0L) }
    var duration by retain { mutableLongStateOf(0L) }
    var playing by retain { mutableStateOf(false) }
    var isSeeking by retain { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    var isExiting by remember { mutableStateOf(false) }
    val currentVal = remember { mutableStateOf(0f) }
    var showQualityDialog by remember {
        mutableStateOf(false)
    }
    var isPlayerUiVisible by retain {
        mutableStateOf(false)
    }
    val sliderState: SliderState = remember {
        SliderState(
            value = if (duration > 0) currentPosition.toFloat() / duration.toFloat() else 0f,
            valueRange = 0f..1f,
            onValueChangeFinished = {
                val target = (currentVal.value * duration).toLong()
                controller.seekTo(target)
                currentPosition = target
            }
        )
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    val observer = LifecycleEventObserver { _, event ->
        when (event) {
            Lifecycle.Event.ON_STOP -> controller.pause()
            Lifecycle.Event.ON_RESUME -> controller.play()
            else -> Unit
        }
    }

    LaunchedEffect(player.id) {
        if (!playerViewModel.isLoaded) {
            isPlayerUiVisible = true
            controller.load(player.streamUrl, player.startMs)
            playerViewModel.isLoaded = true
        }
        isBuffering = true
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500.milliseconds)
            if (!isSeeking) {
                currentPosition = controller.positionMs
            }
            duration = controller.durationMs
            playing = controller.isPlaying
            isBuffering = controller.isBuffering
        }
    }
    LaunchedEffect(isPlayerUiVisible, isSeeking, playing){
        delay(5000L.milliseconds)
        if(!isSeeking) {
            isPlayerUiVisible = false
        }
    }

        currentVal.value = sliderState.value

    LaunchedEffect(currentPosition, duration) {
        if (duration > 0) {
            val targetFraction = currentPosition.toFloat() / duration.toFloat()
            val diff = sliderState.value - targetFraction
            if (diff > 0.01f || diff < -0.01f) {
                sliderState.value = targetFraction
            }
        }
    }

    PlatformBackHandler(enabled = !isExiting) {
        if (!isExiting) {
            isExiting = true
            controller.release()
            onBack()
        }
    }

    lifecycleOwner.lifecycle.addObserver(observer)
    DisposableEffect(Unit) {
        onDispose {
            val pos = try {
                controller.positionMs
            } catch (_: Exception) {
                0L
            }
            if (pos > 0) {
                playerViewModel.save(player.id, if (pos < duration - 10000) pos else 0L)
            }
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        Modifier.fillMaxSize().background(Color.Black)
    ) {
        if (!isExiting) {
            VideoSurface(controller, Modifier.fillMaxSize().clickable(
                interactionSource = null,
                indication = null
            ) {
                isPlayerUiVisible = !isPlayerUiVisible
            })
        }

        if (isBuffering) {
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    color = Color.White,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
        if (isPlayerUiVisible){
            IconButton(
                onClick = {
                    if (!isExiting) {
                        isExiting = true
                        controller.release()
                        onBack()
                    }
                },
                modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(8.dp)
            ) {
                Icon(
                    painter = painterResource(Res.drawable.back_icon), "Back",
                    tint = Color.White
                )
            }
        }
        AnimatedVisibility(
            visible = isPlayerUiVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {

            Column(
                Modifier.fillMaxWidth()
                    .background(Color.Black.copy(0.5f)).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatDuration((sliderState.value * duration).toLong()),
                        color = Color.White
                    )
                    Slider(
                        state = sliderState,
                        modifier = Modifier.weight(1f),
                        thumb = {
                            Box(
                                modifier = Modifier
                                    .size(15.dp)
                                    .shadow(elevation = 4.dp, CircleShape)
                                    .background(Color.White)
                            )
                        },
                        track = { state ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(state.value)
                                        .fillMaxHeight()
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    )
                    Text(
                        text = formatDuration(duration),
                        color = Color.White
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(
                        24.dp,
                        alignment = Alignment.CenterHorizontally
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.background(color = Color.White).fillMaxWidth()
                ) {

                    IconButton(
                        onClick = {
                            isFullscreen = !isFullscreen
                        }
                    ) {
                        Icon(
                            painter = painterResource(
                                if (isFullscreen)
                                    Res.drawable.ic_fullscreen_exit
                                else
                                    Res.drawable.ic_fullscreen
                            ),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        {
                            val t =
                                (controller.positionMs - SKIP_MS).coerceAtLeast(0); controller.seekTo(
                            t
                        ); currentPosition =
                            t
                        },
                        Modifier.size(64.dp)
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.rewind_ten_icon),
                            "Rewind 10s",
                            Modifier.size(30.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    FilledIconButton({
                        if (playing) controller.pause() else controller.play(); playing = !playing
                    }, Modifier.size(44.dp)) {
                        Icon(
                            painter = painterResource(if (playing) Res.drawable.pause_icon else Res.drawable.play_icon),
                            "play/pause",
                            Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        {
                            val t =
                                (controller.positionMs + SKIP_MS).coerceAtMost(duration); controller.seekTo(
                            t
                        ); currentPosition = t
                        },
                        Modifier.size(64.dp)
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.forward_ten_icon),
                            "Forward 10s",
                            Modifier.size(30.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Box {
                        IconButton(
                            onClick = {
                                showQualityDialog = true
                            }
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_video_quality),
                                contentDescription = "Quality"
                            )
                        }
                        DropdownMenu(
                            expanded = showQualityDialog,
                            onDismissRequest = {
                                showQualityDialog = false
                            },
                            Modifier.background(MaterialTheme.colorScheme.surface)
                        ) {
                            qualities.forEach { quality ->
                                DropdownMenuItem(
                                    text = { Text(quality.label) },
                                    onClick = {
                                        controller.qualitySet(quality.height)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun formatDuration(millis: Long): String {
    val totalSeconds = millis / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60

    return if (hours > 0) {
        "$hours:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    } else {
        "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
    }
}