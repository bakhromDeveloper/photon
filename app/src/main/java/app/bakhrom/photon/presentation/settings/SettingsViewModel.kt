package app.bakhrom.photon.presentation.settings

import androidx.lifecycle.viewModelScope
import app.bakhrom.photon.domain.usecase.ObserveSettingsUseCase
import app.bakhrom.photon.domain.usecase.UpdateSettingsUseCase
import app.bakhrom.photon.presentation.mvi.MviViewModel
import app.bakhrom.photon.presentation.theme.Palettes
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class SettingsViewModel(
    observeSettings: ObserveSettingsUseCase,
    private val updateSettings: UpdateSettingsUseCase
) : MviViewModel<SettingsState, SettingsIntent, Nothing>(SettingsState()) {

    init {
        observeSettings()
            .onEach { settings -> reduce { copy(settings = settings) } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.SelectLanguage -> updateSettings.language(intent.language)
            is SettingsIntent.SelectDifficulty -> updateSettings.difficulty(intent.difficulty)
            // Changing the theme also resets the accent to that theme default.
            is SettingsIntent.SelectTheme -> updateSettings.theme(
                intent.themeId,
                Palettes.base(intent.themeId).defaultAccent
            )

            is SettingsIntent.SelectAccent -> updateSettings.accent(intent.accentId)
            is SettingsIntent.SetSound -> updateSettings.sound(intent.enabled)
            is SettingsIntent.SetVibration -> updateSettings.vibration(intent.enabled)
        }
    }
}
