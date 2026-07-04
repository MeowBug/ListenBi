package app.cat.listen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import app.cat.listen.ui.navigation.ListenBiApp
import app.cat.listen.ui.theme.ListenBiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ListenBiTheme {
                ListenBiApp()
            }
        }
    }
}
