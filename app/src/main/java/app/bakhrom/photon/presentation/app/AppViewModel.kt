package app.bakhrom.photon.presentation.app

import androidx.lifecycle.ViewModel
import app.bakhrom.photon.domain.model.AccentId
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.Language
import app.bakhrom.photon.domain.model.ThemeId
import app.bakhrom.photon.domain.model.UserSettings
import app.bakhrom.photon.domain.usecase.ObserveSettingsUseCase
import app.bakhrom.photon.domain.usecase.UpdateSettingsUseCase
import app.bakhrom.photon.presentation.theme.Palettes
import kotlinx.coroutines.flow.StateFlow

/**
 * Butun ilova uchun umumiy sozlamalar holati: til, mavzu, qiyinlik,
 * ovoz va tebranish. Ildiz ekrani ham, sozlamalar ekrani ham shundan foydalanadi.
 */
class AppViewModel(
    observeSettings: ObserveSettingsUseCase,
    private val updateSettings: UpdateSettingsUseCase
) : ViewModel() {

    val settings: StateFlow<UserSettings> = observeSettings()

    fun selectLanguage(language: Language) = updateSettings.language(language)

    fun confirmLanguage() = updateSettings.confirmLanguage()

    fun selectDifficulty(difficulty: Difficulty) = updateSettings.difficulty(difficulty)

    /** Mavzu almashganda urg'u rangi ham shu mavzuning standartiga qaytadi. */
    fun selectTheme(themeId: ThemeId) =
        updateSettings.theme(themeId, Palettes.base(themeId).defaultAccent)

    fun selectAccent(accentId: AccentId) = updateSettings.accent(accentId)

    fun setSoundEnabled(enabled: Boolean) = updateSettings.sound(enabled)

    fun setVibrationEnabled(enabled: Boolean) = updateSettings.vibration(enabled)
}
