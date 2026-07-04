package app.cat.listen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.cat.listen.ui.navigation.ListenBiApp
import app.cat.listen.ui.theme.ListenBiTheme
import app.cat.listen.player.ListeningSessionCoordinator
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var listeningSessionCoordinator: ListeningSessionCoordinator

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ListenBiTheme {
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
