package app.bakhrom.photon.presentation.levels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.DifficultyProgress
import app.bakhrom.photon.domain.usecase.ObserveProgressUseCase
import app.bakhrom.photon.domain.usecase.ObserveSettingsUseCase
import app.bakhrom.photon.domain.usecase.UpdateSettingsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class LevelsUiState(
    val difficulty: Difficulty = Difficulty.EASY,
    val progress: DifficultyProgress = DifficultyProgress.empty(Difficulty.EASY)
)

@OptIn(ExperimentalCoroutinesApi::class)
class LevelsViewModel(
    observeSettings: ObserveSettingsUseCase,
    observeProgress: ObserveProgressUseCase,
    private val updateSettings: UpdateSettingsUseCase
) : ViewModel() {

    val state: StateFlow<LevelsUiState> = observeSettings()
        .map { it.difficulty }
        .flatMapLatest { difficulty ->
            observeProgress(difficulty).map { LevelsUiState(difficulty, it) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LevelsUiState())

    fun selectDifficulty(difficulty: Difficulty) = updateSettings.difficulty(difficulty)
}
