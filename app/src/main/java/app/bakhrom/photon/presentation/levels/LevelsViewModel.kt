package app.bakhrom.photon.presentation.levels

import androidx.lifecycle.viewModelScope
import app.bakhrom.photon.domain.usecase.ObserveProgressUseCase
import app.bakhrom.photon.domain.usecase.ObserveSettingsUseCase
import app.bakhrom.photon.domain.usecase.UpdateSettingsUseCase
import app.bakhrom.photon.presentation.mvi.MviViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

@OptIn(ExperimentalCoroutinesApi::class)
class LevelsViewModel(
    observeSettings: ObserveSettingsUseCase,
    observeProgress: ObserveProgressUseCase,
    private val updateSettings: UpdateSettingsUseCase
) : MviViewModel<LevelsState, LevelsIntent, LevelsEffect>(LevelsState()) {

    init {
        observeSettings()
            .map { it.difficulty }
            .distinctUntilChanged()
            .flatMapLatest { difficulty ->
                observeProgress(difficulty).map { LevelsState(difficulty, it) }
            }
            .onEach { next -> reduce { next } }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: LevelsIntent) {
        when (intent) {
            is LevelsIntent.SelectDifficulty -> updateSettings.difficulty(intent.difficulty)
            // Locked levels are never opened - that decision belongs here.
            is LevelsIntent.PlayLevel -> if (currentState.progress.isUnlocked(intent.level)) {
                emit(LevelsEffect.OpenGame(intent.level))
            }
        }
    }
}
