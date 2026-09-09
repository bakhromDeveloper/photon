package app.bakhrom.photon.domain.repository

/**
 * Murojaatlar tarixining mahalliy izi. Hozircha faqat oxirgi muvaffaqiyatli
 * yuborilgan vaqt saqlanadi — u ketma-ket spamning oldini oladi.
 */
interface FeedbackStore {
    /** Oxirgi muvaffaqiyatli yuborish vaqti (epoch ms), hech qachon bo'lmasa 0. */
    fun lastSentAt(): Long

    fun markSent(at: Long)
}
