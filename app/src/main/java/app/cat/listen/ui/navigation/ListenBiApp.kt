package app.cat.listen.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.cat.listen.ui.favorites.FavoritesScreen
import app.cat.listen.ui.home.HomeScreen
import app.cat.listen.ui.player.PlayerScreen
import app.cat.listen.ui.settings.SettingsScreen

@Composable
fun ListenBiApp(
    openPlayerRequest: Int = 0,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val destinations = ListenBiDestination.bottomBarDestinations
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    LaunchedEffect(openPlayerRequest) {
        if (openPlayerRequest > 0) {
            navController.navigate(ListenBiDestination.Player.route) {
                launchSingleTop = true
            }
        }
    }
    val shouldShowBottomBar = destinations.any { destination ->
        currentDestination?.hierarchy?.any { it.route == destination.route } == true
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        bottomBar = {
            if (shouldShowBottomBar) {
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
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ListenBiDestination.Home.route
        ) {
            composable(ListenBiDestination.Home.route) {
                HomeScreen(
                    viewModel = hiltViewModel(),
                    innerPadding = innerPadding,
                    onShowSnackbar = { message ->
                        snackbarHostState.showSnackbar(message)
                    },
                    onOpenPlayer = {
                        navController.navigate(ListenBiDestination.Player.route)
                    }
                )
            }
            composable(ListenBiDestination.Favorites.route) {
                FavoritesScreen(
                    viewModel = hiltViewModel(),
                    innerPadding = innerPadding,
                    onOpenPlayer = {
                        navController.navigate(ListenBiDestination.Player.route)
                    }
                )
            }
            composable(ListenBiDestination.Player.route) {
                val playerViewModel = hiltViewModel<app.cat.listen.ui.player.PlayerViewModel>()
                PlayerScreen(
                    viewModel = playerViewModel,
                    innerPadding = innerPadding,
                    onBack = {
                        playerViewModel.leavePlayer()
                        navController.popBackStack()
                    }
                )
            }
            composable(ListenBiDestination.Profile.route) {
                SettingsScreen(
                    viewModel = hiltViewModel(),
                    innerPadding = innerPadding
                )
            }
        }
    }
}
