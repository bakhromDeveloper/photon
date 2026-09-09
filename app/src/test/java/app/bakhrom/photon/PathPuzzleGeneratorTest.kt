package app.bakhrom.photon

import app.bakhrom.photon.data.generator.PathPuzzleGenerator
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.GameRules
import app.bakhrom.photon.domain.model.PieceType
import app.bakhrom.photon.domain.service.BeamSimulator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PathPuzzleGeneratorTest {

    private val generator = PathPuzzleGenerator()

    @Test
    fun `every generated level is solvable by its own solution`() {
        forEachLevel { difficulty, level ->
            val puzzle = generator.generate(level, difficulty)
            val trace = BeamSimulator.trace(puzzle, puzzle.solution)
            assertTrue("$difficulty level $level is not solvable", trace.solved)
        }
    }

    @Test
    fun `levels do not start already solved`() {
        forEachLevel { difficulty, level ->
            val puzzle = generator.generate(level, difficulty)
            assertTrue(
                "$difficulty level $level has no pointers",
                puzzle.solution.any { it.type == PieceType.POINTER }
            )
            assertTrue(
                "$difficulty level $level starts solved",
                !BeamSimulator.trace(puzzle, puzzle.start).solved
            )
        }
    }

    @Test
    fun `par is the exact number of clockwise turns needed`() {
        forEachLevel { difficulty, level ->
            val puzzle = generator.generate(level, difficulty)
            assertTrue("$difficulty level $level has par 0", puzzle.par > 0)

            val expected = puzzle.solution.indices.sumOf { i ->
                if (puzzle.solution[i].type != PieceType.POINTER) 0
                else puzzle.start[i].dir.turnsTo(puzzle.solution[i].dir)
            }
            assertEquals(expected, puzzle.par)
        }
    }

    @Test
    fun `board size stays inside the difficulty range`() {
        forEachLevel { difficulty, level ->
            val puzzle = generator.generate(level, difficulty)
            assertTrue(
                "$difficulty level $level size ${puzzle.cols}",
                puzzle.cols in difficulty.minSize..difficulty.maxSize
            )
        }
    }

    @Test
    fun `generation is deterministic`() {
        repeat(10) { i ->
            val a = generator.generate(i + 1, Difficulty.HARD)
            val b = generator.generate(i + 1, Difficulty.HARD)
            assertEquals(a.start, b.start)
            assertEquals(a.solution, b.solution)
            assertEquals(a.sourceCol, b.sourceCol)
            assertEquals(a.bulbCol, b.bulbCol)
        }
    }

    @Test
    fun `difficulties generate different boards`() {
        val easy = generator.generate(30, Difficulty.EASY)
        val hard = generator.generate(30, Difficulty.HARD)
        assertTrue("difficulties produce the same board", easy.cols != hard.cols)
    }

    @Test
    fun `time limit grows with par`() {
        for (difficulty in Difficulty.entries) {
            val short = difficulty.timeLimitMillis(4)
            val long = difficulty.timeLimitMillis(20)
            assertTrue("$difficulty time does not grow", long > short)
            assertTrue("$difficulty time too small", short >= difficulty.timeBaseSec * 1000L)
        }
    }

    private inline fun forEachLevel(block: (Difficulty, Int) -> Unit) {
        for (difficulty in Difficulty.entries) {
            for (level in 1..GameRules.LEVEL_COUNT) block(difficulty, level)
        }
    }
}
