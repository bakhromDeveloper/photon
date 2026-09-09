package app.bakhrom.photon.domain.service

import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.Puzzle

/** Bosqich qurish manbai. Amalga oshirilishi data qatlamida. */
interface PuzzleGenerator {
    fun generate(level: Int, difficulty: Difficulty): Puzzle
}
