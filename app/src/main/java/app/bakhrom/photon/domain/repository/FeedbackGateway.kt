package app.bakhrom.photon.domain.repository

import app.bakhrom.photon.domain.model.FeedbackReport
import app.bakhrom.photon.domain.model.FeedbackResult

/**
 * Murojaatni tashqi kanalga (masalan, Telegram botiga) uzatuvchi xizmat.
 * Domain qatlami transport tafsilotlarini bilmaydi.
 */
interface FeedbackGateway {
    /** Kanal sozlanganmi — sozlanmagan bo'lsa UI faqat e-mail variantini ko'rsatadi. */
    val isConfigured: Boolean

    suspend fun send(report: FeedbackReport): FeedbackResult
}
