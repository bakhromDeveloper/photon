package uz.bakhrom.photon.domain.usecase

import uz.bakhrom.photon.domain.model.Difficulty
import uz.bakhrom.photon.domain.repository.ProgressRepository

/** Remembers which level the user stopped at. */
class TrackLevelStartUseCase(private val repository: ProgressRepository) {
    operator fun invoke(difficulty: Difficulty, level: Int) {
        repository.setLastLevel(difficulty, level)
    }
}
