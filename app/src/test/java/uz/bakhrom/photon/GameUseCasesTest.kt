package uz.bakhrom.photon

import uz.bakhrom.photon.data.generator.PathPuzzleGenerator
import uz.bakhrom.photon.domain.model.Cell
import uz.bakhrom.photon.domain.model.Difficulty
import uz.bakhrom.photon.domain.model.Direction
import uz.bakhrom.photon.domain.model.PieceType
import uz.bakhrom.photon.domain.usecase.GenerateLevelUseCase
import uz.bakhrom.photon.domain.usecase.RateLevelUseCase
import uz.bakhrom.photon.domain.usecase.RevealHintUseCase
import uz.bakhrom.photon.domain.usecase.RotatePointerUseCase
import uz.bakhrom.photon.domain.usecase.TraceBeamUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameUseCasesTest {

    private val generateLevel = GenerateLevelUseCase(PathPuzzleGenerator())
    private val traceBeam = TraceBeamUseCase()
    private val rotatePointer = RotatePointerUseCase()
    private val revealHint = RevealHintUseCase()
    private val rateLevel = RateLevelUseCase()

    @Test
    fun `rotating a pointer turns it clockwise`() {
        val cells = listOf(Cell(PieceType.POINTER, Direction.UP))
        val rotated = rotatePointer(cells, 0)
        assertNotNull(rotated)
        assertEquals(Direction.RIGHT, rotated!![0].dir)
    }

    @Test
    fun `rotating an empty cell changes nothing`() {
        val cells = listOf(Cell(PieceType.EMPTY), Cell(PieceType.BLOCK))
        assertNull(rotatePointer(cells, 0))
        assertNull(rotatePointer(cells, 1))
        assertNull(rotatePointer(cells, 5))
    }

    @Test
    fun `applying hints repeatedly always solves the level`() {
        val puzzle = generateLevel(7, Difficulty.MEDIUM)
        var cells = puzzle.start
        var guard = 0
        while (!traceBeam(puzzle, cells).solved && guard++ < 200) {
            val hint = revealHint(puzzle, cells) ?: break
            cells = hint.cells
        }
        assertTrue("hints did not solve the level", traceBeam(puzzle, cells).solved)
    }

    @Test
    fun `hint returns null once the solution is in place`() {
        val puzzle = generateLevel(3, Difficulty.EASY)
        assertNull(revealHint(puzzle, puzzle.solution))
    }

    @Test
    fun `star rating follows the move count`() {
        assertEquals(3, rateLevel(10, 10))
        assertEquals(3, rateLevel(8, 10))
        assertEquals(2, rateLevel(15, 10))
        assertEquals(1, rateLevel(30, 10))
    }

    @Test
    fun `beam stops instead of looping forever`() {
        val puzzle = generateLevel(5, Difficulty.HARD)
        val reversed = puzzle.solution.map {
            if (it.type == PieceType.POINTER) it.copy(dir = it.dir.opposite) else it
        }
        val trace = traceBeam(puzzle, reversed)
        assertTrue("trace should be bounded", trace.cells.size <= puzzle.rows * puzzle.cols * 4)
    }
}
