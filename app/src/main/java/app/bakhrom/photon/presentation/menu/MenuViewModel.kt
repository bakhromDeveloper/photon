package app.bakhrom.photon.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.DifficultyProgress
import app.bakhrom.photon.domain.usecase.ObserveProgressUseCase
import app.bakhrom.photon.domain.usecase.ObserveSettingsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class MenuUiState(
    val difficulty: Difficulty = Difficulty.EASY,
    val lastLevel: Int = 1,
    val totalStars: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class MenuViewModel(
    observeSettings: ObserveSettingsUseCase,
    observeProgress: ObserveProgressUseCase
) : ViewModel() {

    val state: StateFlow<MenuUiState> = observeSettings()
        .map { it.difficulty }
        .flatMapLatest { difficulty ->
            observeProgress(difficulty).map { progress -> difficulty to progress }
        }
        .map { (difficulty, progress) -> progress.toUiState(difficulty) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MenuUiState())

    private fun DifficultyProgress.toUiState(difficulty: Difficulty) = MenuUiState(
        difficulty = difficulty,
        lastLevel = lastLevel,
        totalStars = totalStars
    )
}
