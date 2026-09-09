package app.bakhrom.photon.presentation.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.bakhrom.photon.di.ViewModelFactory
import app.bakhrom.photon.di.photonViewModel
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.GameStatus
import app.bakhrom.photon.presentation.common.IconPill
import app.bakhrom.photon.presentation.common.PrimaryButton
import app.bakhrom.photon.presentation.common.SecondaryButton
import app.bakhrom.photon.presentation.common.drawBackIcon
import app.bakhrom.photon.presentation.common.drawFailMark
import app.bakhrom.photon.presentation.common.drawHintIcon
import app.bakhrom.photon.presentation.common.drawRestartIcon
import app.bakhrom.photon.presentation.common.drawStar
import app.bakhrom.photon.presentation.common.drawSuccessCheck
import app.bakhrom.photon.presentation.common.formatTime
import app.bakhrom.photon.presentation.common.screenBackground
import app.bakhrom.photon.presentation.strings.AppStrings
import app.bakhrom.photon.presentation.theme.GameColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GameRoute(
    strings: AppStrings,
    level: Int,
    difficulty: Difficulty,
    sessionKey: String,
    timerRunning: Boolean,
    onExit: () -> Unit
) {
    val viewModel: GameViewModel = photonViewModel(
        key = sessionKey,
        gameArgs = ViewModelFactory.GameArgs(level, difficulty)
    )
    val state by viewModel.state.collectAsState()
    val hinted by viewModel.hintedIndex.collectAsState()

    LaunchedEffect(timerRunning) { viewModel.setTimerRunning(timerRunning) }

    GameScreen(
        strings = strings,
        state = state,
        hintedIndex = hinted,
        onRotate = viewModel::rotate,
        onHint = viewModel::hint,
        onHintConsumed = viewModel::consumeHint,
        onRestart = viewModel::restart,
        onReplay = viewModel::replayLevel,
        onNext = viewModel::nextLevel,
        onExit = onExit
    )
}

@Composable
fun GameScreen(
    strings: AppStrings,
    state: GameUiState,
    hintedIndex: Int?,
    onRotate: (Int) -> Unit,
    onHint: () -> Unit,
    onHintConsumed: () -> Unit,
    onRestart: () -> Unit,
    onReplay: () -> Unit,
    onNext: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val transition = rememberInfiniteTransition(label = "board")

    val pulse by transition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )
    val flow by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "flow"
    )

    val rotations = remember(state.epoch) {
        state.puzzle.start.map { Animatable(it.dir.angleDegrees) }
    }

    // Maslahat ko'rsatilganda katakni to'g'ri burchakka olib boramiz.
    LaunchedEffect(hintedIndex) {
        val index = hintedIndex ?: return@LaunchedEffect
        rotations.getOrNull(index)?.turnTo(state.cells[index].dir.angleDegrees)
        onHintConsumed()
    }

    Box(modifier = modifier.screenBackground()) {
        Column(modifier = Modifier.fillMaxSize()) {
            GameHeader(state, strings, onExit)
            TimeStrip(state.timeFraction)

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val geometry = remember(constraints, state.puzzle) {
                    BoardGeometry.of(
                        width = constraints.maxWidth.toFloat(),
                        height = constraints.maxHeight.toFloat(),
                        puzzle = state.puzzle
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(geometry, state.epoch) {
                            detectTapGestures { offset ->
                                val index = geometry.cellAt(offset) ?: return@detectTapGestures
                                onRotate(index)
                                scope.launch {
                                    rotations.getOrNull(index)?.let {
                                        it.animateTo(
                                            targetValue = it.value + 90f,
                                            animationSpec = tween(180, easing = FastOutSlowInEasing)
                                        )
                                    }
                                }
                            }
                        }
                ) {
                    drawBoard(
                        geometry = geometry,
                        cells = state.cells,
                        trace = state.trace,
                        angles = rotations.map { it.value },
                        pulse = pulse,
                        flow = flow,
                        progress = state.progress,
                        solved = state.solved
                    )
                }
            }

            Text(
                text = strings.objective,
                color = GameColors.TextDim,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                IconPill(
                    label = strings.restart,
                    icon = { drawRestartIcon(it) },
                    onClick = onRestart
                )
                IconPill(
                    label = strings.hint,
                    icon = { drawHintIcon(it) },
                    onClick = onHint
                )
            }
        }

        AnimatedVisibility(
            visible = state.status == GameStatus.SOLVED,
            enter = fadeIn(tween(240)) + scaleIn(tween(320), initialScale = 0.9f),
            exit = fadeOut(tween(150))
        ) {
            WinOverlay(
                strings = strings,
                state = state,
                pulse = pulse,
                onNext = onNext,
                onReplay = onReplay,
                onExit = onExit
            )
        }

        AnimatedVisibility(
            visible = state.status == GameStatus.TIME_UP,
            enter = fadeIn(tween(240)) + scaleIn(tween(320), initialScale = 0.9f),
            exit = fadeOut(tween(150))
        ) {
            GameOverOverlay(
                strings = strings,
                level = state.level,
                pulse = pulse,
                onRetry = onRestart,
                onExit = onExit
            )
        }
    }
}

// ------------------------------------------------------------------- sarlavha

