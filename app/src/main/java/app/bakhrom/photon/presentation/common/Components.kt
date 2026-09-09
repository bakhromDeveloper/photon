package app.bakhrom.photon.presentation.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import app.bakhrom.photon.presentation.theme.GameColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun Modifier.screenBackground(): Modifier = this
    .fillMaxSize()
    .background(Brush.verticalGradient(listOf(GameColors.BgTop, GameColors.BgBottom)))
    .background(
        Brush.radialGradient(listOf(Color.Transparent, GameColors.BgBottom.copy(alpha = 0.9f)))
    )

/** Plain page frame with a back button and a title. */
@Composable
fun ScreenScaffold(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.screenBackground()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GameColors.Panel)
                    .border(1.dp, GameColors.PanelBorder, RoundedCornerShape(14.dp))
                    .clickable(onClick = onBack)
            ) {
                Canvas(modifier = Modifier.size(18.dp)) { drawBackIcon(GameColors.IdleBright) }
            }
            Spacer(Modifier.size(14.dp))
            Text(
                text = title,
                color = GameColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }
        content()
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val feedback = LocalFeedback.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (enabled) {
                    Brush.horizontalGradient(listOf(GameColors.Laser, GameColors.LaserDeep))
                } else {
                    Brush.horizontalGradient(listOf(GameColors.Panel, GameColors.Panel))
                }
            )
            .clickable(enabled = enabled) { feedback.tap(); onClick() }
    ) {
        Text(
            text = text,
            color = if (enabled) Color(0xFF04120A) else GameColors.Muted,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = GameColors.TextPrimary
) {
    val feedback = LocalFeedback.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(50))
            .background(GameColors.Panel)
            .border(1.dp, GameColors.PanelBorder, RoundedCornerShape(50))
            .clickable { feedback.tap(); onClick() }
    ) {
        Text(
            text = text,
            color = accent,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 2.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
    }
}

/** Selectable option button (used for picking a language). */
@Composable
fun ChoiceButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val feedback = LocalFeedback.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(50))
            .background(
                if (selected) GameColors.Laser.copy(alpha = 0.14f) else GameColors.Panel
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) GameColors.Laser else GameColors.PanelBorder,
                shape = RoundedCornerShape(50)
            )
            .clickable { feedback.tap(); onClick() }
    ) {
        Text(
            text = text,
            color = if (selected) GameColors.Laser else GameColors.TextPrimary,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

/** Small button with an icon and a label. */
@Composable
fun IconPill(
    label: String,
    icon: DrawScope.(Color) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = GameColors.IdleBright
) {
    val feedback = LocalFeedback.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(GameColors.Panel)
            .border(1.dp, GameColors.PanelBorder, RoundedCornerShape(50))
            .clickable { feedback.tap(); onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Canvas(modifier = Modifier.size(17.dp)) { icon(tint) }
        Spacer(Modifier.size(9.dp))
        Text(
            text = label.uppercase(),
            color = GameColors.TextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.6.sp
        )
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(GameColors.Panel.copy(alpha = 0.85f))
            .border(1.dp, GameColors.PanelBorder, RoundedCornerShape(24.dp))
            .padding(padding),
        content = content
    )
}

/** Segmented picker: difficulty or language. */
@Composable
fun <T> SegmentedSelector(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(GameColors.BgBottom.copy(alpha = 0.7f))
            .border(1.dp, GameColors.PanelBorder, RoundedCornerShape(50))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            val active = option == selected
            val background by animateColorAsState(
                targetValue = if (active) GameColors.Laser else Color.Transparent,
                label = "segment"
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(50))
                    .background(background)
                    .clickable { onSelect(option) }
            ) {
                Text(
                    text = label(option),
                    color = if (active) Color(0xFF04120A) else GameColors.TextDim,
                    fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

/** Row of stars. */
@Composable
fun StarRow(earned: Int, total: Int = 3, starSize: Int = 14, spacing: Int = 3) {
    Row(horizontalArrangement = Arrangement.spacedBy(spacing.dp)) {
        repeat(total) { index ->
            Canvas(modifier = Modifier.size(starSize.dp)) {
                val filled = index < earned
                drawStar(
                    color = if (filled) GameColors.Gold else GameColors.Muted.copy(alpha = 0.6f),
                    filled = filled
                )
            }
        }
    }
}

fun formatTime(millis: Long): String {
    val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

/** Confirmation dialog - covers the whole screen. */
@Composable
fun ConfirmDialog(
    message: String,
    confirmText: String,
    cancelText: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GameColors.Scrim)
            .clickable(onClick = onCancel),
        contentAlignment = Alignment.Center
    ) {
        SectionCard(
            modifier = Modifier
                .padding(32.dp)
                .clickable(enabled = false) {},
            padding = PaddingValues(24.dp)
        ) {
            Text(
                text = message,
                color = GameColors.TextPrimary,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(22.dp))
            PrimaryButton(text = confirmText, onClick = onConfirm)
            Spacer(Modifier.height(8.dp))
            SecondaryButton(text = cancelText, onClick = onCancel)
        }
    }
}
