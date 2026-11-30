package com.boost.classic.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val InkBrown = Color(0xFF29190F)
val WarmBrown = Color(0xFF57351F)
val GoldenYellow = Color(0xFFE7A83E)
val LightCream = Color(0xFFFFF4DB)
val PaperBeige = Color(0xFFFFE9B5)
val PaperBorder = Color(0xFFD9BC7A)
val CardFold = Color(0xFFECD59E)
val SuccessGreen = Color(0xFF2E7D32)
val ErrorRed = Color(0xFFB3261E)
val SoftSurface = Color(0xFFFFF9ED)

private val BoostColorScheme = lightColorScheme(
    primary = WarmBrown,
    onPrimary = Color.White,
    primaryContainer = PaperBeige,
    onPrimaryContainer = InkBrown,
    secondary = GoldenYellow,
    onSecondary = InkBrown,
    background = LightCream,
    onBackground = InkBrown,
    surface = SoftSurface,
    onSurface = InkBrown,
    surfaceVariant = PaperBeige,
    onSurfaceVariant = WarmBrown,
    error = ErrorRed,
    onError = Color.White
)

@Composable
fun BoostTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BoostColorScheme,
        content = content
    )
}
