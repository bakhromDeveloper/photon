package app.bakhrom.photon.presentation.feedback

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.bakhrom.photon.di.photonViewModel
import app.bakhrom.photon.domain.model.FeedbackReport
import app.bakhrom.photon.domain.model.FeedbackTopic
import app.bakhrom.photon.presentation.common.PrimaryButton
import app.bakhrom.photon.presentation.common.ScreenScaffold
import app.bakhrom.photon.presentation.common.SecondaryButton
import app.bakhrom.photon.presentation.common.SectionCard
import app.bakhrom.photon.presentation.common.SegmentedSelector
import app.bakhrom.photon.presentation.common.label
import app.bakhrom.photon.presentation.mvi.EffectHandler
import app.bakhrom.photon.presentation.strings.AppStrings
import app.bakhrom.photon.presentation.theme.GameColors

@Composable
fun FeedbackRoute(
    strings: AppStrings,
    sessionKey: String,
    onBack: () -> Unit
) {
    // A fresh key on every entry: the form and the "thank you" state do not
    // survive leaving the screen, but typed text stays across a rotation.
    val viewModel: FeedbackViewModel = photonViewModel(key = sessionKey)
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    EffectHandler(viewModel.effects) { effect ->
        when (effect) {
            is FeedbackEffect.ComposeEmail -> {
                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:")
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(effect.address))
                    putExtra(
                        Intent.EXTRA_SUBJECT,
                        strings.appName + " - " + state.topic.label(strings)
                    )
                    putExtra(Intent.EXTRA_TEXT, effect.body)
                }
                // resolveActivity is not used: package visibility is restricted on
                // Android 11+, so we simply try to open the chooser.
                try {
                    context.startActivity(Intent.createChooser(intent, strings.feedbackSendEmail))
                } catch (notFound: ActivityNotFoundException) {
                    viewModel.onIntent(FeedbackIntent.EmailAppMissing)
                }
            }
        }
    }

    FeedbackScreen(
        strings = strings,
        state = state,
        onBack = onBack,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun FeedbackScreen(
    strings: AppStrings,
    state: FeedbackState,
    onBack: () -> Unit,
    onIntent: (FeedbackIntent) -> Unit
) {
    ScreenScaffold(title = strings.feedbackTitle, onBack = onBack) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.sent) {
                SentCard(strings = strings, onBack = onBack)
                Spacer(Modifier.height(20.dp))
                return@Column
            }

            SectionCard {
                Text(
                    text = strings.feedbackIntro,
                    color = GameColors.TextDim,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
                Spacer(Modifier.height(16.dp))
                FieldLabel(strings.feedbackTopic)
                Spacer(Modifier.height(10.dp))
                SegmentedSelector(
                    options = FeedbackTopic.entries,
                    selected = state.topic,
                    label = { it.label(strings) },
                    onSelect = { onIntent(FeedbackIntent.SelectTopic(it)) }
                )
            }

            SectionCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FieldLabel(strings.feedbackMessageLabel)
                    Text(
                        text = state.message.length.toString() + " / " + FeedbackReport.MAX_LENGTH,
                        color = GameColors.Muted,
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
                NeonField(
                    value = state.message,
                    onValueChange = { onIntent(FeedbackIntent.MessageChanged(it)) },
                    placeholder = strings.feedbackMessageHint,
                    minHeight = 140,
                    singleLine = false,
                    imeAction = ImeAction.Default
                )
                Spacer(Modifier.height(18.dp))
                FieldLabel(strings.feedbackContactLabel)
                Spacer(Modifier.height(10.dp))
                NeonField(
                    value = state.contact,
                    onValueChange = { onIntent(FeedbackIntent.ContactChanged(it)) },
                    placeholder = strings.feedbackContactHint,
                    minHeight = 52,
                    singleLine = true,
                    imeAction = ImeAction.Done,
                    keyboardType = KeyboardType.Email
                )
            }

            state.status?.let { status ->
                StatusText(text = status.message(strings), error = status !is FeedbackStatus.Sent)
            }

            if (state.telegramAvailable) {
                PrimaryButton(
                    text = when {
                        state.sending -> strings.feedbackSending
                        state.cooldownSeconds > 0 ->
                            strings.feedbackCooldown.format(state.cooldownSeconds)

                        else -> strings.feedbackSend
                    },
                    onClick = { onIntent(FeedbackIntent.Send) },
                    enabled = state.canSend
                )
            }
            if (state.emailAvailable) {
                SecondaryButton(
                    text = strings.feedbackSendEmail,
                    onClick = { onIntent(FeedbackIntent.SendByEmail) }
                )
            }
            Text(
                text = strings.feedbackPrivacy,
                color = GameColors.Muted,
                fontSize = 11.sp,
                lineHeight = 16.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SentCard(strings: AppStrings, onBack: () -> Unit) {
    SectionCard {
        Text(
            text = strings.feedbackThanks,
            color = GameColors.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = strings.feedbackSentBody,
            color = GameColors.TextDim,
            fontSize = 13.sp,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(18.dp))
        PrimaryButton(text = strings.back, onClick = onBack)
    }
}

@Composable
private fun StatusText(text: String, error: Boolean) {
    Text(
        text = text,
        color = if (error) GameColors.Danger else GameColors.Laser,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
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

/**
 * Text field that matches the app style. To avoid clashing with the Material
 * theme, our own frame and placeholder sit on top of a BasicTextField.
 */
@Composable
private fun NeonField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    minHeight: Int,
    singleLine: Boolean,
    imeAction: ImeAction,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(GameColors.BgBottom.copy(alpha = 0.7f))
            .border(1.dp, GameColors.PanelBorder, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        if (value.isEmpty()) {
            Text(
                text = placeholder,
                color = GameColors.Muted,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            textStyle = TextStyle(
                color = GameColors.TextPrimary,
                fontSize = 14.sp,
                lineHeight = 21.sp
            ),
            cursorBrush = SolidColor(GameColors.Laser),
            keyboardOptions = KeyboardOptions(
                capitalization = if (singleLine) {
                    KeyboardCapitalization.None
                } else {
                    KeyboardCapitalization.Sentences
                },
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private fun FeedbackStatus.message(strings: AppStrings): String = when (this) {
    FeedbackStatus.Sent -> strings.feedbackThanks
    FeedbackStatus.TooShort -> strings.feedbackTooShort.format(FeedbackReport.MIN_LENGTH)
    FeedbackStatus.NoNetwork -> strings.feedbackNoNetwork
    FeedbackStatus.Failed -> strings.feedbackFailed
    FeedbackStatus.NotConfigured -> strings.feedbackNotConfigured
    FeedbackStatus.NoEmailApp -> strings.feedbackNoEmailApp
    is FeedbackStatus.TooSoon -> strings.feedbackTooSoon.format(seconds)
}
