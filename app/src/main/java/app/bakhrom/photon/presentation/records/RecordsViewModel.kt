package app.bakhrom.photon.presentation.records

import androidx.lifecycle.viewModelScope
import app.bakhrom.photon.domain.usecase.ObserveProgressUseCase
import app.bakhrom.photon.domain.usecase.ObserveSettingsUseCase
import app.bakhrom.photon.domain.usecase.ResetRecordsUseCase
import app.bakhrom.photon.domain.usecase.UpdateSettingsUseCase
import app.bakhrom.photon.presentation.mvi.MviViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

@OptIn(ExperimentalCoroutinesApi::class)
class RecordsViewModel(
    observeSettings: ObserveSettingsUseCase,
    observeProgress: ObserveProgressUseCase,
    private val updateSettings: UpdateSettingsUseCase,
    private val resetRecords: ResetRecordsUseCase
) : MviViewModel<RecordsState, RecordsIntent, Nothing>(RecordsState()) {

    init {
        observeSettings()
            .map { it.difficulty }
            .distinctUntilChanged()
            .flatMapLatest { difficulty ->
                observeProgress(difficulty).map { progress ->
                    difficulty to progress
                }
            }
            .onEach { (difficulty, progress) ->
                reduce {
                    copy(
                        difficulty = difficulty,
                        records = progress.records.values.sortedBy { it.level },
                        solvedCount = progress.solvedCount,
                        totalStars = progress.totalStars,
                        maxStars = progress.maxStars
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    override fun onIntent(intent: RecordsIntent) {
        when (intent) {
            is RecordsIntent.SelectDifficulty -> updateSettings.difficulty(intent.difficulty)
            RecordsIntent.ResetRequested -> reduce { copy(confirmingReset = true) }
            RecordsIntent.ResetDismissed -> reduce { copy(confirmingReset = false) }
            RecordsIntent.ResetConfirmed -> {
                resetRecords(currentState.difficulty)
                reduce { copy(confirmingReset = false) }
            }
        }
    }
}
