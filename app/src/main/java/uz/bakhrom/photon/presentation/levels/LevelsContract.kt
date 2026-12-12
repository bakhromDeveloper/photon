package uz.bakhrom.photon.presentation.levels

import uz.bakhrom.photon.domain.model.Difficulty
import uz.bakhrom.photon.domain.model.DifficultyProgress
import uz.bakhrom.photon.presentation.mvi.MviEffect
import uz.bakhrom.photon.presentation.mvi.MviIntent
import uz.bakhrom.photon.presentation.mvi.MviState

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
