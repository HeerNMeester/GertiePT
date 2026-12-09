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
    primary = Color(0xFF2FB36D), // Modern bosgroen voor Dark Mode
    onPrimary = Color(0xFF00390B),
    primaryContainer = Color(0xFF173D28),
    onPrimaryContainer = Color(0xFF7BE3A9),
    secondary = Color(0xFF80CBC4),
    onSecondary = Color(0xFF003731),
    secondaryContainer = Color(0xFF004D40),
    onSecondaryContainer = Color(0xFFB2DFDB),
    tertiary = Color(0xFFFFB74D), // Helder Oranje
    onTertiary = Color(0xFF4E2600),
    background = Color(0xFF0C130F), // Diep bosgroen OLED donker
    onBackground = Color(0xFFF0F4F0), // Kraakhelder witte/lichte tekst
    surface = Color(0xFF141E18), // Verhoogde kaart achtergrond met scherp contrast
    onSurface = Color(0xFFF0F4F0),
    surfaceVariant = Color(0xFF273129), // Hoge contrast kaart achtergrond
    onSurfaceVariant = Color(0xFFC2CBC3), // Goed leesbare secundaire tekst
    surfaceContainer = Color(0xFF18241D),
    surfaceContainerHigh = Color(0xFF283229),
    surfaceContainerHighest = Color(0xFF334035),
    outline = Color(0xFF4C5D4F), // Scherpe randen om kaarten in darkmode
    outlineVariant = Color(0xFF39463B)
)

private val ScoutingLightColorScheme = lightColorScheme(
    primary = Color(0xFF156A3E), // Modern bosgroen
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3F3EA),
    onPrimaryContainer = Color(0xFF0F5130),
    secondary = Color(0xFF00796B), // Teal
    onSecondary = Color.White,
    tertiary = Color(0xFFE65100), // Oranje
    onTertiary = Color.White,
    background = Color(0xFFF4F6F3), // Helder lichte achtergrond
    onBackground = Color(0xFF1A1C1E), // Donkere tekst voor 100% leesbaarheid
    surface = Color.White,
    onSurface = Color(0xFF1A1C1E),
    surfaceVariant = Color(0xFFF0F4F1),
    onSurfaceVariant = Color(0xFF42474E),
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color(0xFFEEF2EC),
    surfaceContainerHighest = Color(0xFFE1E5E2),
    outline = Color(0xFF72777A)
)

@Composable
fun GertieTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Vaste Scouting-identiteit!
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
