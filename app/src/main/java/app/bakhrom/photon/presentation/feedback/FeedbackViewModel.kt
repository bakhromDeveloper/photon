package app.bakhrom.photon.presentation.feedback

import androidx.lifecycle.viewModelScope
import app.bakhrom.photon.domain.model.FeedbackReport
import app.bakhrom.photon.domain.model.FeedbackResult
import app.bakhrom.photon.domain.usecase.SendFeedbackUseCase
import app.bakhrom.photon.presentation.mvi.MviViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FeedbackViewModel(
    private val sendFeedback: SendFeedbackUseCase,
    private val supportEmail: String,
    private val deviceSignature: String
) : MviViewModel<FeedbackState, FeedbackIntent, FeedbackEffect>(
    FeedbackState(
        telegramAvailable = sendFeedback.isChannelReady,
        emailAvailable = supportEmail.isNotBlank()
    )
) {

    private var cooldownJob: Job? = null

    init {
        // The cooldown keeps running even if the user leaves and re-enters.
        watchCooldown()
    }

    override fun onIntent(intent: FeedbackIntent) {
        when (intent) {
            is FeedbackIntent.SelectTopic -> reduce { copy(topic = intent.topic, status = null) }

            is FeedbackIntent.MessageChanged -> reduce {
                copy(message = intent.text.take(FeedbackReport.MAX_LENGTH), status = null)
            }

            is FeedbackIntent.ContactChanged -> reduce {
                copy(contact = intent.text.take(FeedbackReport.MAX_CONTACT_LENGTH), status = null)
            }

            FeedbackIntent.Send -> send()
            FeedbackIntent.SendByEmail -> composeEmail()
            FeedbackIntent.EmailAppMissing -> reduce { copy(status = FeedbackStatus.NoEmailApp) }
        }
    }

    private fun composeEmail() {
        reduce { copy(status = null) }
        emit(FeedbackEffect.ComposeEmail(address = supportEmail, body = emailBody()))
    }

    /** Mail body: the message, the contact and the device signature. */
    private fun emailBody(): String = buildString {
        val current = currentState
        append(current.message.trim())
        if (current.contact.isNotBlank()) {
            append("\n\n").append(current.contact.trim())
        }
        append("\n\n---\n").append(deviceSignature)
    }

    private fun send() {
        val current = currentState
        if (current.sending || current.cooldownSeconds > 0) return
        if (!current.messageValid) {
            reduce { copy(status = FeedbackStatus.TooShort) }
            return
        }
        reduce { copy(sending = true, status = null) }
        viewModelScope.launch {
            val result = sendFeedback(current.topic, current.message, current.contact)
            reduce {
                copy(
                    sending = false,
                    sent = result is FeedbackResult.Sent,
                    status = result.toStatus()
                )
            }
            watchCooldown()
        }
    }

    /** Refreshes the remaining cooldown once a second. */
    private fun watchCooldown() {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            var left = sendFeedback.cooldownSecondsLeft()
            while (left > 0) {
                reduce { copy(cooldownSeconds = left) }
                delay(1_000)
                left = sendFeedback.cooldownSecondsLeft()
            }
            reduce { copy(cooldownSeconds = 0) }
        }
    }

    private fun FeedbackResult.toStatus(): FeedbackStatus = when (this) {
        FeedbackResult.Sent -> FeedbackStatus.Sent
        FeedbackResult.NoNetwork -> FeedbackStatus.NoNetwork
        FeedbackResult.NotConfigured -> FeedbackStatus.NotConfigured
        is FeedbackResult.Rejected -> FeedbackStatus.Failed
        is FeedbackResult.TooSoon -> FeedbackStatus.TooSoon(secondsLeft)
    }
}
