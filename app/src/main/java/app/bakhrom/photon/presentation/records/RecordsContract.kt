package app.bakhrom.photon.presentation.records

import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.DifficultyProgress
import app.bakhrom.photon.domain.model.LevelRecord
import app.bakhrom.photon.presentation.mvi.MviIntent
import app.bakhrom.photon.presentation.mvi.MviState

data class RecordsState(
    val difficulty: Difficulty = Difficulty.EASY,
    val records: List<LevelRecord> = emptyList(),
    val solvedCount: Int = 0,
    val totalStars: Int = 0,
    val maxStars: Int = DifficultyProgress.empty(Difficulty.EASY).maxStars,
    /** The confirm dialog is part of the state - the screen keeps no memory. */
    val confirmingReset: Boolean = false
) : MviState {
    val isEmpty: Boolean get() = records.isEmpty()
}

sealed interface RecordsIntent : MviIntent {
    data class SelectDifficulty(val difficulty: Difficulty) : RecordsIntent
    data object ResetRequested : RecordsIntent
    data object ResetConfirmed : RecordsIntent
    data object ResetDismissed : RecordsIntent
}
