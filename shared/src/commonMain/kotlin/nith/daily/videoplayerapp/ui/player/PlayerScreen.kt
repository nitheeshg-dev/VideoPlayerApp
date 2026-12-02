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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.times
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import nith.daily.videoplayerapp.navigation.AppRoute
import nith.daily.videoplayerapp.player.VideoSurface
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import videoplayerapp.shared.generated.resources.Res
import videoplayerapp.shared.generated.resources.back_icon
import videoplayerapp.shared.generated.resources.forward_ten_icon
import videoplayerapp.shared.generated.resources.ic_fullscreen
import videoplayerapp.shared.generated.resources.ic_fullscreen_exit
import videoplayerapp.shared.generated.resources.ic_subtitles
import videoplayerapp.shared.generated.resources.ic_video_quality
import videoplayerapp.shared.generated.resources.pause_icon
import videoplayerapp.shared.generated.resources.play_icon
import videoplayerapp.shared.generated.resources.rewind_ten_icon
import kotlin.time.Duration.Companion.milliseconds

private const val SKIP_MS = 10_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(
    player: AppRoute.Player,
    onBack: () -> Unit,
    playerViewModel: PlayerViewModel = koinViewModel()
) {
    val controller = playerViewModel.controller
    var isBuffering by retain { mutableStateOf(false) }
    var currentPosition by retain { mutableLongStateOf(0L) }
    var duration by retain { mutableLongStateOf(0L) }
    var playing by retain { mutableStateOf(false) }
    var isSeeking by retain { mutableStateOf(false) }
    var isFullscreen by retain { mutableStateOf(false) }
    var isExiting by remember { mutableStateOf(false) }
    var sliderFraction by remember { mutableStateOf(0f) }
    var showSubtitleDialog by remember { mutableStateOf(false) }
    var selectedSubTitle by retain { mutableStateOf("") }
    var selectedQuality by retain { mutableStateOf(-1) }
    var urlExceptionTriggered by retain { mutableStateOf(false) }
    var isPlayerUiVisible by retain {
        mutableStateOf(false)
    }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(controller) {
        controller.onError = { msg ->
            errorMessage = msg
            isBuffering = false
        }
    }
    val setFullscreen = rememberFullscreenHandler()
    LaunchedEffect(isFullscreen) {
        setFullscreen(isFullscreen)
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    val observer = LifecycleEventObserver { _, event ->
        when (event) {
            Lifecycle.Event.ON_STOP -> {
                controller.pause()
                if (currentPosition > 0) {
                    playerViewModel.save(player.videoId, if (currentPosition < duration - 10000) currentPosition else 0L)
                }
            }
            Lifecycle.Event.ON_RESUME -> {
                controller.play()
                if (!isSeeking) {
                    currentPosition = controller.positionMs
                    duration = controller.durationMs
                }
            }
            else -> Unit
        }
    }

    LaunchedEffect(player.videoId) {
        if (!playerViewModel.isLoaded) {
            isPlayerUiVisible = true
            val startPosMs = playerViewModel.getCurrentContentResumeMs(player.videoId)?:player.startPositionMs
            controller.load(player.streamUrl, startPosMs)
            playerViewModel.isLoaded = true
        }
        isBuffering = true
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(100.milliseconds)
            if (!isSeeking) {
                currentPosition = controller.positionMs
            }
            duration = controller.durationMs
            playing = controller.isPlaying
            isBuffering = controller.isBuffering
            urlExceptionTriggered
        }
    }
    LaunchedEffect(isPlayerUiVisible, isSeeking, playing) {
        delay(5000L.milliseconds)
        if (!isSeeking) {
            isPlayerUiVisible = false
        }
    }

    LaunchedEffect(currentPosition, duration) {
        if (!isSeeking && duration > 0) {
            sliderFraction = (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
        }
        if (duration > 0 && currentPosition >= duration - 500L) {
            controller.seekTo(0)
            controller.pause()
            isPlayerUiVisible = true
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
            setFullscreen(false)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        Modifier.fillMaxSize().background(Color.Black)
    ) {
        if (!isExiting) {
            VideoSurface(
                controller, Modifier.fillMaxSize().clickable(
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
        if (errorMessage != null) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Playback Failed",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = errorMessage ?: "",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    FilledIconButton(onClick = {
                        errorMessage = null
                        isBuffering = true
                        controller.load(player.streamUrl, player.startPositionMs)
                    }, modifier = Modifier.width(80.dp)) {
                        Text("Retry")
                    }
                }
            }
        }
        if (isPlayerUiVisible) {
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
            visible = isPlayerUiVisible && errorMessage == null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(
                    24.dp,
                    alignment = Alignment.CenterHorizontally
                ),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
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
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                FilledIconButton({
                    if (playing) controller.pause() else controller.play(); playing = !playing
                }, Modifier.size(44.dp)) {
                    Icon(
                        painter = painterResource(if (playing) Res.drawable.pause_icon else Res.drawable.play_icon),
                        "play/pause",
                        Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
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
                        tint = Color.White
                    )
                }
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
                        text = formatDuration(currentPosition),
                        color = Color.White
                    )
                    Slider(
                        value = sliderFraction,
                        onValueChange = { newValue ->
                            isSeeking = true
                            sliderFraction = newValue
                            if (duration > 0) {
                                currentPosition = (newValue * duration).toLong()
                            }
                        },
                        onValueChangeFinished = {
                            controller.seekTo(currentPosition)
                            isSeeking = false
                        },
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
                    Box {
                        var showQualityDialog by remember { mutableStateOf(false) }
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
                        val availableQualities = controller.availableQualities
                        DropdownMenu(
                            expanded = showQualityDialog,
                            onDismissRequest = {
                                showQualityDialog = false
                            },
                            Modifier.background(MaterialTheme.colorScheme.surface)
                                .heightIn(max = minOf(availableQualities.size * 60.dp, 200.dp))
                        ) {
                            if (availableQualities.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Auto", color = Color.Cyan) },
                                    onClick = {
                                        controller.qualitySet(-1)
                                        showQualityDialog = false
                                    }
                                )
                            } else {
                                availableQualities.forEach { quality ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                quality.label,
                                                color = if (selectedQuality == quality.height) Color.Cyan else Color.Black
                                            )
                                        },
                                        onClick = {
                                            selectedQuality = quality.height
                                            controller.qualitySet(quality.height)
                                            showQualityDialog = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Box {

                        IconButton(
                            onClick = {
                                showSubtitleDialog = true
                            }
                        ) {
                            Icon(
                                painter = painterResource(Res.drawable.ic_subtitles),
                                contentDescription = "Subtitles"
                            )
                        }
                        val availableSubtitles = controller.availableSubtitles
                        DropdownMenu(
                            expanded = showSubtitleDialog,
                            onDismissRequest = {
                                showSubtitleDialog = false

                            },
                            Modifier.background(MaterialTheme.colorScheme.surface)
                                .heightIn(max = minOf(availableSubtitles.size * 60.dp, 200.dp))
                        ) {
                            if (availableSubtitles.isEmpty()) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            "No Subtitles",
                                            color = Color.Cyan
                                        )
                                    },
                                    onClick = { showSubtitleDialog = false }
                                )
                            } else {
                                availableSubtitles.forEach { subtitle ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                subtitle.name,
                                                color = if (selectedSubTitle == subtitle.id || subtitle.isDefaultSelected) Color.Cyan else Color.Black
                                            )
                                        },
                                        onClick = {
                                            selectedSubTitle = subtitle.id
                                            controller.selectSubtitle(subtitle)
                                            showSubtitleDialog = false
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