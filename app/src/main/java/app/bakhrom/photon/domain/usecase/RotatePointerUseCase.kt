package app.bakhrom.photon.domain.usecase

import app.bakhrom.photon.domain.model.Cell
import app.bakhrom.photon.domain.model.PieceType

/**
 * Rotates a pointer clockwise. Returns null when the cell is not a pointer -
 * in that case the tap does not count as a move.
 */
class RotatePointerUseCase {
    operator fun invoke(cells: List<Cell>, index: Int): List<Cell>? {
        val cell = cells.getOrNull(index) ?: return null
        if (cell.type != PieceType.POINTER) return null
        return cells.toMutableList().also { it[index] = cell.copy(dir = cell.dir.rotatedCw()) }
    }
}
