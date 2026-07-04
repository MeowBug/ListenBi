package app.cat.listen.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.cat.listen.ui.AppContainer
import app.cat.listen.ui.favorites.FavoritesScreen
import app.cat.listen.ui.favorites.FavoritesViewModel
import app.cat.listen.ui.home.HomeScreen
import app.cat.listen.ui.home.HomeViewModel
import app.cat.listen.ui.player.PlayerScreen
import app.cat.listen.ui.player.PlayerViewModel
import app.cat.listen.ui.settings.SettingsScreen

@Composable
fun ListenBiApp(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val appContainer = remember { AppContainer.create() }
    val destinations = ListenBiDestination.bottomBarDestinations
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                destinations.forEach { destination ->
                    val selected = currentDestination
                        ?.hierarchy
                        ?.any { it.route == destination.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = destination.navIcon,
                                contentDescription = destination.label
                            )
                        },
                        label = {
                            Text(text = destination.label)
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ListenBiDestination.Home.route
        ) {
            composable(ListenBiDestination.Home.route) {
                HomeScreen(
                    viewModel = remember {
                        HomeViewModel(
                            libraryRepository = appContainer.libraryRepository,
                            playbackProgressRepository = appContainer.playbackProgressRepository,
                            playerController = appContainer.playerController,
                            recentListeningStore = appContainer.recentListeningStore,
                            listeningSessionCoordinator = appContainer.listeningSessionCoordinator
                        )
                    },
                    innerPadding = innerPadding,
                    onOpenPlayer = {
                        navController.navigate(ListenBiDestination.Player.route)
                    }
                )
            }
            composable(ListenBiDestination.Favorites.route) {
                FavoritesScreen(
                    viewModel = remember {
                        FavoritesViewModel(
                            favoritesRepository = appContainer.favoritesRepository,
                            libraryRepository = appContainer.libraryRepository,
                            listeningSessionCoordinator = appContainer.listeningSessionCoordinator
                        )
                    },
                    innerPadding = innerPadding,
                    onOpenPlayer = {
                        navController.navigate(ListenBiDestination.Player.route)
                    }
                )
            }
            composable(ListenBiDestination.Player.route) {
                PlayerScreen(
                    viewModel = remember {
                        PlayerViewModel(
                            playerController = appContainer.playerController,
                            bookmarkRepository = appContainer.bookmarkRepository,
                            listeningSessionCoordinator = appContainer.listeningSessionCoordinator
                        )
                    },
                    innerPadding = innerPadding,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(ListenBiDestination.Profile.route) {
                SettingsScreen(
                    innerPadding = innerPadding
                )
            }
        }
    }
}
