package com.arogyanidhi.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = ArogyaBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF063B73),
    secondary = ArogyaGreen,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDDF7E5),
    onSecondaryContainer = Color(0xFF063B18),
    tertiary = ArogyaAmber,
    onTertiary = Color(0xFF2D2100),
    background = ArogyaBackground,
    onBackground = ArogyaText,
    surface = ArogyaSurface,
    onSurface = ArogyaText,
    surfaceVariant = Color(0xFFE8F1F7),
    onSurfaceVariant = ArogyaMuted,
    outline = Color(0xFFB9C8D3),
    error = Color(0xFFBA1A1A)
)

private val DarkColorScheme = darkColorScheme(
    primary = ArogyaBlueDark,
    onPrimary = Color(0xFF002E5E),
    primaryContainer = Color(0xFF164E85),
    onPrimaryContainer = Color(0xFFD8E9FF),
    secondary = ArogyaGreenDark,
    onSecondary = Color(0xFF00390E),
    secondaryContainer = Color(0xFF1D6E34),
    onSecondaryContainer = Color(0xFFDDF7E5),
    tertiary = Color(0xFFFFD27D),
    background = ArogyaDarkBackground,
    onBackground = Color(0xFFEAF2F8),
    surface = ArogyaDarkSurface,
    onSurface = Color(0xFFEAF2F8),
    surfaceVariant = Color(0xFF263640),
    onSurfaceVariant = Color(0xFFB8C6D0),
    outline = Color(0xFF7F929E)
)

@Composable
fun ArogyaNidhiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
