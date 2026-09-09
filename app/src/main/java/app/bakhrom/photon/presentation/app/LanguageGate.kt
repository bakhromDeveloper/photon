package app.bakhrom.photon.presentation.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.bakhrom.photon.domain.model.Language
import app.bakhrom.photon.presentation.common.ChoiceButton
import app.bakhrom.photon.presentation.common.PrimaryButton
import app.bakhrom.photon.presentation.common.drawLogo
import app.bakhrom.photon.presentation.common.screenBackground
import app.bakhrom.photon.presentation.strings.stringsFor
import app.bakhrom.photon.presentation.theme.GameColors

/** The language is asked the first time the app is opened. */
@Composable
fun LanguageGate(
    language: Language,
    onIntent: (AppIntent) -> Unit
) {
    val strings = stringsFor(language)
    Box(modifier = Modifier.screenBackground(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .widthIn(max = 340.dp)
        ) {
            Canvas(modifier = Modifier.size(84.dp)) {
                drawLogo(
                    beam = GameColors.Laser,
                    core = GameColors.Core,
                    glow = GameColors.Laser.copy(alpha = 0.22f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = strings.appName.uppercase(),
                color = GameColors.TextPrimary,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 8.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.language,
                color = GameColors.TextDim,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(26.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Language.entries.forEach { option ->
                    ChoiceButton(
                        text = option.displayName,
                        selected = option == language,
                        onClick = { onIntent(AppIntent.SelectLanguage(option)) }
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
            PrimaryButton(
                text = strings.play,
                onClick = { onIntent(AppIntent.ConfirmLanguage) }
            )
        }
    }
}
