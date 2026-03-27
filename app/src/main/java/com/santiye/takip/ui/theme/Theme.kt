package com.santiye.takip.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Turuncu tema (varsayılan)
private val OrangeLightColors = lightColorScheme(
    primary = Color(0xFFE65100),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE0CC),
    onPrimaryContainer = Color(0xFF5C1900),
    secondary = Color(0xFF8D4E00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDCBE),
    onSecondaryContainer = Color(0xFF2E1500),
    tertiary = Color(0xFF5C6200),
    tertiaryContainer = Color(0xFFE2E96D),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    background = Color(0xFFFFFBFF),
    surface = Color(0xFFFFFBFF),
    surfaceVariant = Color(0xFFF4DED3),
    onSurfaceVariant = Color(0xFF52443D)
)

private val OrangeDarkColors = darkColorScheme(
    primary = Color(0xFFFFB599),
    onPrimary = Color(0xFF5C1900),
    primaryContainer = Color(0xFF823200),
    onPrimaryContainer = Color(0xFFFFDDD0),
    secondary = Color(0xFFFFB87A),
    onSecondary = Color(0xFF4A2800),
    secondaryContainer = Color(0xFF6A3A00),
    onSecondaryContainer = Color(0xFFFFDCBE),
    tertiary = Color(0xFFC6CD52),
    tertiaryContainer = Color(0xFF444B00),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF930006),
    background = Color(0xFF201A17),
    surface = Color(0xFF201A17),
    surfaceVariant = Color(0xFF52443D),
    onSurfaceVariant = Color(0xFFD8C2B9)
)

// Mavi tema
private val BlueLightColors = lightColorScheme(
    primary = Color(0xFF1565C0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E4FF),
    onPrimaryContainer = Color(0xFF001945),
    secondary = Color(0xFF0277BD),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCE5FF),
    tertiary = Color(0xFF006875),
    tertiaryContainer = Color(0xFF97F0FF),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    background = Color(0xFFFAFCFF),
    surface = Color(0xFFFAFCFF),
    surfaceVariant = Color(0xFFDDE3F3),
    onSurfaceVariant = Color(0xFF41484D)
)

private val BlueDarkColors = darkColorScheme(
    primary = Color(0xFFAAC7FF),
    onPrimary = Color(0xFF002E6C),
    primaryContainer = Color(0xFF0046A3),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary = Color(0xFF90CAFF),
    onSecondary = Color(0xFF00344F),
    secondaryContainer = Color(0xFF004C6F),
    tertiary = Color(0xFF4FD8EB),
    tertiaryContainer = Color(0xFF004E59),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF930006),
    background = Color(0xFF1A1C1E),
    surface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFF41484D),
    onSurfaceVariant = Color(0xFFC1C7CE)
)

// Yeşil tema
private val GreenLightColors = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB8F0B4),
    onPrimaryContainer = Color(0xFF002106),
    secondary = Color(0xFF00695C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB2DFDB),
    tertiary = Color(0xFF795548),
    tertiaryContainer = Color(0xFFD7CCC8),
    error = Color(0xFFBA1A1A),
    errorContainer = Color(0xFFFFDAD6),
    background = Color(0xFFF5FFF5),
    surface = Color(0xFFF5FFF5),
    surfaceVariant = Color(0xFFDEE5DA),
    onSurfaceVariant = Color(0xFF42493F)
)

private val GreenDarkColors = darkColorScheme(
    primary = Color(0xFF9DD49A),
    onPrimary = Color(0xFF003910),
    primaryContainer = Color(0xFF1A5E1F),
    onPrimaryContainer = Color(0xFFB8F0B4),
    secondary = Color(0xFF80CBC4),
    onSecondary = Color(0xFF003733),
    secondaryContainer = Color(0xFF004F4A),
    tertiary = Color(0xFFBCAAA4),
    tertiaryContainer = Color(0xFF5D4037),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF930006),
    background = Color(0xFF1A1C19),
    surface = Color(0xFF1A1C19),
    surfaceVariant = Color(0xFF42493F),
    onSurfaceVariant = Color(0xFFC2C9BD)
)

enum class AppTheme { ORANGE, BLUE, GREEN }

@Composable
fun SantiyeTakipTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    appTheme: AppTheme = AppTheme.ORANGE,
    content: @Composable () -> Unit
) {
    val colorScheme = when (appTheme) {
        AppTheme.ORANGE -> if (darkTheme) OrangeDarkColors else OrangeLightColors
        AppTheme.BLUE -> if (darkTheme) BlueDarkColors else BlueLightColors
        AppTheme.GREEN -> if (darkTheme) GreenDarkColors else GreenLightColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}