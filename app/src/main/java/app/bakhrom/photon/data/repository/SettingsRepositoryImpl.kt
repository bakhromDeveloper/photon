package app.bakhrom.photon.data.repository

import app.bakhrom.photon.data.local.PhotonPreferences
import app.bakhrom.photon.domain.model.AccentId
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.Language
import app.bakhrom.photon.domain.model.ThemeId
import app.bakhrom.photon.domain.model.UserSettings
import app.bakhrom.photon.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsRepositoryImpl(
    private val preferences: PhotonPreferences
) : SettingsRepository {

    private val state = MutableStateFlow(readSettings())

    override val settings: StateFlow<UserSettings> = state.asStateFlow()

    override fun setLanguage(language: Language) {
        preferences.putString(KEY_LANGUAGE, language.code)
        state.update { it.copy(language = language) }
    }

    override fun confirmLanguage() {
        preferences.putBoolean(KEY_LANGUAGE_CHOSEN, true)
        state.update { it.copy(languageChosen = true) }
    }

    override fun setDifficulty(difficulty: Difficulty) {
        preferences.putString(KEY_DIFFICULTY, difficulty.name)
        state.update { it.copy(difficulty = difficulty) }
    }

    override fun setTheme(themeId: ThemeId, accentId: AccentId) {
        preferences.edit {
            putString(KEY_THEME, themeId.name)
            putString(KEY_ACCENT, accentId.name)
        }
        state.update { it.copy(themeId = themeId, accentId = accentId) }
    }

    override fun setAccent(accentId: AccentId) {
        preferences.putString(KEY_ACCENT, accentId.name)
        state.update { it.copy(accentId = accentId) }
    }

    override fun setSoundEnabled(enabled: Boolean) {
        preferences.putBoolean(KEY_SOUND, enabled)
        state.update { it.copy(soundEnabled = enabled) }
    }

    override fun setVibrationEnabled(enabled: Boolean) {
        preferences.putBoolean(KEY_VIBRATION, enabled)
        state.update { it.copy(vibrationEnabled = enabled) }
    }

    private fun readSettings() = UserSettings(
        language = Language.fromCode(preferences.getString(KEY_LANGUAGE)),
        languageChosen = preferences.getBoolean(KEY_LANGUAGE_CHOSEN, false),
        difficulty = enumOrDefault(preferences.getString(KEY_DIFFICULTY), Difficulty.EASY),
        themeId = enumOrDefault(preferences.getString(KEY_THEME), ThemeId.MIDNIGHT),
        accentId = enumOrDefault(preferences.getString(KEY_ACCENT), AccentId.MINT),
        soundEnabled = preferences.getBoolean(KEY_SOUND, true),
        vibrationEnabled = preferences.getBoolean(KEY_VIBRATION, true)
    )

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, default: T): T =
        runCatching { enumValueOf<T>(name ?: "") }.getOrDefault(default)

    private companion object {
        const val KEY_LANGUAGE = "language"
        const val KEY_LANGUAGE_CHOSEN = "language_chosen"
        const val KEY_DIFFICULTY = "difficulty"
        const val KEY_THEME = "theme"
        const val KEY_ACCENT = "accent"
        const val KEY_SOUND = "sound"
        const val KEY_VIBRATION = "vibration"
    }
}
