package app.bakhrom.photon.presentation.game

import androidx.compose.ui.geometry.Offset
import app.bakhrom.photon.domain.model.Direction
import app.bakhrom.photon.domain.model.Puzzle
import kotlin.math.min

/**
 * Kanvas o'lchamidan kelib chiqib maydon, emitter va lampochka joyini hisoblaydi.
 * Emitter + panel + lampochka bitta blok sifatida vertikal markazlashtiriladi.
 */
class BoardGeometry(
    val width: Float,
    val height: Float,
    val rows: Int,
    val cols: Int,
    val sourceCol: Int,
    val bulbCol: Int
) {
    private val sidePadding = width * 0.06f
    private val verticalMargin = height * 0.02f

    /** Blokning maydondan tashqari qismi katak o'lchamining shuncha barobari. */
    private val extraCells = 3.27f

    val gridSize: Float = min(
        width - 2f * sidePadding,
        (height - 2f * verticalMargin) / (1f + extraCells / cols)
    ).coerceAtLeast(1f)

    val cell: Float = gridSize / cols
    val panelPad: Float = cell * 0.30f
    val emitterRadius: Float = cell * 0.56f
    val bulbRadius: Float = cell * 0.60f

    private val assemblyHeight: Float =
        emitterRadius * 2.3f + panelPad * 2f + gridSize + bulbRadius * 2.3f

    val gridLeft: Float = (width - gridSize) / 2f
    val gridTop: Float = verticalMargin +
        ((height - 2f * verticalMargin - assemblyHeight) / 2f).coerceAtLeast(0f) +
        emitterRadius * 2.3f + panelPad

    val gridRight: Float get() = gridLeft + gridSize
    val gridBottom: Float get() = gridTop + gridSize

    val panelLeft: Float get() = gridLeft - panelPad
    val panelTop: Float get() = gridTop - panelPad
    val panelSize: Float get() = gridSize + panelPad * 2f
    val panelCorner: Float get() = cell * 0.42f

    val emitterCenter: Offset = Offset(
        x = gridLeft + (sourceCol + 0.5f) * cell,
        y = gridTop - panelPad - emitterRadius * 1.15f
    )

    val bulbCenter: Offset = Offset(
        x = gridLeft + (bulbCol + 0.5f) * cell,
        y = gridTop + gridSize + panelPad + bulbRadius * 1.15f
    )

    val boardCenter: Offset get() = Offset(gridLeft + gridSize / 2f, gridTop + gridSize / 2f)

    fun center(index: Int): Offset = Offset(
        x = gridLeft + (index % cols + 0.5f) * cell,
        y = gridTop + (index / cols + 0.5f) * cell
    )

    fun step(dir: Direction, amount: Float): Offset = Offset(dir.dx * amount, dir.dy * amount)

    /** Ekrandagi nuqta qaysi katakka tegishli; maydondan tashqarida bo'lsa null. */
    fun cellAt(position: Offset): Int? {
        if (position.x < gridLeft || position.x >= gridRight) return null
        if (position.y < gridTop || position.y >= gridBottom) return null
        val col = ((position.x - gridLeft) / cell).toInt().coerceIn(0, cols - 1)
        val row = ((position.y - gridTop) / cell).toInt().coerceIn(0, rows - 1)
        return row * cols + col
    }

    companion object {
        fun of(width: Float, height: Float, puzzle: Puzzle) = BoardGeometry(
            width = width,
            height = height,
            rows = puzzle.rows,
            cols = puzzle.cols,
            sourceCol = puzzle.sourceCol,
            bulbCol = puzzle.bulbCol
        )
    }
}
