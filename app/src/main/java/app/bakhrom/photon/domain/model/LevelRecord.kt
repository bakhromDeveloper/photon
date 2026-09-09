package app.bakhrom.photon.domain.model

/** Bosqich natijasi: eng kam yurish va olingan yulduzlar. */
data class LevelRecord(val level: Int, val moves: Int, val stars: Int)

/** Bitta qiyinlikdagi barcha progress. */
data class DifficultyProgress(
    val difficulty: Difficulty,
    val unlockedLevel: Int,
    val lastLevel: Int,
    val records: Map<Int, LevelRecord>
) {
    val solvedCount: Int get() = records.size
    val totalStars: Int get() = records.values.sumOf { it.stars }
    val maxStars: Int get() = GameRules.LEVEL_COUNT * GameRules.MAX_STARS

    fun bestMoves(level: Int): Int = records[level]?.moves ?: 0
    fun stars(level: Int): Int = records[level]?.stars ?: 0
    fun isUnlocked(level: Int): Boolean = level <= unlockedLevel

    companion object {
        fun empty(difficulty: Difficulty) = DifficultyProgress(difficulty, 1, 1, emptyMap())
    }
}
