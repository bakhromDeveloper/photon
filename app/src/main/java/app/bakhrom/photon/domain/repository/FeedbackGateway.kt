package app.bakhrom.photon.domain.repository

import app.bakhrom.photon.domain.model.FeedbackReport
import app.bakhrom.photon.domain.model.FeedbackResult

/**
 * Delivers a report to an outside channel (a Telegram bot, for example).
 * The domain layer knows nothing about the transport.
 */
interface FeedbackGateway {
    /** Whether the channel is configured - if not, the UI only offers e-mail. */
    val isConfigured: Boolean

    suspend fun send(report: FeedbackReport): FeedbackResult
}
