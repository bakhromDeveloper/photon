package app.bakhrom.photon.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.bakhrom.photon.domain.model.BeamTrace
import app.bakhrom.photon.domain.model.Cell
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.FeedbackCue
import app.bakhrom.photon.domain.model.GameRules
import app.bakhrom.photon.domain.model.GameStatus
import app.bakhrom.photon.domain.model.PieceType
import app.bakhrom.photon.domain.model.Puzzle
import app.bakhrom.photon.domain.repository.FeedbackPlayer
import app.bakhrom.photon.domain.usecase.GenerateLevelUseCase
import app.bakhrom.photon.domain.usecase.ObserveProgressUseCase
import app.bakhrom.photon.domain.usecase.RateLevelUseCase
import app.bakhrom.photon.domain.usecase.RevealHintUseCase
import app.bakhrom.photon.domain.usecase.RotatePointerUseCase
import app.bakhrom.photon.domain.usecase.SaveLevelResultUseCase
import app.bakhrom.photon.domain.usecase.TraceBeamUseCase
import app.bakhrom.photon.domain.usecase.TrackLevelStartUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Bitta bosqichning ekranga tayyor holati. */
data class GameUiState(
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
    /** Taxta qayta qurilganda oshadi - animatsiyalarni tiklash uchun. */
    val epoch: Int
) {
    val pointerCount: Int get() = cells.count { it.type == PieceType.POINTER }
    val litPointers: Int get() = trace.litPointers.size
    val progress: Float get() = if (pointerCount == 0) 0f else litPointers.toFloat() / pointerCount
    val timeFraction: Float
        get() = if (timeLimitMs <= 0L) 0f else (remainingMs.toFloat() / timeLimitMs).coerceIn(0f, 1f)
    val solved: Boolean get() = status == GameStatus.SOLVED
    val hasNextLevel: Boolean get() = level < GameRules.LEVEL_COUNT
}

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
) : ViewModel() {

    private val _state = MutableStateFlow(buildState(level, epoch = 0))
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    /** Oxirgi maslahat ko'rsatgan katak - UI animatsiyani shundan biladi. */
    private val _hintedIndex = MutableStateFlow<Int?>(null)
    val hintedIndex: StateFlow<Int?> = _hintedIndex.asStateFlow()

    private var timerJob: Job? = null
    private var timerEnabled = true

    init {
        trackLevelStart(difficulty, level)
        startTimer()
    }

    fun setTimerRunning(running: Boolean) {
        timerEnabled = running
        if (running) startTimer() else stopTimer()
    }

    fun rotate(index: Int) {
        val current = _state.value
        if (current.status != GameStatus.PLAYING) return
        val updated = rotatePointer(current.cells, index) ?: return
        val litBefore = current.litPointers
        val next = current.withCells(updated, moves = current.moves + 1)
        _state.value = next
        feedbackPlayer.play(
            if (next.litPointers > litBefore) FeedbackCue.CONNECT else FeedbackCue.ROTATE
        )
        finishIfSolved(next)
    }

    fun hint() {
        val current = _state.value
        if (current.status != GameStatus.PLAYING) return
        val hint = revealHint(current.puzzle, current.cells) ?: return
        val next = current.withCells(hint.cells, moves = current.moves + 1)
        _state.value = next
        _hintedIndex.value = hint.index
        feedbackPlayer.play(FeedbackCue.CONNECT)
        finishIfSolved(next)
    }

    fun consumeHint() {
        _hintedIndex.value = null
    }

    fun restart() {
        val current = _state.value
        _state.value = current.copy(
            cells = current.puzzle.start,
            trace = traceBeam(current.puzzle, current.puzzle.start),
            moves = 0,
            status = GameStatus.PLAYING,
            remainingMs = current.timeLimitMs,
            epoch = current.epoch + 1
        )
        startTimer()
    }

    fun replayLevel() = load(_state.value.level)

    fun nextLevel() {
        val current = _state.value
        if (current.hasNextLevel) load(current.level + 1)
    }

    private fun load(level: Int) {
        stopTimer()
        _state.value = buildState(level, _state.value.epoch + 1)
        trackLevelStart(difficulty, level)
        startTimer()
    }

    private fun buildState(level: Int, epoch: Int): GameUiState {
        val puzzle = generateLevel(level, difficulty)
        val limit = difficulty.timeLimitMillis(puzzle.par)
        return GameUiState(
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

    private fun GameUiState.withCells(newCells: List<Cell>, moves: Int) = copy(
        cells = newCells,
        trace = traceBeam(puzzle, newCells),
        moves = moves
    )

    private fun finishIfSolved(state: GameUiState) {
        if (!state.trace.solved) return
        stopTimer()
        val stars = rateLevel(state.moves, state.puzzle.par)
        saveLevelResult(difficulty, state.level, state.moves, stars)
        val best = observeProgress.snapshot(difficulty).bestMoves(state.level)
        _state.value = state.copy(status = GameStatus.SOLVED, stars = stars, bestMoves = best)
        feedbackPlayer.play(FeedbackCue.WIN)
    }

    private fun startTimer() {
        stopTimer()
        if (!timerEnabled || _state.value.status != GameStatus.PLAYING) return
        timerJob = viewModelScope.launch {
            var last = System.currentTimeMillis()
            while (true) {
                delay(TICK_MS)
                val now = System.currentTimeMillis()
                val elapsed = now - last
                last = now
                val current = _state.value
                if (current.status != GameStatus.PLAYING) break
                val remaining = (current.remainingMs - elapsed).coerceAtLeast(0L)
                if (remaining == 0L) {
                    _state.value = current.copy(remainingMs = 0L, status = GameStatus.TIME_UP)
                    feedbackPlayer.play(FeedbackCue.FAIL)
                    break
                }
                _state.value = current.copy(remainingMs = remaining)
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
