package app.bakhrom.photon.domain.usecase

import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.DifficultyProgress
import app.bakhrom.photon.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow

class ObserveProgressUseCase(private val repository: ProgressRepository) {
    operator fun invoke(difficulty: Difficulty): Flow<DifficultyProgress> =
        repository.observe(difficulty)

    fun snapshot(difficulty: Difficulty): DifficultyProgress = repository.snapshot(difficulty)
}
