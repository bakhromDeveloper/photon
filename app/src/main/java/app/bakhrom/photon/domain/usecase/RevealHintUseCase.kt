package app.bakhrom.photon.domain.usecase

import app.bakhrom.photon.domain.model.Cell
import app.bakhrom.photon.domain.model.PieceType
import app.bakhrom.photon.domain.model.Puzzle
import kotlin.math.abs

data class Hint(val index: Int, val cells: List<Cell>)

/** Puts the wrong pointer closest to the emitter into its correct position. */
class RevealHintUseCase {
    operator fun invoke(puzzle: Puzzle, cells: List<Cell>): Hint? {
        val solution = puzzle.solution
        val index = cells.indices
            .filter { solution[it].type == PieceType.POINTER && cells[it].dir != solution[it].dir }
            .minByOrNull { it / puzzle.cols + abs(it % puzzle.cols - puzzle.sourceCol) }
            ?: return null
        val updated = cells.toMutableList().also { it[index] = solution[index] }
        return Hint(index, updated)
    }
}
