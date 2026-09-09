package app.bakhrom.photon.presentation.records

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.DifficultyProgress
import app.bakhrom.photon.domain.model.LevelRecord
import app.bakhrom.photon.domain.usecase.ObserveProgressUseCase
import app.bakhrom.photon.domain.usecase.ObserveSettingsUseCase
import app.bakhrom.photon.domain.usecase.ResetRecordsUseCase
import app.bakhrom.photon.domain.usecase.UpdateSettingsUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class RecordsUiState(
    val difficulty: Difficulty = Difficulty.EASY,
    val records: List<LevelRecord> = emptyList(),
    val solvedCount: Int = 0,
    val totalStars: Int = 0,
    val maxStars: Int = DifficultyProgress.empty(Difficulty.EASY).maxStars
)

@OptIn(ExperimentalCoroutinesApi::class)
class RecordsViewModel(
    observeSettings: ObserveSettingsUseCase,
    observeProgress: ObserveProgressUseCase,
    private val updateSettings: UpdateSettingsUseCase,
    private val resetRecords: ResetRecordsUseCase
) : ViewModel() {

    val state: StateFlow<RecordsUiState> = observeSettings()
        .map { it.difficulty }
        .flatMapLatest { difficulty ->
            observeProgress(difficulty).map { progress ->
                RecordsUiState(
                    difficulty = difficulty,
                    records = progress.records.values.sortedBy { it.level },
                    solvedCount = progress.solvedCount,
                    totalStars = progress.totalStars,
                    maxStars = progress.maxStars
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecordsUiState())

    fun selectDifficulty(difficulty: Difficulty) = updateSettings.difficulty(difficulty)

    fun reset() = resetRecords(state.value.difficulty)
}
