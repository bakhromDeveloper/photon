package uz.bakhrom.photon.domain.usecase

import uz.bakhrom.photon.domain.model.Difficulty
import uz.bakhrom.photon.domain.model.DifficultyProgress
import uz.bakhrom.photon.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow

class ObserveProgressUseCase(private val repository: ProgressRepository) {
    operator fun invoke(difficulty: Difficulty): Flow<DifficultyProgress> =
        repository.observe(difficulty)

    fun snapshot(difficulty: Difficulty): DifficultyProgress = repository.snapshot(difficulty)
}
