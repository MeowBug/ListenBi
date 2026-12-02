package app.cat.listen.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import app.cat.listen.data.preferences.AppThemeMode

@Composable
fun ListenBiTheme(
    themeMode: AppThemeMode = AppThemeMode.DEFAULT,
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.DEFAULT -> isSystemInDarkTheme()
        AppThemeMode.NIGHT -> true
    }
    val colorScheme = when {
        dynamicColor && themeMode == AppThemeMode.DEFAULT && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ListenBiTypography,
        shapes = ListenBiShapes,
        content = content
    )
}
