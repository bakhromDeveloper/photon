package uz.bakhrom.photon.presentation.settings

import uz.bakhrom.photon.domain.model.AccentId
import uz.bakhrom.photon.domain.model.Difficulty
import uz.bakhrom.photon.domain.model.Language
import uz.bakhrom.photon.domain.model.ThemeId
import uz.bakhrom.photon.domain.model.UserSettings
import uz.bakhrom.photon.presentation.mvi.MviIntent
import uz.bakhrom.photon.presentation.mvi.MviState

data class SettingsState(
    val settings: UserSettings = UserSettings()
) : MviState

sealed interface SettingsIntent : MviIntent {
    data class SelectLanguage(val language: Language) : SettingsIntent
    data class SelectDifficulty(val difficulty: Difficulty) : SettingsIntent
    data class SelectTheme(val themeId: ThemeId) : SettingsIntent
    data class SelectAccent(val accentId: AccentId) : SettingsIntent
    data class SetSound(val enabled: Boolean) : SettingsIntent
    data class SetVibration(val enabled: Boolean) : SettingsIntent
}
