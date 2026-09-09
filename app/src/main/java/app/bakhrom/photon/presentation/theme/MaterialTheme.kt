package app.bakhrom.photon.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Material sxemasi joriy o'yin palitrasidan quriladi, shuning uchun mavzu
 * almashganda ripple va boshqaruv elementlari ham darhol o'zgaradi.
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
