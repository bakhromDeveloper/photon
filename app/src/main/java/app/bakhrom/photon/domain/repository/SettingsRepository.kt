package app.bakhrom.photon.domain.repository

import app.bakhrom.photon.domain.model.AccentId
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.Language
import app.bakhrom.photon.domain.model.ThemeId
import app.bakhrom.photon.domain.model.UserSettings
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val settings: StateFlow<UserSettings>

    fun setLanguage(language: Language)
    fun confirmLanguage()
    fun setDifficulty(difficulty: Difficulty)
    fun setTheme(themeId: ThemeId, accentId: AccentId)
    fun setAccent(accentId: AccentId)
    fun setSoundEnabled(enabled: Boolean)
    fun setVibrationEnabled(enabled: Boolean)
}