@Composable
private fun GameHeader(state: GameUiState, strings: AppStrings, onExit: () -> Unit) {
    val urgent = state.timeFraction < 0.25f
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(GameColors.Panel)
                .border(1.dp, GameColors.PanelBorder, RoundedCornerShape(13.dp))
                .clickable(onClick = onExit)
        ) {
            Canvas(modifier = Modifier.size(16.dp)) { drawBackIcon(GameColors.IdleBright) }
        }
        Spacer(Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${strings.levelLabel} %02d".format(state.level),
                color = GameColors.TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = strings.pointersLit.format(state.litPointers, state.pointerCount),
                color = if (state.litPointers == state.pointerCount) {
                    GameColors.Laser
                } else {
                    GameColors.TextDim
                },
                fontSize = 11.sp
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatChip(label = strings.movesLabel, value = state.moves.toString())
            StatChip(
                label = strings.timeLabel,
                value = formatTime(state.remainingMs),
                accent = if (urgent) GameColors.Danger else GameColors.TextPrimary
            )
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, accent: Color = GameColors.TextPrimary) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(GameColors.Panel)
            .border(1.dp, GameColors.PanelBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .widthIn(min = 40.dp)
    ) {
        Text(
            text = label,
            color = GameColors.TextDim,
            fontSize = 9.sp,
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.Medium
        )
        Text(text = value, color = accent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TimeStrip(fraction: Float) {
    val animated by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(260, easing = LinearEasing),
        label = "time"
    )
    val colors = when {
        animated < 0.15f -> listOf(GameColors.Danger, GameColors.Danger)
        animated < 0.35f -> listOf(GameColors.Amber, GameColors.Gold)
        else -> listOf(GameColors.LaserDeep, GameColors.Laser)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(5.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(GameColors.PanelBorder.copy(alpha = 0.7f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(RoundedCornerShape(3.dp))
                .background(Brush.horizontalGradient(colors))
        )
    }
}

// -------------------------------------------------------------- g'alaba oynasi

@Composable
private fun WinOverlay(
    strings: AppStrings,
    state: GameUiState,
    pulse: Float,
    onNext: () -> Unit,
    onReplay: () -> Unit,
    onExit: () -> Unit
) {
    OverlayCard {
        Canvas(modifier = Modifier.size(72.dp)) {
            drawSuccessCheck(GameColors.Laser, GameColors.Core, pulse)
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = strings.levelComplete,
            color = GameColors.Laser,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = strings.solvedIn.format(state.level, state.moves),
            color = GameColors.TextDim,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            repeat(3) { index ->
                val scale = remember { Animatable(0f) }
                LaunchedEffect(Unit) {
                    delay(120L * index)
                    scale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                }
                Canvas(
                    modifier = Modifier
                        .size(34.dp)
                        .graphicsLayer {
                            scaleX = scale.value
                            scaleY = scale.value
                        }
                ) {
                    val earned = index < state.stars
                    drawStar(
                        color = if (earned) GameColors.Gold else GameColors.Muted,
                        filled = earned
                    )
                }
            }
        }
        if (state.bestMoves > 0) {
            Spacer(Modifier.height(14.dp))
            if (state.moves <= state.bestMoves) {
                Text(
                    text = strings.newRecord,
                    color = GameColors.Gold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            } else {
                Text(
                    text = strings.bestFormat.format(state.bestMoves),
                    color = GameColors.TextDim,
                    fontSize = 12.sp
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        if (state.hasNextLevel) {
            PrimaryButton(text = strings.nextLevel, onClick = onNext)
        } else {
            Text(
                text = strings.allLevelsDone,
                color = GameColors.Laser,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            PrimaryButton(text = strings.toLevels, onClick = onExit)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SecondaryButton(
                text = strings.playAgain,
                onClick = onReplay,
                modifier = Modifier.weight(1f)
            )
            SecondaryButton(
                text = strings.levels,
                onClick = onExit,
                modifier = Modifier.weight(1f),
                accent = GameColors.TextDim
            )
        }
    }
}

@Composable
private fun GameOverOverlay(
    strings: AppStrings,
    level: Int,
    pulse: Float,
    onRetry: () -> Unit,
    onExit: () -> Unit
) {
    OverlayCard {
        Canvas(modifier = Modifier.size(72.dp)) {
            drawFailMark(GameColors.Danger, GameColors.Core, pulse)
        }
        Spacer(Modifier.height(18.dp))
        Text(
            text = strings.timeUp,
            color = GameColors.Danger,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = strings.timeUpMessage.format(level),
            color = GameColors.TextDim,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(26.dp))
        PrimaryButton(text = strings.tryAgain, onClick = onRetry)
        Spacer(Modifier.height(10.dp))
        SecondaryButton(text = strings.toLevels, onClick = onExit, accent = GameColors.TextDim)
    }
}

@Composable
private fun OverlayCard(content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GameColors.Scrim)
            .pointerInput(Unit) { detectTapGestures { } },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(28.dp)
                .widthIn(max = 340.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(GameColors.Panel)
                .border(1.dp, GameColors.PanelBorder, RoundedCornerShape(30.dp))
                .padding(horizontal = 24.dp, vertical = 28.dp),
            content = content
        )
    }
}

/** Eng qisqa yo'nalish bo'yicha berilgan burchakka buriladi. */
private suspend fun Animatable<Float, AnimationVector1D>.turnTo(target: Float) {
    var delta = (target - value) % 360f
    if (delta > 180f) delta -= 360f
    if (delta < -180f) delta += 360f
    animateTo(value + delta, tween(240, easing = FastOutSlowInEasing))
}
