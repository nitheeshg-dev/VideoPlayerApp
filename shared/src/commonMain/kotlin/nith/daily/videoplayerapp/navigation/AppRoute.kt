package nith.daily.videoplayerapp.navigation

import kotlinx.serialization.Serializable

interface NavKey

@Serializable
sealed interface AppRoute : NavKey {
    @Serializable data object Splash : AppRoute
    @Serializable data object Home : AppRoute
    @Serializable data class Player(
        val videoId: String,
        val title: String,
        val streamUrl: String,
        val startPositionMs: Long = 0L
    ) : AppRoute
}
