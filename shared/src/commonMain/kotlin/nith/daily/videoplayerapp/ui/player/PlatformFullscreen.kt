package nith.daily.videoplayerapp.ui.player

import androidx.compose.runtime.Composable

@Composable
expect fun rememberFullscreenHandler(): (Boolean) -> Unit
