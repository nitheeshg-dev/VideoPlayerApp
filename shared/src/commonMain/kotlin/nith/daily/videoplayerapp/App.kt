package nith.daily.videoplayerapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
//import org.jetbrains.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable
import nith.daily.videoplayerapp.ui.home.HomeScreen
import nith.daily.videoplayerapp.ui.player.PlayerScreen
import nith.daily.videoplayerapp.ui.splash.SplashScreen


@Serializable object Splash
@Serializable object Home
@Serializable data class Player(val id: String, val streamUrl:String, val startMs:Long)

@Composable
//@Preview
fun App() {
    MaterialTheme {
        val navGraph = rememberNavController()
        NavHost(navGraph, startDestination = Splash) {
            composable<Splash> {
                SplashScreen { navGraph.navigate(Home) { popUpTo<Splash> { inclusive = true } } }
            }
            composable<Home> {
                HomeScreen({ id ->
                    navGraph.navigate(id)
                })
            }
            composable<Player> { entry ->
                PlayerScreen(entry.toRoute<Player>(), onBack = { navGraph.popBackStack() })
            }
        }
    }
}