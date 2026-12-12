package uz.bakhrom.photon.domain.usecase

import uz.bakhrom.photon.domain.model.Difficulty
import uz.bakhrom.photon.domain.model.Puzzle
import uz.bakhrom.photon.domain.service.PuzzleGenerator

class GenerateLevelUseCase(private val generator: PuzzleGenerator) {
    operator fun invoke(level: Int, difficulty: Difficulty): Puzzle =
        generator.generate(level, difficulty)
}
