package app.bakhrom.photon.domain.model

/**
 * A single level. [start] is the (shuffled) state the game begins from,
 * [solution] is the matching solution the generator built.
 */
data class Puzzle(
    val index: Int,
    val rows: Int,
    val cols: Int,
    val start: List<Cell>,
    val solution: List<Cell>,
    val sourceCol: Int,
    val bulbCol: Int
) {
    val pointerCount: Int get() = solution.count { it.type == PieceType.POINTER }

    /**
     * Fewest taps needed to reach the solution: pointers only rotate clockwise,
     * so each one costs 0..3 taps.
     */
    val par: Int = solution.indices.sumOf { i ->
        if (solution[i].type != PieceType.POINTER) 0
        else start[i].dir.turnsTo(solution[i].dir)
    }
}
