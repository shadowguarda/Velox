package com.shadowguarda.velox.core.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.shadowguarda.velox.core.data.prefs.VeloxSettings
import com.shadowguarda.velox.core.di.AppContainer
import com.shadowguarda.velox.core.ui.components.FloatingGlassNavBar
import com.shadowguarda.velox.core.ui.components.VeloxNavItem
import com.shadowguarda.velox.core.ui.theme.VeloxMotion
import com.shadowguarda.velox.feature.detail.DetailScreen
import com.shadowguarda.velox.feature.home.HomeScreen
import com.shadowguarda.velox.feature.library.LibraryScreen
import com.shadowguarda.velox.feature.player.PlayerScreen
import com.shadowguarda.velox.feature.search.SearchScreen
import com.shadowguarda.velox.feature.settings.SettingsScreen

object VeloxRoutes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val LIBRARY = "library"
    const val SETTINGS = "settings"
    const val DETAIL = "detail/{mediaId}"
    const val PLAYER = "player/{mediaId}?episodeId={episodeId}"

    fun detail(mediaId: String) = "detail/${Uri.encode(mediaId)}"
    fun player(mediaId: String, episodeId: String? = null): String {
        val base = "player/${Uri.encode(mediaId)}"
        return if (episodeId.isNullOrBlank()) base else "$base?episodeId=${Uri.encode(episodeId)}"
    }
}

private val bottomNavItems = listOf(
    VeloxNavItem(VeloxRoutes.HOME, "Home", Icons.Rounded.Home),
    VeloxNavItem(VeloxRoutes.SEARCH, "Explore", Icons.Rounded.Search),
    VeloxNavItem(VeloxRoutes.LIBRARY, "Library", Icons.Rounded.Bookmark),
    VeloxNavItem(VeloxRoutes.SETTINGS, "Settings", Icons.Rounded.Settings)
)

@Composable
fun VeloxRoot(
    container: AppContainer,
    settings: VeloxSettings
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: VeloxRoutes.HOME
    val showBottomBar = currentRoute in setOf(
        VeloxRoutes.HOME,
        VeloxRoutes.SEARCH,
        VeloxRoutes.LIBRARY,
        VeloxRoutes.SETTINGS
    )

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = VeloxRoutes.HOME,
            enterTransition = { VeloxMotion.pageEnterForward() },
            exitTransition = { VeloxMotion.pageExitForward() },
            popEnterTransition = { VeloxMotion.pageEnterBack() },
            popExitTransition = { VeloxMotion.pageExitBack() },
            modifier = Modifier.fillMaxSize()
        ) {
            composable(VeloxRoutes.HOME) {
                HomeScreen(
                    repository = container.repository,
                    onOpenDetail = { id -> navController.navigate(VeloxRoutes.detail(id)) },
                    onPlayMedia = { id, epId -> navController.navigate(VeloxRoutes.player(id, epId)) },
                    onOpenSearch = {
                        navController.navigate(VeloxRoutes.SEARCH) {
                            launchSingleTop = true
                            popUpTo(VeloxRoutes.HOME) { saveState = true }
                            restoreState = true
                        }
                    }
                )
            }
            composable(VeloxRoutes.SEARCH) {
                SearchScreen(
                    repository = container.repository,
                    onOpenDetail = { id -> navController.navigate(VeloxRoutes.detail(id)) }
                )
            }
            composable(VeloxRoutes.LIBRARY) {
                LibraryScreen(
                    repository = container.repository,
                    onOpenDetail = { id -> navController.navigate(VeloxRoutes.detail(id)) },
                    onPlayMedia = { id, epId -> navController.navigate(VeloxRoutes.player(id, epId)) }
                )
            }
            composable(VeloxRoutes.SETTINGS) {
                SettingsScreen(
                    container = container,
                    settings = settings
                )
            }
            composable(
                route = VeloxRoutes.DETAIL,
                arguments = listOf(navArgument("mediaId") { type = NavType.StringType })
            ) { entry ->
                val mediaId = entry.arguments?.getString("mediaId").orEmpty()
                DetailScreen(
                    mediaId = mediaId,
                    repository = container.repository,
                    onBack = { navController.popBackStack() },
                    onPlay = { id, epId -> navController.navigate(VeloxRoutes.player(id, epId)) }
                )
            }
            composable(
                route = VeloxRoutes.PLAYER,
                arguments = listOf(
                    navArgument("mediaId") { type = NavType.StringType },
                    navArgument("episodeId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { entry ->
                val mediaId = entry.arguments?.getString("mediaId").orEmpty()
                val episodeId = entry.arguments?.getString("episodeId")
                PlayerScreen(
                    mediaId = mediaId,
                    episodeId = episodeId,
                    repository = container.repository,
                    settings = settings,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        if (showBottomBar) {
            FloatingGlassNavBar(
                items = bottomNavItems,
                selectedRoute = currentRoute,
                onSelect = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                        restoreState = true
                        popUpTo(VeloxRoutes.HOME) { saveState = true }
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
