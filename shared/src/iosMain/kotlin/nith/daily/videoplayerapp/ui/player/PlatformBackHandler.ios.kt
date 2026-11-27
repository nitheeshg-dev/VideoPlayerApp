package nith.daily.videoplayerapp.ui.player

import androidx.compose.runtime.Composable

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // Not used on iOS
}
