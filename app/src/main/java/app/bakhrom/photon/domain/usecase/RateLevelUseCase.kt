package app.bakhrom.photon.domain.usecase

import app.bakhrom.photon.domain.model.GameRules

/** Yurishlar sonini eng kam mumkin bo'lgani bilan solishtirib yulduz beradi. */
class RateLevelUseCase {
    operator fun invoke(moves: Int, par: Int): Int {
        val target = par.coerceAtLeast(1)
        return when {
            moves <= target -> GameRules.MAX_STARS
            moves <= target * 1.6f -> GameRules.MAX_STARS - 1
            else -> 1
        }
    }
}
