package app.bakhrom.photon.domain.usecase

import app.bakhrom.photon.domain.model.Cell
import app.bakhrom.photon.domain.model.PieceType

/**
 * Ko'rsatkichni soat yo'nalishi bo'yicha buradi. Katak ko'rsatkich bo'lmasa
 * null qaytadi - bu holda yurish hisoblanmaydi.
 */
class RotatePointerUseCase {
    operator fun invoke(cells: List<Cell>, index: Int): List<Cell>? {
        val cell = cells.getOrNull(index) ?: return null
        if (cell.type != PieceType.POINTER) return null
        return cells.toMutableList().also { it[index] = cell.copy(dir = cell.dir.rotatedCw()) }
    }
}
