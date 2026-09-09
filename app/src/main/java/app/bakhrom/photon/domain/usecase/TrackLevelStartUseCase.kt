package app.bakhrom.photon.domain.usecase

import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.repository.ProgressRepository

/** Remembers which level the user stopped at. */
class TrackLevelStartUseCase(private val repository: ProgressRepository) {
    operator fun invoke(difficulty: Difficulty, level: Int) {
        repository.setLastLevel(difficulty, level)
    }
}
