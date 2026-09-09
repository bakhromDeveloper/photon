package app.bakhrom.photon.domain.usecase

import app.bakhrom.photon.domain.model.FeedbackReport
import app.bakhrom.photon.domain.model.FeedbackResult
import app.bakhrom.photon.domain.model.FeedbackTopic
import app.bakhrom.photon.domain.repository.FeedbackGateway
import app.bakhrom.photon.domain.repository.FeedbackStore
import app.bakhrom.photon.domain.repository.SettingsRepository
import kotlin.math.ceil

/**
 * Murojaatni tayyorlaydi va kanalga uzatadi. Ketma-ket yuborishlar orasida
 * [FeedbackReport.COOLDOWN_SECONDS] tanaffus talab qilinadi; hisoblagich faqat
 * muvaffaqiyatli yuborishdan keyin yangilanadi, ya'ni xato bo'lsa foydalanuvchi
 * darhol qayta urina oladi.
 */
class SendFeedbackUseCase(
    private val gateway: FeedbackGateway,
    private val settingsRepository: SettingsRepository,
    private val store: FeedbackStore,
    private val now: () -> Long = System::currentTimeMillis
) {
    val isChannelReady: Boolean get() = gateway.isConfigured

    /** Yuborishgacha qolgan soniyalar; 0 bo'lsa yuborish mumkin. */
    fun cooldownSecondsLeft(): Int {
        val elapsed = now() - store.lastSentAt()
        // Qurilma soati orqaga surilsa hisoblagichni qulf holatda qoldirmaymiz.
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
