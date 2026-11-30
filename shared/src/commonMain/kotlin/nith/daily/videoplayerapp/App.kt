package nith.daily.videoplayerapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import nith.daily.videoplayerapp.navigation.AppRoute
import nith.daily.videoplayerapp.ui.home.HomeScreen
import nith.daily.videoplayerapp.ui.player.PlayerScreen
import nith.daily.videoplayerapp.ui.splash.SplashScreen

@Composable
fun App() {
    MaterialTheme {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = AppRoute.Splash) {
            composable<AppRoute.Splash> {
                SplashScreen {
                    navController.navigate(AppRoute.Home) {
                        popUpTo<AppRoute.Splash> { inclusive = true }
                    }
                }
            }
            composable<AppRoute.Home> {
                HomeScreen(
                    onItemClick = { playerRoute ->
                        navController.navigate(playerRoute)
                    }
                )
            }
            composable<AppRoute.Player> { entry ->
                val playerRoute = entry.toRoute<AppRoute.Player>()
                PlayerScreen(
                    player = playerRoute,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
