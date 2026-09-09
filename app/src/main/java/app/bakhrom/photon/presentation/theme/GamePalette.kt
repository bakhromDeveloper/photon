package app.bakhrom.photon.presentation.theme

import androidx.compose.ui.graphics.Color
import app.bakhrom.photon.domain.model.AccentId
import app.bakhrom.photon.domain.model.ThemeId

/** Bitta to'liq palitra: mavzu identifikatorining ekrandagi ko'rinishi. */
data class GamePalette(
    val id: ThemeId,
    val bgTop: Color,
    val bgBottom: Color,
    val panel: Color,
    val panelBorder: Color,
    val bracket: Color,
    val socketHi: Color,
    val socketLo: Color,
    val socketRim: Color,
    val textPrimary: Color,
    val textDim: Color,
    val muted: Color,
    val idle: Color,
    val idleBright: Color,
    val scrim: Color,
    val defaultAccent: AccentId,
    val accent: Color = accentColorOf(defaultAccent)
) {
    val accentDeep: Color get() = accent.darken(0.62f)
    val accentCore: Color get() = accent.lighten(0.88f)
}

fun accentColorOf(accent: AccentId): Color = when (accent) {
    AccentId.MINT -> Color(0xFF25F58C)
    AccentId.CYAN -> Color(0xFF22D3EE)
    AccentId.AZURE -> Color(0xFF4C8DFF)
    AccentId.VIOLET -> Color(0xFFA855F7)
    AccentId.MAGENTA -> Color(0xFFF0479E)
    AccentId.CORAL -> Color(0xFFFF6B4A)
    AccentId.AMBER -> Color(0xFFFFB020)
    AccentId.LIME -> Color(0xFFA3E635)
}

private fun Color.darken(factor: Float) =
    Color(red * factor, green * factor, blue * factor, alpha)

private fun Color.lighten(factor: Float) = Color(
    red = red + (1f - red) * factor,
    green = green + (1f - green) * factor,
    blue = blue + (1f - blue) * factor,
    alpha = alpha
)

object Palettes {

    private val midnight = GamePalette(
        id = ThemeId.MIDNIGHT,
        bgTop = Color(0xFF0B1120),
        bgBottom = Color(0xFF04070C),
        panel = Color(0xFF0C1421),
        panelBorder = Color(0xFF1E2C42),
        bracket = Color(0xFF3E5876),
        socketHi = Color(0xFF1E2938),
        socketLo = Color(0xFF0A1018),
        socketRim = Color(0xFF2E3F55),
        textPrimary = Color(0xFFE3ECF5),
        textDim = Color(0xFF8296AC),
        muted = Color(0xFF5A6C80),
        idle = Color(0xFF7B8FA6),
        idleBright = Color(0xFFA7BACD),
        scrim = Color(0xF2050810),
        defaultAccent = AccentId.MINT
    )

    private val obsidian = GamePalette(
        id = ThemeId.OBSIDIAN,
        bgTop = Color(0xFF131316),
        bgBottom = Color(0xFF000000),
        panel = Color(0xFF121215),
        panelBorder = Color(0xFF2A2A31),
        bracket = Color(0xFF4A4A55),
        socketHi = Color(0xFF232329),
        socketLo = Color(0xFF0C0C0F),
        socketRim = Color(0xFF38383F),
        textPrimary = Color(0xFFF0F0F2),
        textDim = Color(0xFF93939C),
        muted = Color(0xFF64646E),
        idle = Color(0xFF8A8A94),
        idleBright = Color(0xFFB4B4BE),
        scrim = Color(0xF2000000),
        defaultAccent = AccentId.CYAN
    )

    private val deepSea = GamePalette(
        id = ThemeId.DEEP_SEA,
        bgTop = Color(0xFF0A1B26),
        bgBottom = Color(0xFF030C11),
        panel = Color(0xFF0A1E2A),
        panelBorder = Color(0xFF1B3547),
        bracket = Color(0xFF35637D),
        socketHi = Color(0xFF163040),
        socketLo = Color(0xFF061219),
        socketRim = Color(0xFF27485C),
        textPrimary = Color(0xFFDFEEF5),
        textDim = Color(0xFF7CA0B2),
        muted = Color(0xFF547486),
        idle = Color(0xFF79A0B3),
        idleBright = Color(0xFFA6C8D8),
        scrim = Color(0xF203090E),
        defaultAccent = AccentId.AMBER
    )

    private val plum = GamePalette(
        id = ThemeId.PLUM,
        bgTop = Color(0xFF150B22),
        bgBottom = Color(0xFF07030D),
        panel = Color(0xFF180E27),
        panelBorder = Color(0xFF33204A),
        bracket = Color(0xFF6A47A0),
        socketHi = Color(0xFF241634),
        socketLo = Color(0xFF0D0715),
        socketRim = Color(0xFF3D2A57),
        textPrimary = Color(0xFFEDE4F7),
        textDim = Color(0xFFA08DBC),
        muted = Color(0xFF74628E),
        idle = Color(0xFF9A88B4),
        idleBright = Color(0xFFC3B4D8),
        scrim = Color(0xF207030D),
        defaultAccent = AccentId.MAGENTA
    )

    private val ember = GamePalette(
        id = ThemeId.EMBER,
        bgTop = Color(0xFF1A1210),
        bgBottom = Color(0xFF090504),
        panel = Color(0xFF1D1512),
        panelBorder = Color(0xFF3A2A22),
        bracket = Color(0xFF7A5540),
        socketHi = Color(0xFF2A1E19),
        socketLo = Color(0xFF100A08),
        socketRim = Color(0xFF45332A),
        textPrimary = Color(0xFFF5E9E2),
        textDim = Color(0xFFB39A8C),
        muted = Color(0xFF856E62),
        idle = Color(0xFFA88F80),
        idleBright = Color(0xFFCBB4A5),
        scrim = Color(0xF2090504),
        defaultAccent = AccentId.CORAL
    )

    fun base(id: ThemeId): GamePalette = when (id) {
        ThemeId.MIDNIGHT -> midnight
        ThemeId.OBSIDIAN -> obsidian
        ThemeId.DEEP_SEA -> deepSea
        ThemeId.PLUM -> plum
        ThemeId.EMBER -> ember
    }

    fun resolve(id: ThemeId, accent: AccentId): GamePalette =
        base(id).copy(accent = accentColorOf(accent))
}
