package app.bakhrom.photon.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * The Material scheme is built from the current game palette, so ripples and
 * controls change straight away when the theme is switched.
 */
@Composable
fun PhotonTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = GameColors.Laser,
            onPrimary = Color(0xFF07120B),
            secondary = GameColors.Idle,
            onSecondary = Color(0xFF07120B),
            tertiary = GameColors.Laser,
            background = GameColors.BgBottom,
            onBackground = GameColors.TextPrimary,
            surface = GameColors.BgTop,
            onSurface = GameColors.TextPrimary,
            surfaceVariant = GameColors.Panel,
            onSurfaceVariant = GameColors.Muted,
            outline = GameColors.Muted
        ),
        typography = Typography,
        content = content
    )
}
