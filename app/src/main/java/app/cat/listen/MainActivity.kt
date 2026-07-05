package app.cat.listen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import app.cat.listen.data.preferences.AppThemeMode
import app.cat.listen.data.preferences.ThemePreferencesRepository
import app.cat.listen.ui.navigation.ListenBiApp
import app.cat.listen.ui.theme.ListenBiTheme
import app.cat.listen.player.ListeningSessionCoordinator
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var listeningSessionCoordinator: ListeningSessionCoordinator

    @Inject
    lateinit var themePreferencesRepository: ThemePreferencesRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by themePreferencesRepository.themeMode.collectAsState(
                initial = AppThemeMode.DEFAULT
            )
            ListenBiTheme(themeMode = themeMode) {
                ListenBiApp()
            }
        }
    }

    override fun onStop() {
        listeningSessionCoordinator.persistCurrentProgress()
        super.onStop()
    }

    override fun onDestroy() {
        listeningSessionCoordinator.persistCurrentProgress()
        super.onDestroy()
    }
}
