package uz.bakhrom.photon.domain.usecase

import uz.bakhrom.photon.domain.model.Difficulty
import uz.bakhrom.photon.domain.repository.ProgressRepository

/** Stores the record when a level is solved and unlocks the next one. */
class SaveLevelResultUseCase(private val repository: ProgressRepository) {
    operator fun invoke(difficulty: Difficulty, level: Int, moves: Int, stars: Int) {
        repository.saveResult(difficulty, level, moves, stars)
    }
}
