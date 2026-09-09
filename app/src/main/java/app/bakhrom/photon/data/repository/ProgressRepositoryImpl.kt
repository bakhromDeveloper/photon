package app.bakhrom.photon.data.repository

import app.bakhrom.photon.data.local.PhotonPreferences
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.DifficultyProgress
import app.bakhrom.photon.domain.model.GameRules
import app.bakhrom.photon.domain.model.LevelRecord
import app.bakhrom.photon.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Progress ishga tushganda xotiraga yuklanadi va shu yerdan kuzatiladi;
 * yozuvlar bir vaqtning ozida SharedPreferences ga ham tushadi.
 */
class ProgressRepositoryImpl(
    private val preferences: PhotonPreferences
) : ProgressRepository {

    private val states: Map<Difficulty, MutableStateFlow<DifficultyProgress>> =
        Difficulty.entries.associateWith { MutableStateFlow(read(it)) }

    override fun observe(difficulty: Difficulty): Flow<DifficultyProgress> =
        stateOf(difficulty).asStateFlow()

    override fun snapshot(difficulty: Difficulty): DifficultyProgress = stateOf(difficulty).value

    override fun setLastLevel(difficulty: Difficulty, level: Int) {
        preferences.putInt(key(KEY_LAST, difficulty), level)
        val state = stateOf(difficulty)
        state.value = state.value.copy(lastLevel = level)
    }

    override fun saveResult(difficulty: Difficulty, level: Int, moves: Int, stars: Int) {
        val state = stateOf(difficulty)
        val current = state.value
        val previous = current.records[level]
        val bestMoves = if (previous == null) moves else minOf(previous.moves, moves)
        val bestStars = maxOf(previous?.stars ?: 0, stars)
        val unlocked = maxOf(
            current.unlockedLevel,
            (level + 1).coerceAtMost(GameRules.LEVEL_COUNT)
        )

        preferences.edit {
            putInt(levelKey(KEY_BEST, difficulty, level), bestMoves)
            putInt(levelKey(KEY_STARS, difficulty, level), bestStars)
            putInt(key(KEY_UNLOCKED, difficulty), unlocked)
            putInt(key(KEY_LAST, difficulty), level)
        }

        state.value = current.copy(
            unlockedLevel = unlocked,
            lastLevel = level,
            records = current.records + (level to LevelRecord(level, bestMoves, bestStars))
        )
    }

    override fun reset(difficulty: Difficulty) {
        preferences.edit {
            for (level in 1..GameRules.LEVEL_COUNT) {
                remove(levelKey(KEY_BEST, difficulty, level))
                remove(levelKey(KEY_STARS, difficulty, level))
            }
            putInt(key(KEY_UNLOCKED, difficulty), 1)
            putInt(key(KEY_LAST, difficulty), 1)
        }
        stateOf(difficulty).value = DifficultyProgress.empty(difficulty)
    }

    private fun stateOf(difficulty: Difficulty) = states.getValue(difficulty)

    private fun read(difficulty: Difficulty): DifficultyProgress {
        val records = buildMap {
            for (level in 1..GameRules.LEVEL_COUNT) {
                val moves = preferences.getInt(levelKey(KEY_BEST, difficulty, level), 0)
                if (moves > 0) {
                    val stars = preferences.getInt(levelKey(KEY_STARS, difficulty, level), 0)
                    put(level, LevelRecord(level, moves, stars))
                }
            }
        }
        return DifficultyProgress(
            difficulty = difficulty,
            unlockedLevel = preferences.getInt(key(KEY_UNLOCKED, difficulty), 1).coerceAtLeast(1),
            lastLevel = preferences.getInt(key(KEY_LAST, difficulty), 1).coerceAtLeast(1),
            records = records
        )
    }

    private fun key(base: String, difficulty: Difficulty) = base + "_" + difficulty.name

    private fun levelKey(base: String, difficulty: Difficulty, level: Int) =
        key(base, difficulty) + "_" + level

    private companion object {
        const val KEY_UNLOCKED = "unlocked"
        const val KEY_LAST = "last_level"
        const val KEY_BEST = "best"
        const val KEY_STARS = "stars"
    }
}
