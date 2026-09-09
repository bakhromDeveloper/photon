package app.bakhrom.photon.domain.service

import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.Puzzle

/** Source of levels. The implementation lives in the data layer. */
interface PuzzleGenerator {
    fun generate(level: Int, difficulty: Difficulty): Puzzle
}
