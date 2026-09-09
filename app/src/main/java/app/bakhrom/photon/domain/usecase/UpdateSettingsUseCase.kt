package app.bakhrom.photon.domain.usecase

import app.bakhrom.photon.domain.model.AccentId
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.Language
import app.bakhrom.photon.domain.model.ThemeId
import app.bakhrom.photon.domain.repository.FeedbackPlayer
import app.bakhrom.photon.domain.repository.SettingsRepository

/**
 * Changes settings. When sound or vibration is toggled the platform service is
 * notified as well.
 */
class UpdateSettingsUseCase(
    private val repository: SettingsRepository,
    private val feedbackPlayer: FeedbackPlayer
) {
    fun language(language: Language) = repository.setLanguage(language)

    fun confirmLanguage() = repository.confirmLanguage()

    fun difficulty(difficulty: Difficulty) = repository.setDifficulty(difficulty)

    fun theme(themeId: ThemeId, accentId: AccentId) = repository.setTheme(themeId, accentId)

    fun accent(accentId: AccentId) = repository.setAccent(accentId)

    fun sound(enabled: Boolean) {
        repository.setSoundEnabled(enabled)
        syncFeedback()
    }

    fun vibration(enabled: Boolean) {
        repository.setVibrationEnabled(enabled)
        syncFeedback()
    }

    private fun syncFeedback() {
        val current = repository.settings.value
        feedbackPlayer.updatePreferences(current.soundEnabled, current.vibrationEnabled)
    }
}
