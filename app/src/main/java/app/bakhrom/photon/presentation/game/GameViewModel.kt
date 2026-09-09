package app.bakhrom.photon.presentation.game

import androidx.lifecycle.viewModelScope
import app.bakhrom.photon.domain.model.Cell
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.FeedbackCue
import app.bakhrom.photon.domain.model.GameStatus
import app.bakhrom.photon.domain.repository.FeedbackPlayer
import app.bakhrom.photon.domain.usecase.GenerateLevelUseCase
import app.bakhrom.photon.domain.usecase.ObserveProgressUseCase
import app.bakhrom.photon.domain.usecase.RateLevelUseCase
import app.bakhrom.photon.domain.usecase.RevealHintUseCase
import app.bakhrom.photon.domain.usecase.RotatePointerUseCase
import app.bakhrom.photon.domain.usecase.SaveLevelResultUseCase
import app.bakhrom.photon.domain.usecase.TraceBeamUseCase
import app.bakhrom.photon.domain.usecase.TrackLevelStartUseCase
import app.bakhrom.photon.presentation.mvi.MviViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class GameViewModel(
    level: Int,
    private val difficulty: Difficulty,
    private val generateLevel: GenerateLevelUseCase,
    private val traceBeam: TraceBeamUseCase,
    private val rotatePointer: RotatePointerUseCase,
    private val revealHint: RevealHintUseCase,
    private val rateLevel: RateLevelUseCase,
    private val saveLevelResult: SaveLevelResultUseCase,
    private val trackLevelStart: TrackLevelStartUseCase,
    private val observeProgress: ObserveProgressUseCase,
    private val feedbackPlayer: FeedbackPlayer
) : MviViewModel<GameState, GameIntent, GameEffect>(
    initialState = createGameState(
        level = level,
        difficulty = difficulty,
        generateLevel = generateLevel,
        traceBeam = traceBeam,
        observeProgress = observeProgress,
        epoch = 0
    )
) {

    private var timerJob: Job? = null
    private var timerEnabled = true

    init {
        trackLevelStart(difficulty, level)
        startTimer()
    }

    override fun onIntent(intent: GameIntent) {
        when (intent) {
            is GameIntent.Rotate -> rotate(intent.index)
            GameIntent.Hint -> hint()
            GameIntent.HintShown -> reduce { copy(hintedIndex = null) }
            GameIntent.Restart -> restart()
            GameIntent.Replay -> load(currentState.level)
            GameIntent.NextLevel -> if (currentState.hasNextLevel) load(currentState.level + 1)
            GameIntent.Exit -> emit(GameEffect.Exit)
            is GameIntent.SetTimerRunning -> setTimerRunning(intent.running)
        }
    }

    private fun setTimerRunning(running: Boolean) {
        timerEnabled = running
        if (running) startTimer() else stopTimer()
    }

    private fun rotate(index: Int) {
        val current = currentState
        if (!current.playing) return
        val updated = rotatePointer(current.cells, index) ?: return
        val litBefore = current.litPointers
        val next = current.withCells(updated, moves = current.moves + 1)
        reduce { next }
        feedbackPlayer.play(
            if (next.litPointers > litBefore) FeedbackCue.CONNECT else FeedbackCue.ROTATE
        )
        finishIfSolved(next)
    }

    private fun hint() {
        val current = currentState
        if (!current.playing) return
        val hint = revealHint(current.puzzle, current.cells) ?: return
        val next = current
            .withCells(hint.cells, moves = current.moves + 1)
            .copy(hintedIndex = hint.index)
        reduce { next }
        feedbackPlayer.play(FeedbackCue.CONNECT)
        finishIfSolved(next)
    }

    private fun restart() {
        reduce {
            copy(
                cells = puzzle.start,
                trace = traceBeam(puzzle, puzzle.start),
                moves = 0,
                status = GameStatus.PLAYING,
                remainingMs = timeLimitMs,
                epoch = epoch + 1,
                hintedIndex = null
            )
        }
        startTimer()
    }

    private fun load(level: Int) {
        stopTimer()
        val epoch = currentState.epoch + 1
        reduce { buildState(level, epoch) }
        trackLevelStart(difficulty, level)
        startTimer()
    }

    private fun buildState(level: Int, epoch: Int): GameState = createGameState(
        level = level,
        difficulty = difficulty,
        generateLevel = generateLevel,
        traceBeam = traceBeam,
        observeProgress = observeProgress,
        epoch = epoch
    )

    private fun GameState.withCells(newCells: List<Cell>, moves: Int) = copy(
        cells = newCells,
        trace = traceBeam(puzzle, newCells),
        moves = moves
    )

    private fun finishIfSolved(state: GameState) {
        if (!state.trace.solved) return
        stopTimer()
        val stars = rateLevel(state.moves, state.puzzle.par)
        saveLevelResult(difficulty, state.level, state.moves, stars)
        val best = observeProgress.snapshot(difficulty).bestMoves(state.level)
        reduce { state.copy(status = GameStatus.SOLVED, stars = stars, bestMoves = best) }
        feedbackPlayer.play(FeedbackCue.WIN)
    }

    private fun startTimer() {
        stopTimer()
        if (!timerEnabled || !currentState.playing) return
        timerJob = viewModelScope.launch {
            var last = System.currentTimeMillis()
            while (true) {
                delay(TICK_MS)
                val now = System.currentTimeMillis()
                val elapsed = now - last
                last = now
                val current = currentState
                if (!current.playing) break
                val remaining = (current.remainingMs - elapsed).coerceAtLeast(0L)
                if (remaining == 0L) {
                    reduce { copy(remainingMs = 0L, status = GameStatus.TIME_UP) }
                    feedbackPlayer.play(FeedbackCue.FAIL)
                    break
                }
                reduce { copy(remainingMs = remaining) }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    override fun onCleared() {
        stopTimer()
        super.onCleared()
    }

    private companion object {
        const val TICK_MS = 100L
    }
}

/**
 * The initial state is needed in the constructor as well as when the level
 * changes, so it lives in a free function usable before the super(...) call.
 */
private fun createGameState(
    level: Int,
    difficulty: Difficulty,
    generateLevel: GenerateLevelUseCase,
    traceBeam: TraceBeamUseCase,
    observeProgress: ObserveProgressUseCase,
    epoch: Int
): GameState {
    val puzzle = generateLevel(level, difficulty)
    val limit = difficulty.timeLimitMillis(puzzle.par)
    return GameState(
        level = level,
        puzzle = puzzle,
        cells = puzzle.start,
        trace = traceBeam(puzzle, puzzle.start),
        moves = 0,
        bestMoves = observeProgress.snapshot(difficulty).bestMoves(level),
        stars = 0,
        status = GameStatus.PLAYING,
        timeLimitMs = limit,
        remainingMs = limit,
        epoch = epoch
    )
}
