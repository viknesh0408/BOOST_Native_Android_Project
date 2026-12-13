package com.boost.classic.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ── Core Palette ─────────────────────────────────────────────────────────────
val InkBrown       = Color(0xFF1A0F05)       // Deep ink for primary text
val WarmBrown      = Color(0xFF5A3015)       // Rich warm brown for headings
val DeepBrown      = Color(0xFF3B1E0A)       // Darkest brown for hero backgrounds
val GoldenYellow   = Color(0xFFE8A833)       // Classic gold accent
val BrightGold     = Color(0xFFFFCB45)       // Highlight gold
val LightCream     = Color(0xFFFFF8E7)       // Off-white warm background
val PaperBeige     = Color(0xFFFFE8A0)       // Folded paper yellow
val PaperLight     = Color(0xFFFFF3CC)       // Light paper surface
val PaperBorder    = Color(0xFFD4AC4E)       // Paper card border
val CardFold       = Color(0xFFEACC7A)       // Crease fold line on paper
val SoftSurface    = Color(0xFFFFFAEE)       // Card surface white

// ── Semantic Colors ───────────────────────────────────────────────────────────
val SuccessGreen   = Color(0xFF2E7D32)
val ErrorRed       = Color(0xFFB3261E)
val AccentOrange   = Color(0xFFBF5700)       // For BOOST shout highlight

// ── Game Table Arena Palette (Classic Cartoon Wood & Parchment) ─────────────
val CartoonWallTop   = Color(0xFFF6DCA8)       // Warm sunlit wall top
val CartoonWallWarm  = Color(0xFFE0AC69)       // Warm golden-amber lower wall
val WoodTableLight   = Color(0xFFC97B39)       // Sunny teak wood table top
val WoodTableMid     = Color(0xFF9F5520)       // Rich carved wood table body
val WoodTableRim     = Color(0xFF5E2C0B)       // Outer wood rail trim
val WoodPlaqueTop    = Color(0xFF7B3D16)       // Wooden plaque & tray top
val WoodPlaqueDeep   = Color(0xFF4A2008)       // Deep espresso wood plaque
val ParchmentCream   = Color(0xFFFFF2CB)       // Classic scroll ribbon & nameplate
val CartoonGreen     = Color(0xFF4CAF1F)       // Glossy cartoon action green

// ── Gradient Helpers ──────────────────────────────────────────────────────────
// Use in Brush.verticalGradient / linearGradient at the call site

private val BoostColorScheme = lightColorScheme(
    primary            = WarmBrown,
    onPrimary          = Color.White,
    primaryContainer   = PaperBeige,
    onPrimaryContainer = InkBrown,
    secondary          = GoldenYellow,
    onSecondary        = InkBrown,
    background         = LightCream,
    onBackground       = InkBrown,
    surface            = SoftSurface,
    onSurface          = InkBrown,
    surfaceVariant     = PaperLight,
    onSurfaceVariant   = WarmBrown,
    error              = ErrorRed,
    onError            = Color.White
)

@Composable
fun BoostTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BoostColorScheme,
        content = content
    )
}
