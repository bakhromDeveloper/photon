package app.bakhrom.photon.presentation.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.bakhrom.photon.di.photonViewModel
import app.bakhrom.photon.domain.model.AccentId
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.Language
import app.bakhrom.photon.domain.model.ThemeId
import app.bakhrom.photon.presentation.common.ScreenScaffold
import app.bakhrom.photon.presentation.common.SectionCard
import app.bakhrom.photon.presentation.common.SegmentedSelector
import app.bakhrom.photon.presentation.common.label
import app.bakhrom.photon.presentation.strings.AppStrings
import app.bakhrom.photon.presentation.theme.GameColors
import app.bakhrom.photon.presentation.theme.Palettes
import app.bakhrom.photon.presentation.theme.accentColorOf

@Composable
fun SettingsRoute(
    strings: AppStrings,
    onBack: () -> Unit
) {
    val viewModel: SettingsViewModel = photonViewModel()
    val state by viewModel.state.collectAsState()
    SettingsScreen(
        strings = strings,
        state = state,
        onBack = onBack,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun SettingsScreen(
    strings: AppStrings,
    state: SettingsState,
    onBack: () -> Unit,
    onIntent: (SettingsIntent) -> Unit
) {
    val settings = state.settings
    ScreenScaffold(title = strings.settings, onBack = onBack) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionCard {
                CardTitle(strings.appearance)
                Spacer(Modifier.height(14.dp))
                FieldLabel(strings.theme)
                Spacer(Modifier.height(10.dp))
                ThemeRow(
                    selected = settings.themeId,
                    strings = strings,
                    onTheme = { onIntent(SettingsIntent.SelectTheme(it)) }
                )
                Spacer(Modifier.height(20.dp))
                FieldLabel(strings.accentColor)
                Spacer(Modifier.height(10.dp))
                AccentRow(
                    selected = settings.accentId,
                    onAccent = { onIntent(SettingsIntent.SelectAccent(it)) }
                )
            }

            SectionCard {
                CardTitle(strings.soundAndFeel)
                Spacer(Modifier.height(6.dp))
                ToggleRow(strings.sound, settings.soundEnabled) { onIntent(SettingsIntent.SetSound(it)) }
                ToggleRow(strings.vibration, settings.vibrationEnabled) { onIntent(SettingsIntent.SetVibration(it)) }
            }

            SectionCard {
                CardTitle(strings.language)
                Spacer(Modifier.height(14.dp))
                Language.entries.forEach { option ->
                    LanguageRow(
                        language = option,
                        selected = option == settings.language,
                        onClick = { onIntent(SettingsIntent.SelectLanguage(option)) }
                    )
                    if (option != Language.entries.last()) Spacer(Modifier.height(8.dp))
                }
            }

            SectionCard {
                CardTitle(strings.difficulty)
                Spacer(Modifier.height(4.dp))
                Text(text = strings.difficultyHint, color = GameColors.TextDim, fontSize = 12.sp)
                Spacer(Modifier.height(14.dp))
                SegmentedSelector(
                    options = Difficulty.entries,
                    selected = settings.difficulty,
                    label = { it.label(strings) },
                    onSelect = { onIntent(SettingsIntent.SelectDifficulty(it)) }
                )
                Spacer(Modifier.height(14.dp))
                DifficultyDetails(strings, settings.difficulty)
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun CardTitle(text: String) {
    Text(
        text = text,
        color = GameColors.TextPrimary,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        color = GameColors.TextDim,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium
    )
}

// ---------------------------------------------------------------------- theme

@Composable
private fun ThemeRow(selected: ThemeId, strings: AppStrings, onTheme: (ThemeId) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ThemeId.entries.forEach { option ->
            ThemeChip(
                themeId = option,
                label = option.label(strings),
                selected = option == selected,
                onClick = { onTheme(option) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ThemeChip(
    themeId: ThemeId,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = Palettes.base(themeId)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.82f)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(palette.bgTop, palette.bgBottom)))
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) GameColors.Laser else palette.panelBorder,
                    shape = RoundedCornerShape(14.dp)
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val pad = w * 0.15f
                val accent = accentColorOf(palette.defaultAccent)
                drawRoundRect(
                    color = palette.panel,
                    topLeft = Offset(pad, pad),
                    size = Size(w - pad * 2, h - pad * 2),
                    cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
                )
                val y = h * 0.5f
                drawLine(
                    color = accent.copy(alpha = 0.30f),
                    start = Offset(pad * 1.8f, y),
                    end = Offset(w - pad * 1.8f, y),
                    strokeWidth = w * 0.22f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = accent,
                    start = Offset(pad * 1.8f, y),
                    end = Offset(w - pad * 1.8f, y),
                    strokeWidth = w * 0.07f,
                    cap = StrokeCap.Round
                )
                drawCircle(color = Color.White, radius = w * 0.05f, center = Offset(w * 0.5f, y))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = if (selected) GameColors.Laser else GameColors.TextDim,
            fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

// -------------------------------------------------------------- accent colour

@Composable
private fun AccentRow(selected: AccentId, onAccent: (AccentId) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        AccentId.entries.forEach { option ->
            val active = option == selected
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(50))
                    .background(accentColorOf(option).copy(alpha = if (active) 1f else 0.85f))
                    .border(
                        width = if (active) 2.5.dp else 0.dp,
                        color = if (active) GameColors.TextPrimary else Color.Transparent,
                        shape = RoundedCornerShape(50)
                    )
                    .clickable { onAccent(option) }
            ) {
                if (active) {
                    Canvas(modifier = Modifier.size(14.dp)) {
                        val path = Path().apply {
                            moveTo(size.width * 0.16f, size.height * 0.52f)
                            lineTo(size.width * 0.42f, size.height * 0.78f)
                            lineTo(size.width * 0.86f, size.height * 0.22f)
                        }
                        drawPath(
                            path = path,
                            color = Color(0xFF08120C),
                            style = Stroke(width = size.width * 0.18f, cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }
    }
}

// --------------------------------------------------------------------- toggle

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = GameColors.TextPrimary,
            fontSize = 14.sp,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF04120A),
                checkedTrackColor = GameColors.Laser,
                checkedBorderColor = GameColors.Laser,
                uncheckedThumbColor = GameColors.Muted,
                uncheckedTrackColor = GameColors.Panel,
                uncheckedBorderColor = GameColors.PanelBorder
            )
        )
    }
}

// ------------------------------------------------------------------- language

@Composable
private fun LanguageRow(language: Language, selected: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) GameColors.Laser.copy(alpha = 0.12f) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (selected) GameColors.Laser.copy(alpha = 0.6f) else GameColors.PanelBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    if (selected) GameColors.Laser.copy(alpha = 0.2f) else GameColors.BgBottom
                )
        ) {
            Text(
                text = language.shortCode,
                color = if (selected) GameColors.Laser else GameColors.TextDim,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.size(14.dp))
        Text(
            text = language.displayName,
            color = GameColors.TextPrimary,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(GameColors.Laser)
            )
        }
    }
}

@Composable
private fun DifficultyDetails(strings: AppStrings, difficulty: Difficulty) {
    val rows = listOf(
        "${difficulty.minSize}x${difficulty.minSize} – ${difficulty.maxSize}x${difficulty.maxSize}",
        "${strings.timeLabel}: ${difficulty.timeBaseSec}s + ${difficulty.timePerParSec.toInt()}s"
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GameColors.BgBottom.copy(alpha = 0.6f))
                    .padding(PaddingValues(vertical = 10.dp, horizontal = 8.dp))
            ) {
                Text(
                    text = row,
                    color = GameColors.TextDim,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
