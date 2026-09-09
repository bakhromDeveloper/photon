package app.bakhrom.photon.data.generator

import app.bakhrom.photon.domain.model.Cell
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.Direction
import app.bakhrom.photon.domain.model.PieceType
import app.bakhrom.photon.domain.model.Puzzle
import app.bakhrom.photon.domain.service.PuzzleGenerator
import kotlin.random.Random

/**
 * Built deterministically from the level number and difficulty: first a
 * non-self-crossing path from the emitter to the bulb is found, then pointers
 * are placed where the path turns. That is why every level is always solvable.
 */
class PathPuzzleGenerator : PuzzleGenerator {

    override fun generate(level: Int, difficulty: Difficulty): Puzzle {
        val rnd = Random(level * 7919L + 104729L + difficulty.ordinal * 31337L)
        val size = difficulty.sizeFor(level)
        val rows = size
        val cols = size
        val sourceCol = rnd.nextInt(cols)
        val bulbCol = rnd.nextInt(cols)
        val goalIndex = (rows - 1) * cols + bulbCol

        var minLen = maxOf(rows + cols, (rows * cols) / 2)
        var path: List<Int>? = null
        while (path == null && minLen >= 2) {
            path = findPath(rows, cols, sourceCol, goalIndex, minLen, rnd)
            minLen -= 2
        }
        val route = path ?: listOf(sourceCol, goalIndex)

        val solution = MutableList(rows * cols) { Cell(PieceType.EMPTY) }
        var incoming = Direction.DOWN
        for (i in route.indices) {
            val outgoing = if (i < route.lastIndex) {
                directionBetween(route[i], route[i + 1], cols)
            } else {
                Direction.DOWN
            }
            if (outgoing != incoming || rnd.nextDouble() < difficulty.straightChance) {
                solution[route[i]] = Cell(PieceType.POINTER, outgoing)
            }
            incoming = outgoing
        }

        // A few cells off the path become blocks.
        val routeSet = route.toSet()
        val free = (0 until rows * cols).filter { it !in routeSet }.shuffled(rnd)
        val blockCount = minOf(level / difficulty.blockStep, free.size / 4)
        for (i in 0 until blockCount) {
            solution[free[i]] = Cell(PieceType.BLOCK)
        }

        val scrambled = solution.toMutableList()
        val pointerIndices = solution.indices.filter { solution[it].type == PieceType.POINTER }
        for (i in pointerIndices) {
            scrambled[i] = solution[i].copy(dir = Direction.entries[rnd.nextInt(4)])
        }
        // Make sure the level does not start out already solved.
        if (pointerIndices.isNotEmpty() && pointerIndices.all { scrambled[it] == solution[it] }) {
            val i = pointerIndices[rnd.nextInt(pointerIndices.size)]
            scrambled[i] = scrambled[i].copy(dir = scrambled[i].dir.rotatedCw())
        }

        return Puzzle(
            index = level,
            rows = rows,
            cols = cols,
            start = scrambled,
            solution = solution,
            sourceCol = sourceCol,
            bulbCol = bulbCol
        )
    }

    private fun directionBetween(from: Int, to: Int, cols: Int): Direction {
        val dr = to / cols - from / cols
        val dc = to % cols - from % cols
        return Direction.entries.first { it.dx == dc && it.dy == dr }
    }

    private fun findPath(
        rows: Int,
        cols: Int,
        start: Int,
        goal: Int,
        minLen: Int,
        rnd: Random
    ): List<Int>? {
        val visited = BooleanArray(rows * cols)
        val path = ArrayList<Int>()
        var budget = 120_000

        fun neighbours(index: Int): List<Int> {
            val r = index / cols
            val c = index % cols
            val out = ArrayList<Int>(4)
            for (d in Direction.entries) {
                val nr = r + d.dy
                val nc = c + d.dx
                if (nr in 0 until rows && nc in 0 until cols) out += nr * cols + nc
            }
            return out.shuffled(rnd)
        }

        fun dfs(current: Int): Boolean {
            if (budget-- <= 0) return false
            if (current == goal) return path.size >= minLen
            for (next in neighbours(current)) {
                if (visited[next]) continue
                visited[next] = true
                path += next
                if (dfs(next)) return true
                path.removeAt(path.lastIndex)
                visited[next] = false
            }
            return false
        }

        visited[start] = true
        path += start
        return if (dfs(start)) path.toList() else null
    }
}
