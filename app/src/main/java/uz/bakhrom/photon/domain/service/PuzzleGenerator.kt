package uz.bakhrom.photon.domain.service

import uz.bakhrom.photon.domain.model.Difficulty
import uz.bakhrom.photon.domain.model.Puzzle

/** Source of levels. The implementation lives in the data layer. */
interface PuzzleGenerator {
    fun generate(level: Int, difficulty: Difficulty): Puzzle
}
