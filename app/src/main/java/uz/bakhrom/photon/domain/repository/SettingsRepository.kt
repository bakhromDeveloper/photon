package uz.bakhrom.photon.domain.repository

import uz.bakhrom.photon.domain.model.AccentId
import uz.bakhrom.photon.domain.model.Difficulty
import uz.bakhrom.photon.domain.model.Language
import uz.bakhrom.photon.domain.model.ThemeId
import uz.bakhrom.photon.domain.model.UserSettings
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
