package app.bakhrom.photon.presentation.feedback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.bakhrom.photon.domain.model.FeedbackReport
import app.bakhrom.photon.domain.model.FeedbackResult
import app.bakhrom.photon.domain.model.FeedbackTopic
import app.bakhrom.photon.domain.usecase.SendFeedbackUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Formaning holati. [status] faqat yuborishdan keyin to'ldiriladi. */
data class FeedbackUiState(
    val topic: FeedbackTopic = FeedbackTopic.SUGGESTION,
    val message: String = "",
    val contact: String = "",
    val sending: Boolean = false,
    val sent: Boolean = false,
    val status: FeedbackStatus? = null,
    val telegramAvailable: Boolean = false,
    /** Keyingi yuborishgacha qolgan soniyalar; 0 bo'lsa tugma faol. */
    val cooldownSeconds: Int = 0
) {
    val messageValid: Boolean get() = message.trim().length >= FeedbackReport.MIN_LENGTH
    val canSend: Boolean get() = messageValid && !sending && cooldownSeconds == 0
}

/** UI ga ko'rsatiladigan natija turlari. */
sealed interface FeedbackStatus {
    data object Sent : FeedbackStatus
    data object TooShort : FeedbackStatus
    data object NoNetwork : FeedbackStatus
    data object Failed : FeedbackStatus
    data object NotConfigured : FeedbackStatus
    data object NoEmailApp : FeedbackStatus
    data class TooSoon(val seconds: Int) : FeedbackStatus
}

class FeedbackViewModel(
    private val sendFeedback: SendFeedbackUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        FeedbackUiState(telegramAvailable = sendFeedback.isChannelReady)
    )
    val state: StateFlow<FeedbackUiState> = _state.asStateFlow()

    private var cooldownJob: Job? = null

    init {
        // Foydalanuvchi ekranni yopib qayta ochsa ham tanaffus davom etadi.
        watchCooldown()
    }

    fun selectTopic(topic: FeedbackTopic) = _state.update { it.copy(topic = topic, status = null) }

    fun setMessage(text: String) = _state.update {
        it.copy(message = text.take(FeedbackReport.MAX_LENGTH), status = null)
    }

    fun setContact(text: String) = _state.update {
        it.copy(contact = text.take(FeedbackReport.MAX_CONTACT_LENGTH), status = null)
    }

    /** E-mail orqali yuborilganda ham natijani shu yerda belgilaymiz. */
    fun reportEmailResult(opened: Boolean) = _state.update {
        it.copy(status = if (opened) null else FeedbackStatus.NoEmailApp)
    }

    fun send() {
        val current = _state.value
        if (current.sending || current.cooldownSeconds > 0) return
        if (!current.messageValid) {
            _state.update { it.copy(status = FeedbackStatus.TooShort) }
            return
        }
        _state.update { it.copy(sending = true, status = null) }
        viewModelScope.launch {
            val result = sendFeedback(current.topic, current.message, current.contact)
            _state.update {
                it.copy(
                    sending = false,
                    sent = result is FeedbackResult.Sent,
                    status = result.toStatus()
                )
            }
            watchCooldown()
        }
    }

    /** Qolgan tanaffusni har soniyada yangilab turadi. */
    private fun watchCooldown() {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            var left = sendFeedback.cooldownSecondsLeft()
            while (left > 0) {
                _state.update { it.copy(cooldownSeconds = left) }
                delay(1_000)
                left = sendFeedback.cooldownSecondsLeft()
            }
            _state.update { it.copy(cooldownSeconds = 0) }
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
