package app.bakhrom.photon.domain.repository

/**
 * Local trace of past reports. For now it only keeps the last successful send
 * time, which is what stops back-to-back spam.
 */
interface FeedbackStore {
    /** Last successful send (epoch ms), or 0 if nothing was ever sent. */
    fun lastSentAt(): Long

    fun markSent(at: Long)
}
