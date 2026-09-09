package app.bakhrom.photon.presentation.about

import app.bakhrom.photon.presentation.common.ChoiceButton
import app.bakhrom.photon.presentation.common.ConfirmDialog
import app.bakhrom.photon.presentation.common.IconPill
import app.bakhrom.photon.presentation.common.PrimaryButton
import app.bakhrom.photon.presentation.common.ScreenScaffold
import app.bakhrom.photon.presentation.common.SecondaryButton
import app.bakhrom.photon.presentation.common.SectionCard
import app.bakhrom.photon.presentation.common.SegmentedSelector
import app.bakhrom.photon.presentation.common.StarRow
import app.bakhrom.photon.presentation.common.drawBackIcon
import app.bakhrom.photon.presentation.common.drawFailMark
import app.bakhrom.photon.presentation.common.drawHintIcon
import app.bakhrom.photon.presentation.common.drawLockIcon
import app.bakhrom.photon.presentation.common.drawLogo
import app.bakhrom.photon.presentation.common.drawRestartIcon
import app.bakhrom.photon.presentation.common.drawStar
import app.bakhrom.photon.presentation.common.drawSuccessCheck
import app.bakhrom.photon.presentation.common.formatTime
import app.bakhrom.photon.presentation.common.label
import app.bakhrom.photon.presentation.common.screenBackground
import app.bakhrom.photon.presentation.strings.AppStrings
import app.bakhrom.photon.presentation.theme.GameColors
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AboutScreen(
    strings: AppStrings,
    versionName: String,
    onBack: () -> Unit,
    onFeedback: () -> Unit
) {
    ScreenScaffold(title = strings.about, onBack = onBack) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(GameColors.BgBottom)
                    ) {
                        Canvas(modifier = Modifier.size(40.dp)) {
                            drawLogo(
                                beam = GameColors.Laser,
                                core = GameColors.Core,
                                glow = GameColors.Laser.copy(alpha = 0.22f)
                            )
                        }
                    }
                    Spacer(Modifier.size(16.dp))
                    Column {
                        Text(
                            text = strings.appName,
                            color = GameColors.TextPrimary,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "${strings.versionLabel} $versionName",
                            color = GameColors.TextDim,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = strings.aboutText,
                    color = GameColors.TextDim,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }

            SectionCard {
                Text(
                    text = strings.howToPlay,
                    color = GameColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(14.dp))
                listOf(strings.rule1, strings.rule2, strings.rule3, strings.rule4)
                    .forEachIndexed { index, rule ->
                        RuleRow(number = index + 1, text = rule)
                        if (index < 3) Spacer(Modifier.height(12.dp))
                    }
            }

            SectionCard {
                Text(
                    text = strings.feedbackTitle,
                    color = GameColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.feedbackIntro,
                    color = GameColors.TextDim,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton(text = strings.feedback, onClick = onFeedback)
            }

            Text(
                text = strings.appTagline,
                color = GameColors.Muted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun RuleRow(number: Int, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(GameColors.Laser.copy(alpha = 0.15f))
        ) {
            Text(
                text = "$number",
                color = GameColors.Laser,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.size(12.dp))
        Text(
            text = text,
            color = GameColors.TextDim,
            fontSize = 13.sp,
            lineHeight = 19.sp
        )
    }
}
