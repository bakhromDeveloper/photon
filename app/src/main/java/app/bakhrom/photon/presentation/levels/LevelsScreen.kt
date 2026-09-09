package app.bakhrom.photon.presentation.levels

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.bakhrom.photon.di.photonViewModel
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.GameRules
import app.bakhrom.photon.presentation.common.ScreenScaffold
import app.bakhrom.photon.presentation.common.SegmentedSelector
import app.bakhrom.photon.presentation.common.StarRow
import app.bakhrom.photon.presentation.common.drawLockIcon
import app.bakhrom.photon.presentation.common.label
import app.bakhrom.photon.presentation.mvi.EffectHandler
import app.bakhrom.photon.presentation.strings.AppStrings
import app.bakhrom.photon.presentation.theme.GameColors

@Composable
fun LevelsRoute(
    strings: AppStrings,
    onBack: () -> Unit,
    onPlayLevel: (Int) -> Unit
) {
    val viewModel: LevelsViewModel = photonViewModel()
    val state by viewModel.state.collectAsState()

    EffectHandler(viewModel.effects) { effect ->
        when (effect) {
            is LevelsEffect.OpenGame -> onPlayLevel(effect.level)
        }
    }

    LevelsScreen(
        strings = strings,
        state = state,
        onBack = onBack,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun LevelsScreen(
    strings: AppStrings,
    state: LevelsState,
    onBack: () -> Unit,
    onIntent: (LevelsIntent) -> Unit
) {
    ScreenScaffold(title = strings.levelsTitle, onBack = onBack) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            SegmentedSelector(
                options = Difficulty.entries,
                selected = state.difficulty,
                label = { it.label(strings) },
                onSelect = { onIntent(LevelsIntent.SelectDifficulty(it)) }
            )
            Spacer(Modifier.height(10.dp))
            Text(text = strings.lockedHint, color = GameColors.TextDim, fontSize = 11.sp)
            Spacer(Modifier.height(14.dp))
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 28.dp)
            ) {
                items((1..GameRules.LEVEL_COUNT).toList()) { level ->
                    LevelTile(
                        level = level,
                        stars = state.progress.stars(level),
                        locked = !state.progress.isUnlocked(level),
                        onClick = { onIntent(LevelsIntent.PlayLevel(level)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelTile(level: Int, stars: Int, locked: Boolean, onClick: () -> Unit) {
    val solved = stars > 0
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .aspectRatio(0.86f)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (solved) {
                    Brush.verticalGradient(
                        listOf(GameColors.Laser.copy(alpha = 0.16f), GameColors.Panel)
                    )
                } else {
                    Brush.verticalGradient(listOf(GameColors.Panel, GameColors.Panel))
                }
            )
            .border(
                width = 1.dp,
                color = when {
                    locked -> GameColors.PanelBorder.copy(alpha = 0.5f)
                    solved -> GameColors.Laser.copy(alpha = 0.55f)
                    else -> GameColors.PanelBorder
                },
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(enabled = !locked, onClick = onClick)
    ) {
        if (locked) {
            Canvas(modifier = Modifier.size(18.dp)) {
                drawLockIcon(GameColors.Muted.copy(alpha = 0.8f))
            }
        } else {
            Text(
                text = "$level",
                color = if (solved) GameColors.TextPrimary else GameColors.IdleBright,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            StarRow(earned = stars, starSize = 9, spacing = 2)
        }
    }
}
