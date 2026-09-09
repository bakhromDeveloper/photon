package app.bakhrom.photon.domain.model

/**
 * Bitta bosqich. [start] - o'yin boshlanadigan (aralashtirilgan) holat,
 * [solution] - generator qurgan mos yechim.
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
     * Yechimga yetish uchun eng kam bosish soni: ko'rsatkichlar faqat soat
     * yo'nalishi bo'yicha aylangani uchun har biri uchun 0..3 bosish.
     */
    val par: Int = solution.indices.sumOf { i ->
        if (solution[i].type != PieceType.POINTER) 0
        else start[i].dir.turnsTo(solution[i].dir)
    }
}
