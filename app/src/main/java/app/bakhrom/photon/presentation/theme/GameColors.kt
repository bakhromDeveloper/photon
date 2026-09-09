package app.bakhrom.photon.presentation.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import app.bakhrom.photon.domain.model.ThemeId

/**
 * Joriy mavzuning ranglari. Maydonlar Compose holati bo'lgani uchun
 * [apply] chaqirilganda ularni o'qiydigan barcha ekranlar avtomatik yangilanadi.
 */
object GameColors {
    private val initial = Palettes.base(ThemeId.MIDNIGHT)

    var BgTop by mutableStateOf(initial.bgTop)
        private set
    var BgBottom by mutableStateOf(initial.bgBottom)
        private set
    var Panel by mutableStateOf(initial.panel)
        private set
    var PanelBorder by mutableStateOf(initial.panelBorder)
        private set
    var Bracket by mutableStateOf(initial.bracket)
        private set
    var SocketHi by mutableStateOf(initial.socketHi)
        private set
    var SocketLo by mutableStateOf(initial.socketLo)
        private set
    var SocketRim by mutableStateOf(initial.socketRim)
        private set

    /** Nur va urg'u rangi. */
    var Laser by mutableStateOf(initial.accent)
        private set
    var LaserDeep by mutableStateOf(initial.accentDeep)
        private set
    var Core by mutableStateOf(initial.accentCore)
        private set

    var Idle by mutableStateOf(initial.idle)
        private set
    var IdleBright by mutableStateOf(initial.idleBright)
        private set
    var Muted by mutableStateOf(initial.muted)
        private set
    var TextPrimary by mutableStateOf(initial.textPrimary)
        private set
    var TextDim by mutableStateOf(initial.textDim)
        private set
    var Scrim by mutableStateOf(initial.scrim)
        private set

    // Mavzudan qat'i nazar o'zgarmaydigan ranglar.
    val Gold = Color(0xFFFFC64D)
    val Amber = Color(0xFFFFA53D)
    val Danger = Color(0xFFFF5C5C)

    /** Yangi mavzuni qo'llaydi. Faqat kompozitsiyadan tashqarida chaqirilsin. */
    fun apply(theme: GamePalette) {
        BgTop = theme.bgTop
        BgBottom = theme.bgBottom
        Panel = theme.panel
        PanelBorder = theme.panelBorder
        Bracket = theme.bracket
        SocketHi = theme.socketHi
        SocketLo = theme.socketLo
        SocketRim = theme.socketRim
        Laser = theme.accent
        LaserDeep = theme.accentDeep
        Core = theme.accentCore
        Idle = theme.idle
        IdleBright = theme.idleBright
        Muted = theme.muted
        TextPrimary = theme.textPrimary
        TextDim = theme.textDim
        Scrim = theme.scrim
    }
}
