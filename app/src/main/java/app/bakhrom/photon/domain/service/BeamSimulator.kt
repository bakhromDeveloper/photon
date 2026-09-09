package app.bakhrom.photon.domain.service

import app.bakhrom.photon.domain.model.BeamEnd
import app.bakhrom.photon.domain.model.BeamTrace
import app.bakhrom.photon.domain.model.Cell
import app.bakhrom.photon.domain.model.Direction
import app.bakhrom.photon.domain.model.PieceType
import app.bakhrom.photon.domain.model.Puzzle

/**
 * Nurni manbadan boshlab katakma-katak kuzatadi. Har bir (katak, yo'nalish)
 * juftligi bir marta ko'riladi, shuning uchun halqada ham to'xtaydi.
 */
object BeamSimulator {

    fun trace(puzzle: Puzzle, cells: List<Cell>): BeamTrace {
        val rows = puzzle.rows
        val cols = puzzle.cols
        val seen = HashSet<Int>()
        val order = ArrayList<Int>()
        val lit = HashSet<Int>()

        var row = 0
        var col = puzzle.sourceCol
        var dir = Direction.DOWN
        var end = BeamEnd.ESCAPE

        while (true) {
            val index = row * cols + col
            if (!seen.add(index * 4 + dir.ordinal)) {
                end = BeamEnd.LOOP
                break
            }
            val cell = cells[index]
            if (cell.type == PieceType.BLOCK) {
                end = BeamEnd.BLOCKED
                break
            }
            order += index
            if (cell.type == PieceType.POINTER) {
                lit += index
                dir = cell.dir
            }

            val nextRow = row + dir.dy
            val nextCol = col + dir.dx
            if (nextRow !in 0 until rows || nextCol !in 0 until cols) {
                end = if (dir == Direction.DOWN && row == rows - 1 && col == puzzle.bulbCol) {
                    BeamEnd.BULB
                } else {
                    BeamEnd.ESCAPE
                }
                break
            }
            row = nextRow
            col = nextCol
        }

        val bulbLit = end == BeamEnd.BULB
        val totalPointers = cells.count { it.type == PieceType.POINTER }
        return BeamTrace(
            cells = order,
            litPointers = lit,
            end = end,
            endDir = dir,
            bulbLit = bulbLit,
            solved = bulbLit && lit.size == totalPointers
        )
    }
}
