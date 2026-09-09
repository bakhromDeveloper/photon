package app.bakhrom.photon.presentation.settings

import app.bakhrom.photon.domain.model.AccentId
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.Language
import app.bakhrom.photon.domain.model.ThemeId
import app.bakhrom.photon.domain.model.UserSettings
import app.bakhrom.photon.presentation.mvi.MviIntent
import app.bakhrom.photon.presentation.mvi.MviState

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
