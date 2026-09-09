package app.bakhrom.photon.domain.usecase

import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.Puzzle
import app.bakhrom.photon.domain.service.PuzzleGenerator

class GenerateLevelUseCase(private val generator: PuzzleGenerator) {
    operator fun invoke(level: Int, difficulty: Difficulty): Puzzle =
        generator.generate(level, difficulty)
}
