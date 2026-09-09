package app.bakhrom.photon.domain.usecase

import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.repository.ProgressRepository

/** Bosqich yechilganda rekordni saqlaydi va keyingi bosqichni ochadi. */
class SaveLevelResultUseCase(private val repository: ProgressRepository) {
    operator fun invoke(difficulty: Difficulty, level: Int, moves: Int, stars: Int) {
        repository.saveResult(difficulty, level, moves, stars)
    }
}
