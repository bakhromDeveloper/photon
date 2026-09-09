package app.bakhrom.photon.domain.usecase

import app.bakhrom.photon.domain.model.FeedbackReport
import app.bakhrom.photon.domain.model.FeedbackResult
import app.bakhrom.photon.domain.model.FeedbackTopic
import app.bakhrom.photon.domain.repository.FeedbackGateway
import app.bakhrom.photon.domain.repository.FeedbackStore
import app.bakhrom.photon.domain.repository.SettingsRepository
import kotlin.math.ceil

/**
 * Builds a report and hands it to the channel. Consecutive sends must be
 * [FeedbackReport.COOLDOWN_SECONDS] apart; the clock is only updated after a
 * successful send, so after a failure the user can retry straight away.
 */
class SendFeedbackUseCase(
    private val gateway: FeedbackGateway,
    private val settingsRepository: SettingsRepository,
    private val store: FeedbackStore,
    private val now: () -> Long = System::currentTimeMillis
) {
    val isChannelReady: Boolean get() = gateway.isConfigured

    /** Seconds left before the next send; 0 means it is allowed now. */
    fun cooldownSecondsLeft(): Int {
        val elapsed = now() - store.lastSentAt()
        // Do not leave the counter locked if the device clock moves backwards.
        if (elapsed < 0) return 0
        val left = COOLDOWN_MS - elapsed
        return if (left <= 0) 0 else ceil(left / 1000.0).toInt()
    }

    suspend operator fun invoke(
        topic: FeedbackTopic,
        message: String,
        contact: String
    ): FeedbackResult {
        val secondsLeft = cooldownSecondsLeft()
        if (secondsLeft > 0) return FeedbackResult.TooSoon(secondsLeft)

        val result = gateway.send(
            FeedbackReport(
                topic = topic,
                message = message,
                contact = contact,
                language = settingsRepository.settings.value.language
            )
        )
        if (result is FeedbackResult.Sent) store.markSent(now())
        return result
    }

    private companion object {
        const val COOLDOWN_MS = FeedbackReport.COOLDOWN_SECONDS * 1000L
    }
}
