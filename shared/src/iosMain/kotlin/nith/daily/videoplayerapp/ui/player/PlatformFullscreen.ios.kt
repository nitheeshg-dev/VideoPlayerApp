package nith.daily.videoplayerapp.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberFullscreenHandler(): (Boolean) -> Unit {
    return remember {
        { enabled ->
            // Handle iOS fullscreen orientation if needed
        }
    }
}
