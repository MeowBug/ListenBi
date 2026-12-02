package app.cat.listen.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed interface ListenBiDestination {
    val route: String
    val label: String
    val navIcon: ImageVector

    data object Home : ListenBiDestination {
        override val route = "home"
        override val label = "书架"
        override val navIcon = Icons.AutoMirrored.Filled.LibraryBooks
    }

    data object Favorites : ListenBiDestination {
        override val route = "favorites"
        override val label = "收藏夹"
        override val navIcon = Icons.Filled.Folder
    }

    data object Player : ListenBiDestination {
        override val route = "player"
        override val label = "播放"
        override val navIcon = Icons.Filled.Home
    }

    data object Profile : ListenBiDestination {
        override val route = "profile"
        override val label = "我的"
        override val navIcon = Icons.Filled.Person
    }

    companion object {
        val bottomBarDestinations = listOf(Home, Favorites, Profile)
    }
}
