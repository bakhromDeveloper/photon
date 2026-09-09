package app.bakhrom.photon.presentation.app

import androidx.lifecycle.viewModelScope
import app.bakhrom.photon.domain.usecase.ObserveSettingsUseCase
import app.bakhrom.photon.domain.usecase.UpdateSettingsUseCase
import app.bakhrom.photon.presentation.mvi.MviViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/**
 * Root screen state: language, theme and difficulty spread from here to the
 * whole app. Changing settings is handled by SettingsViewModel - this holds
 * only the first-launch language gate.
 */
class AppViewModel(
    observeSettings: ObserveSettingsUseCase,
    private val updateSettings: UpdateSettingsUseCase
) : MviViewModel<AppState, AppIntent, Nothing>(AppState()) {

    init {
        observeSettings()
            .onEach { settings -> reduce { copy(settings = settings) } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: AppIntent) {
        when (intent) {
            is AppIntent.SelectLanguage -> updateSettings.language(intent.language)
            AppIntent.ConfirmLanguage -> updateSettings.confirmLanguage()
        }
    }
}
