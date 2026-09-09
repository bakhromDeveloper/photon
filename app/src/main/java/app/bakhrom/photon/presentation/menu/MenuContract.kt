package app.bakhrom.photon.presentation.menu

import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.presentation.mvi.MviEffect
import app.bakhrom.photon.presentation.mvi.MviIntent
import app.bakhrom.photon.presentation.mvi.MviState

data class MenuState(
    val difficulty: Difficulty = Difficulty.EASY,
    val lastLevel: Int = 1,
    val totalStars: Int = 0
) : MviState {
    /** Past level one the menu offers "continue" instead of "play". */
    val canContinue: Boolean get() = lastLevel > 1
}

sealed interface MenuIntent : MviIntent {
    data object Play : MenuIntent
    data object OpenLevels : MenuIntent
    data object OpenRecords : MenuIntent
    data object OpenSettings : MenuIntent
    data object OpenAbout : MenuIntent
}

sealed interface MenuEffect : MviEffect {
    /** Which level to start from is decided by the menu state. */
    data class OpenGame(val level: Int) : MenuEffect
    data object OpenLevels : MenuEffect
    data object OpenRecords : MenuEffect
    data object OpenSettings : MenuEffect
    data object OpenAbout : MenuEffect
}
