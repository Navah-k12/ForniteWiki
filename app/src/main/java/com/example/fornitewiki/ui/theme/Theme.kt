package com.example.fornitewiki.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// La app tiene un diseño oscuro propio. No sigue el tema del sistema ni los colores
// dinámicos: así los textos blancos siempre se leen bien sobre el fondo oscuro.
private val FortniteColorScheme = darkColorScheme(
    primary = FortniteCyan,
    onPrimary = Color.Black,
    secondary = FortniteYellow,
    onSecondary = Color.Black,
    tertiary = FortniteNeonPink,
    onTertiary = Color.White,
    background = FortniteDarkBg,
    onBackground = Color.White,
    surface = FortniteSurface,
    onSurface = Color.White,
    surfaceVariant = FortniteCardBg,
    onSurfaceVariant = Color.LightGray,
    error = FortniteNeonPink
)

@Composable
fun ForniteWikiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FortniteColorScheme,
        typography = Typography,
        content = content
    )
}
