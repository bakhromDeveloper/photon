package app.bakhrom.photon.domain.model

/** Kind of report the user is sending. */
enum class FeedbackTopic { SUGGESTION, PROBLEM, OTHER }

/**
 * A report to send. [contact] is optional: the user leaves a telegram username
 * or an e-mail address if they expect a reply.
 */
data class FeedbackReport(
    val topic: FeedbackTopic,
    val message: String,
    val contact: String,
    val language: Language
) {
    companion object {
        const val MIN_LENGTH = 10
        const val MAX_LENGTH = 1500
        const val MAX_CONTACT_LENGTH = 80

        /** Minimum pause between two consecutive sends. */
        const val COOLDOWN_SECONDS = 60
    }
}

/** Result of a send - the presentation layer picks its message from this. */
sealed interface FeedbackResult {
    data object Sent : FeedbackResult

    /** Bot token or chat id is missing. */
    data object NotConfigured : FeedbackResult

    /** No internet, or the server could not be reached. */
    data object NoNetwork : FeedbackResult

    /** The server rejected the request (a wrong token, for example). */
    data class Rejected(val code: Int) : FeedbackResult

    /** The pause after the previous message has not elapsed yet. */
    data class TooSoon(val secondsLeft: Int) : FeedbackResult
}
