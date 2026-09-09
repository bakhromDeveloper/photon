package app.bakhrom.photon.domain.usecase

import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.repository.ProgressRepository

class ResetRecordsUseCase(private val repository: ProgressRepository) {
    operator fun invoke(difficulty: Difficulty) = repository.reset(difficulty)
}
