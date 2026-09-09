package app.bakhrom.photon.presentation.feedback

import app.bakhrom.photon.domain.model.FeedbackReport
import app.bakhrom.photon.domain.model.FeedbackTopic
import app.bakhrom.photon.presentation.mvi.MviEffect
import app.bakhrom.photon.presentation.mvi.MviIntent
import app.bakhrom.photon.presentation.mvi.MviState

data class FeedbackState(
    val topic: FeedbackTopic = FeedbackTopic.SUGGESTION,
    val message: String = "",
    val contact: String = "",
    val sending: Boolean = false,
    val sent: Boolean = false,
    val status: FeedbackStatus? = null,
    val telegramAvailable: Boolean = false,
    val emailAvailable: Boolean = false,
    /** Seconds left before the next send; 0 means the button is enabled. */
    val cooldownSeconds: Int = 0
) : MviState {
    val messageValid: Boolean get() = message.trim().length >= FeedbackReport.MIN_LENGTH
    val canSend: Boolean get() = messageValid && !sending && cooldownSeconds == 0
}

/** Result kinds shown in the UI. */
sealed interface FeedbackStatus {
    data object Sent : FeedbackStatus
    data object TooShort : FeedbackStatus
    data object NoNetwork : FeedbackStatus
    data object Failed : FeedbackStatus
    data object NotConfigured : FeedbackStatus
    data object NoEmailApp : FeedbackStatus
    data class TooSoon(val seconds: Int) : FeedbackStatus
}

sealed interface FeedbackIntent : MviIntent {
    data class SelectTopic(val topic: FeedbackTopic) : FeedbackIntent
    data class MessageChanged(val text: String) : FeedbackIntent
    data class ContactChanged(val text: String) : FeedbackIntent
    data object Send : FeedbackIntent
    data object SendByEmail : FeedbackIntent

    /** No e-mail app was found on the device. */
    data object EmailAppMissing : FeedbackIntent
}

sealed interface FeedbackEffect : MviEffect {
    /** The body is built in the ViewModel; the screen localises the subject. */
    data class ComposeEmail(val address: String, val body: String) : FeedbackEffect
}
