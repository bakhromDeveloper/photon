package uz.bakhrom.photon.presentation.app

import uz.bakhrom.photon.domain.model.Language
import uz.bakhrom.photon.domain.model.UserSettings
import uz.bakhrom.photon.presentation.mvi.MviIntent
import uz.bakhrom.photon.presentation.mvi.MviState

/** Root state: the whole app is drawn from these settings. */
data class AppState(
    val settings: UserSettings = UserSettings()
) : MviState

/** The root only deals with the language gate. */
sealed interface AppIntent : MviIntent {
    data class SelectLanguage(val language: Language) : AppIntent
    data object ConfirmLanguage : AppIntent
}
