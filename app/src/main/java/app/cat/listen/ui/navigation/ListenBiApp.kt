package app.cat.listen.ui.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import app.cat.listen.ui.favorites.FavoritesScreen
import app.cat.listen.ui.home.HomeScreen
import app.cat.listen.ui.home.HomeViewModel
import app.cat.listen.ui.player.PlayerScreen
import app.cat.listen.ui.settings.SettingsScreen
import kotlinx.coroutines.launch

@Composable
fun ListenBiApp(
    openPlayerRequest: Int = 0,
    modifier: Modifier = Modifier
) {
    val homeViewModel: HomeViewModel = hiltViewModel()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val destinations = ListenBiDestination.bottomBarDestinations
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val selectTab: (ListenBiDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val openPlayer: () -> Unit = {
        navController.navigate(ListenBiDestination.Player.route) {
            launchSingleTop = true
        }
    }
    LaunchedEffect(openPlayerRequest) {
        if (openPlayerRequest > 0) openPlayer()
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
                val shelf by homeViewModel.state.collectAsStateWithLifecycle()
                val activeItem = shelf.continueItem?.takeIf { it.isNowPlaying }
                ListenBiBottomBar(
                    currentRoute = currentDestination?.route,
                    activeItem = activeItem,
                    onNavigate = selectTab,
                    onOpenPlayer = openPlayer,
                    onTogglePlayback = { activeItem?.let { homeViewModel.playOrPause(it.listenItem) } }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = ListenBiDestination.Home.route
        ) {
            composable(ListenBiDestination.Home.route) {
                HomeScreen(
                    viewModel = homeViewModel,
                    innerPadding = innerPadding,
                    onImport = { selectTab(ListenBiDestination.Favorites) },
                    onShowSnackbar = { message ->
                        snackbarHostState.showSnackbar(message)
                    },
                    onOpenPlayer = {
                        if (navController.currentDestination?.route == ListenBiDestination.Home.route) openPlayer()
                    }
                )
            }
            composable(ListenBiDestination.Favorites.route) {
                FavoritesScreen(
                    viewModel = hiltViewModel(),
                    innerPadding = innerPadding,
                    onOpenPlayer = {
                        if (navController.currentDestination?.route == ListenBiDestination.Favorites.route) openPlayer()
                    },
                    onOpenAccount = { selectTab(ListenBiDestination.Profile) }
                )
            }
            composable(ListenBiDestination.Player.route) { playerEntry ->
                val scope = rememberCoroutineScope()
                val playerViewModel = hiltViewModel<app.cat.listen.ui.player.PlayerViewModel>()
                PlayerScreen(
                    viewModel = playerViewModel,
                    innerPadding = innerPadding,
                    onBack = {
                        scope.launch {
                            playerViewModel.leavePlayer()
                            if (navController.currentBackStackEntry == playerEntry) {
                                navController.popBackStack()
                            }
                        }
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
