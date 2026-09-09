package app.bakhrom.photon.presentation.levels

import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.DifficultyProgress
import app.bakhrom.photon.presentation.mvi.MviEffect
import app.bakhrom.photon.presentation.mvi.MviIntent
import app.bakhrom.photon.presentation.mvi.MviState

data class LevelsState(
    val difficulty: Difficulty = Difficulty.EASY,
    val progress: DifficultyProgress = DifficultyProgress.empty(Difficulty.EASY)
) : MviState

sealed interface LevelsIntent : MviIntent {
    data class SelectDifficulty(val difficulty: Difficulty) : LevelsIntent
    data class PlayLevel(val level: Int) : LevelsIntent
}

sealed interface LevelsEffect : MviEffect {
    data class OpenGame(val level: Int) : LevelsEffect
}
