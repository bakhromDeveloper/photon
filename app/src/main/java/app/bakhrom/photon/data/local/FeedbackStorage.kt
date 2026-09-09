package app.bakhrom.photon.data.local

import app.bakhrom.photon.domain.repository.FeedbackStore

/**
 * Local state for feedback: the last send time (for the cooldown) and the
 * current day's Telegram "digest" - its message id and the text collected so far.
 * The digest is what keeps the chat down to one message per day.
 */
class FeedbackStorage(private val preferences: PhotonPreferences) : FeedbackStore {

    /** State of one day's combined message. */
    data class Digest(
        val day: String,
        val messageId: Int,
        val body: String,
        val count: Int
    )

    override fun lastSentAt(): Long = preferences.getLong(KEY_LAST_SENT, 0L)

    override fun markSent(at: Long) = preferences.putLong(KEY_LAST_SENT, at)

    /** Returns only when [day] matches - a digest from an older day is useless. */
    fun readDigest(day: String): Digest? {
        val storedDay = preferences.getString(KEY_DAY) ?: return null
        if (storedDay != day) return null
        val messageId = preferences.getInt(KEY_MESSAGE_ID, 0)
        val body = preferences.getString(KEY_BODY)
        if (messageId == 0 || body.isNullOrEmpty()) return null
        return Digest(
            day = storedDay,
            messageId = messageId,
            body = body,
            count = preferences.getInt(KEY_COUNT, 1)
        )
    }

    fun saveDigest(digest: Digest) = preferences.edit {
        putString(KEY_DAY, digest.day)
        putInt(KEY_MESSAGE_ID, digest.messageId)
        putString(KEY_BODY, digest.body)
        putInt(KEY_COUNT, digest.count)
    }

    fun clearDigest() = preferences.remove(KEY_DAY, KEY_MESSAGE_ID, KEY_BODY, KEY_COUNT)

    private companion object {
        const val KEY_LAST_SENT = "feedback_last_sent_at"
        const val KEY_DAY = "feedback_digest_day"
        const val KEY_MESSAGE_ID = "feedback_digest_message_id"
        const val KEY_BODY = "feedback_digest_body"
        const val KEY_COUNT = "feedback_digest_count"
    }
}
