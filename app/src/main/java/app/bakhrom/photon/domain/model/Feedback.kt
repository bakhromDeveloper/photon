package app.bakhrom.photon.domain.model

/** Foydalanuvchi murojaatining turi. */
enum class FeedbackTopic { SUGGESTION, PROBLEM, OTHER }

/**
 * Yuboriladigan murojaat. [contact] ixtiyoriy: foydalanuvchi javob kutsa
 * telegram username yoki e-mail qoldiradi.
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

        /** Ketma-ket yuborishlar orasidagi eng kam tanaffus. */
        const val COOLDOWN_SECONDS = 60
    }
}

/** Yuborish natijasi — taqdimot qatlami shunga qarab matn ko'rsatadi. */
sealed interface FeedbackResult {
    data object Sent : FeedbackResult

    /** Bot tokeni yoki chat id kiritilmagan. */
    data object NotConfigured : FeedbackResult

    /** Internet yo'q yoki serverga ulanib bo'lmadi. */
    data object NoNetwork : FeedbackResult

    /** Server so'rovni rad etdi (masalan, noto'g'ri token). */
    data class Rejected(val code: Int) : FeedbackResult

    /** Oldingi xabardan keyin hali tanaffus tugamadi. */
    data class TooSoon(val secondsLeft: Int) : FeedbackResult
}
