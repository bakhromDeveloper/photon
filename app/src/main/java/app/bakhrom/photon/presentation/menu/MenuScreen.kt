package app.bakhrom.photon.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.bakhrom.photon.di.photonViewModel
import app.bakhrom.photon.domain.model.GameRules
import app.bakhrom.photon.presentation.common.PrimaryButton
import app.bakhrom.photon.presentation.common.SecondaryButton
import app.bakhrom.photon.presentation.common.SectionCard
import app.bakhrom.photon.presentation.common.drawLogo
import app.bakhrom.photon.presentation.common.label
import app.bakhrom.photon.presentation.common.screenBackground
import app.bakhrom.photon.presentation.mvi.EffectHandler
import app.bakhrom.photon.presentation.strings.AppStrings
import app.bakhrom.photon.presentation.theme.GameColors

@Composable
fun MenuRoute(
    strings: AppStrings,
    onPlay: (level: Int) -> Unit,
    onLevels: () -> Unit,
    onRecords: () -> Unit,
    onSettings: () -> Unit,
    onAbout: () -> Unit
) {
    val viewModel: MenuViewModel = photonViewModel()
    val state by viewModel.state.collectAsState()

    EffectHandler(viewModel.effects) { effect ->
        when (effect) {
            is MenuEffect.OpenGame -> onPlay(effect.level)
            MenuEffect.OpenLevels -> onLevels()
            MenuEffect.OpenRecords -> onRecords()
            MenuEffect.OpenSettings -> onSettings()
            MenuEffect.OpenAbout -> onAbout()
        }
    }

    MenuScreen(strings = strings, state = state, onIntent = viewModel::onIntent)
}

@Composable
fun MenuScreen(
    strings: AppStrings,
    state: MenuState,
    onIntent: (MenuIntent) -> Unit
) {
    val pulse by rememberInfiniteTransition(label = "menu").animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "menuPulse"
    )

    Box(modifier = Modifier.screenBackground()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(120.dp)) {
                drawLogo(
                    beam = GameColors.Laser,
                    core = GameColors.Core,
                    glow = GameColors.Laser.copy(alpha = 0.22f * pulse)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = strings.appName.uppercase(),
                color = GameColors.TextPrimary,
                fontSize = 38.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 10.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = strings.appTagline,
                color = GameColors.TextDim,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(34.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.widthIn(max = 340.dp)
            ) {
                MenuBadge(
                    label = strings.difficulty,
                    value = state.difficulty.label(strings),
                    modifier = Modifier.weight(1f)
                )
                MenuBadge(
                    label = strings.levelLabel,
                    value = "${state.lastLevel} / ${GameRules.LEVEL_COUNT}",
                    modifier = Modifier.weight(1f)
                )
                MenuBadge(
                    label = "★",
                    value = "${state.totalStars}",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(28.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.widthIn(max = 340.dp)
            ) {
                PrimaryButton(
                    text = if (state.canContinue) strings.continueGame else strings.play,
                    onClick = { onIntent(MenuIntent.Play) }
                )
                SecondaryButton(
                    text = strings.levels,
                    onClick = { onIntent(MenuIntent.OpenLevels) }
                )
                SecondaryButton(
                    text = strings.records,
                    onClick = { onIntent(MenuIntent.OpenRecords) }
                )
                SecondaryButton(
                    text = strings.settings,
                    onClick = { onIntent(MenuIntent.OpenSettings) }
                )
                SecondaryButton(
                    text = strings.about,
                    onClick = { onIntent(MenuIntent.OpenAbout) }
                )
            }
        }
    }
}

@Composable
private fun MenuBadge(label: String, value: String, modifier: Modifier = Modifier) {
    SectionCard(
        modifier = modifier,
        padding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)
    ) {
        Text(
            text = label.uppercase(),
            color = GameColors.TextDim,
            fontSize = 9.sp,
            letterSpacing = 1.2.sp,
            maxLines = 1,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            color = GameColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
