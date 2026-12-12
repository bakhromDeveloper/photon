package uz.bakhrom.photon.domain.usecase

import uz.bakhrom.photon.domain.model.Difficulty
import uz.bakhrom.photon.domain.repository.ProgressRepository

class ResetRecordsUseCase(private val repository: ProgressRepository) {
    operator fun invoke(difficulty: Difficulty) = repository.reset(difficulty)
}
