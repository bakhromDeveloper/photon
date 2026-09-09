package app.bakhrom.photon.presentation.menu

import androidx.lifecycle.viewModelScope
import app.bakhrom.photon.domain.usecase.ObserveProgressUseCase
import app.bakhrom.photon.domain.usecase.ObserveSettingsUseCase
import app.bakhrom.photon.presentation.mvi.MviViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

@OptIn(ExperimentalCoroutinesApi::class)
class MenuViewModel(
    observeSettings: ObserveSettingsUseCase,
    observeProgress: ObserveProgressUseCase
) : MviViewModel<MenuState, MenuIntent, MenuEffect>(MenuState()) {

    init {
        observeSettings()
            .map { it.difficulty }
            .distinctUntilChanged()
            .flatMapLatest { difficulty ->
                observeProgress(difficulty).map { progress ->
                    MenuState(
                        difficulty = difficulty,
                        lastLevel = progress.lastLevel,
                        totalStars = progress.totalStars
                    )
                }
            }
            .onEach { next -> reduce { next } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: MenuIntent) {
        when (intent) {
            MenuIntent.Play -> emit(MenuEffect.OpenGame(currentState.lastLevel))
            MenuIntent.OpenLevels -> emit(MenuEffect.OpenLevels)
            MenuIntent.OpenRecords -> emit(MenuEffect.OpenRecords)
            MenuIntent.OpenSettings -> emit(MenuEffect.OpenSettings)
            MenuIntent.OpenAbout -> emit(MenuEffect.OpenAbout)
        }
    }
}
