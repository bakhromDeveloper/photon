package app.bakhrom.photon.presentation.records

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.bakhrom.photon.di.photonViewModel
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.presentation.common.ConfirmDialog
import app.bakhrom.photon.presentation.common.ScreenScaffold
import app.bakhrom.photon.presentation.common.SecondaryButton
import app.bakhrom.photon.presentation.common.SectionCard
import app.bakhrom.photon.presentation.common.SegmentedSelector
import app.bakhrom.photon.presentation.common.StarRow
import app.bakhrom.photon.presentation.common.label
import app.bakhrom.photon.presentation.strings.AppStrings
import app.bakhrom.photon.presentation.theme.GameColors

@Composable
fun RecordsRoute(strings: AppStrings, onBack: () -> Unit) {
    val viewModel: RecordsViewModel = photonViewModel()
    val state by viewModel.state.collectAsState()
    RecordsScreen(
        strings = strings,
        state = state,
        onBack = onBack,
        onSelectDifficulty = viewModel::selectDifficulty,
        onReset = viewModel::reset
    )
}

@Composable
fun RecordsScreen(
    strings: AppStrings,
    state: RecordsUiState,
    onBack: () -> Unit,
    onSelectDifficulty: (Difficulty) -> Unit,
    onReset: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        ScreenScaffold(title = strings.recordsTitle, onBack = onBack) {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SegmentedSelector(
                    options = Difficulty.entries,
                    selected = state.difficulty,
                    label = { it.label(strings) },
                    onSelect = onSelectDifficulty
                )
                Spacer(Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SummaryCard(
                        value = strings.solvedLevels.format(state.solvedCount),
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        value = strings.totalStars.format(state.totalStars, state.maxStars),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(14.dp))

                if (state.records.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.noRecords,
                            color = GameColors.TextDim,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 20.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        items(state.records) { record ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(GameColors.Panel.copy(alpha = 0.85f))
                                    .border(1.dp, GameColors.PanelBorder, RoundedCornerShape(16.dp))
                                    .padding(horizontal = 16.dp, vertical = 13.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(GameColors.Laser.copy(alpha = 0.15f))
                                ) {
                                    Text(
                                        text = "${record.level}",
                                        color = GameColors.Laser,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.size(14.dp))
                                Text(
                                    text = "${record.moves} ${strings.movesShort}",
                                    color = GameColors.TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                StarRow(earned = record.stars, starSize = 13, spacing = 3)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    SecondaryButton(
                        text = strings.resetRecords,
                        onClick = { confirmReset = true },
                        accent = GameColors.Danger
                    )
                    Spacer(Modifier.height(18.dp))
                }
            }
        }

        if (confirmReset) {
            ConfirmDialog(
                message = strings.resetQuestion,
                confirmText = strings.confirm,
                cancelText = strings.cancel,
                onConfirm = {
                    onReset()
                    confirmReset = false
                },
                onCancel = { confirmReset = false }
            )
        }
    }
}

@Composable
private fun SummaryCard(value: String, modifier: Modifier = Modifier) {
    SectionCard(modifier = modifier, padding = PaddingValues(horizontal = 14.dp, vertical = 16.dp)) {
        Text(
            text = value,
            color = GameColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
