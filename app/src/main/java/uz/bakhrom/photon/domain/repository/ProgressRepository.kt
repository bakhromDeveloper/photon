package uz.bakhrom.photon.domain.repository

import uz.bakhrom.photon.domain.model.Difficulty
import uz.bakhrom.photon.domain.model.DifficultyProgress
import kotlinx.coroutines.flow.Flow

interface ProgressRepository {
    fun observe(difficulty: Difficulty): Flow<DifficultyProgress>
    fun snapshot(difficulty: Difficulty): DifficultyProgress

    fun setLastLevel(difficulty: Difficulty, level: Int)
    fun saveResult(difficulty: Difficulty, level: Int, moves: Int, stars: Int)
    fun reset(difficulty: Difficulty)
}
