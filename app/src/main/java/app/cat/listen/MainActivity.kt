package app.cat.listen

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.luminance
import androidx.core.view.WindowCompat
import app.cat.listen.data.preferences.AppThemeMode
import app.cat.listen.data.preferences.ThemePreferencesRepository
import app.cat.listen.player.NotificationPermissionPolicy
import app.cat.listen.player.PlaybackServiceIntentFactory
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
            val notificationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) {
                // No-op: playback still works in-app if the user denies notification permission.
            }
            val openPlayerRequest = remember {
                mutableIntStateOf(if (PlaybackServiceIntentFactory.shouldOpenPlayer(intent)) 1 else 0)
            }
            this.openPlayerRequest = openPlayerRequest
            LaunchedEffect(Unit) {
                if (shouldRequestNotificationPermission()) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            val themeMode by themePreferencesRepository.themeMode.collectAsState(
                initial = AppThemeMode.DEFAULT
            )
            ListenBiTheme(themeMode = themeMode) {
                val useDarkSystemBarIcons = MaterialTheme.colorScheme.surface.luminance() > 0.5f
                SideEffect {
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = useDarkSystemBarIcons
                        isAppearanceLightNavigationBars = useDarkSystemBarIcons
                    }
                }
                ListenBiApp(openPlayerRequest = openPlayerRequest.intValue)
            }
        }
    }

    private fun shouldRequestNotificationPermission(): Boolean {
        return NotificationPermissionPolicy.shouldRequestPostNotificationsPermission(
            permissionGranted = android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.TIRAMISU ||
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }

    private var openPlayerRequest: androidx.compose.runtime.MutableIntState? = null

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (PlaybackServiceIntentFactory.shouldOpenPlayer(intent)) {
            openPlayerRequest?.intValue = (openPlayerRequest?.intValue ?: 0) + 1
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
