package app.bakhrom.photon.presentation.game

import app.bakhrom.photon.domain.model.BeamTrace
import app.bakhrom.photon.domain.model.Cell
import app.bakhrom.photon.domain.model.GameRules
import app.bakhrom.photon.domain.model.GameStatus
import app.bakhrom.photon.domain.model.PieceType
import app.bakhrom.photon.domain.model.Puzzle
import app.bakhrom.photon.presentation.mvi.MviEffect
import app.bakhrom.photon.presentation.mvi.MviIntent
import app.bakhrom.photon.presentation.mvi.MviState

/** One level, ready to be drawn. */
data class GameState(
    val level: Int,
    val puzzle: Puzzle,
    val cells: List<Cell>,
    val trace: BeamTrace,
    val moves: Int,
    val bestMoves: Int,
    val stars: Int,
    val status: GameStatus,
    val timeLimitMs: Long,
    val remainingMs: Long,
    /** Bumped when the board is rebuilt - resets the animations. */
    val epoch: Int,
    /** Cell the last hint pointed at - the UI animates from this. */
    val hintedIndex: Int? = null
) : MviState {
    val pointerCount: Int get() = cells.count { it.type == PieceType.POINTER }
    val litPointers: Int get() = trace.litPointers.size
    val progress: Float get() = if (pointerCount == 0) 0f else litPointers.toFloat() / pointerCount
    val timeFraction: Float
        get() = if (timeLimitMs <= 0L) 0f else (remainingMs.toFloat() / timeLimitMs).coerceIn(0f, 1f)
    val solved: Boolean get() = status == GameStatus.SOLVED
    val playing: Boolean get() = status == GameStatus.PLAYING
    val hasNextLevel: Boolean get() = level < GameRules.LEVEL_COUNT
}

sealed interface GameIntent : MviIntent {
    data class Rotate(val index: Int) : GameIntent
    data object Hint : GameIntent

    /** The hint animation finished - clear the marker. */
    data object HintShown : GameIntent
    data object Restart : GameIntent
    data object Replay : GameIntent
    data object NextLevel : GameIntent
    data object Exit : GameIntent

    /** The timer stops while the app is in the background. */
    data class SetTimerRunning(val running: Boolean) : GameIntent
}

sealed interface GameEffect : MviEffect {
    data object Exit : GameEffect
}
