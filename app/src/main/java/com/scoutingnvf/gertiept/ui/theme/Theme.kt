package com.scoutingnvf.gertiept.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF00390A),
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = Color(0xFF80CBC4),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFE1E2E1)
)

private val ScoutingLightColorScheme = lightColorScheme(
    primary = Color(0xFF2E7D32), // Scouting Groen
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF1B5E20),
    secondary = Color(0xFF00796B), // Teal
    onSecondary = Color.White,
    tertiary = Color(0xFFE65100), // Oranje
    onTertiary = Color.White,
    background = Color(0xFFF8F9FA), // Helder lichte achtergrond
    onBackground = Color(0xFF1A1C1E), // Donkere tekst voor 100% leesbaarheid
    surface = Color.White,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFF0F4F1),
    onSurfaceVariant = Color(0xFF42474E),
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFF2F5F3),
    surfaceContainerHighest = Color(0xFFE1E5E2),
    outline = Color(0xFF72777A)
)

@Composable
fun GertieTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true, // Material You Dynamic Color ingeschakeld!
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> ScoutingLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
