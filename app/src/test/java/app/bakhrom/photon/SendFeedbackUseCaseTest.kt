package app.bakhrom.photon

import app.bakhrom.photon.domain.model.AccentId
import app.bakhrom.photon.domain.model.Difficulty
import app.bakhrom.photon.domain.model.FeedbackReport
import app.bakhrom.photon.domain.model.FeedbackResult
import app.bakhrom.photon.domain.model.FeedbackTopic
import app.bakhrom.photon.domain.model.Language
import app.bakhrom.photon.domain.model.ThemeId
import app.bakhrom.photon.domain.model.UserSettings
import app.bakhrom.photon.domain.repository.FeedbackGateway
import app.bakhrom.photon.domain.repository.FeedbackStore
import app.bakhrom.photon.domain.repository.SettingsRepository
import app.bakhrom.photon.domain.usecase.SendFeedbackUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SendFeedbackUseCaseTest {

    private class FakeGateway(var result: FeedbackResult = FeedbackResult.Sent) : FeedbackGateway {
        var calls = 0
        override val isConfigured = true
        override suspend fun send(report: FeedbackReport): FeedbackResult {
            calls++
            return result
        }
    }

    private class FakeStore : FeedbackStore {
        var value = 0L
        override fun lastSentAt() = value
        override fun markSent(at: Long) { value = at }
    }

    private class FakeSettings : SettingsRepository {
        override val settings: StateFlow<UserSettings> = MutableStateFlow(UserSettings())
        override fun setLanguage(language: Language) = Unit
        override fun confirmLanguage() = Unit
        override fun setDifficulty(difficulty: Difficulty) = Unit
        override fun setTheme(themeId: ThemeId, accentId: AccentId) = Unit
        override fun setAccent(accentId: AccentId) = Unit
        override fun setSoundEnabled(enabled: Boolean) = Unit
        override fun setVibrationEnabled(enabled: Boolean) = Unit
    }

    private var clock = 1_000_000L
    private val gateway = FakeGateway()
    private val store = FakeStore()
    private val useCase = SendFeedbackUseCase(gateway, FakeSettings(), store) { clock }

    private suspend fun send() =
        useCase(FeedbackTopic.SUGGESTION, "Yetarlicha uzun xabar matni", "")

    @Test
    fun `second message within the cooldown is rejected`() = runBlocking {
        assertEquals(FeedbackResult.Sent, send())

        clock += 30_000
        val blocked = send()
        assertTrue(blocked is FeedbackResult.TooSoon)
        assertEquals(30, (blocked as FeedbackResult.TooSoon).secondsLeft)
        assertEquals("kanal ikkinchi marta chaqirilmasligi kerak", 1, gateway.calls)
    }

    @Test
    fun `message is allowed once the cooldown has passed`() = runBlocking {
        send()
        clock += FeedbackReport.COOLDOWN_SECONDS * 1000L
        assertEquals(0, useCase.cooldownSecondsLeft())
        assertEquals(FeedbackResult.Sent, send())
        assertEquals(2, gateway.calls)
    }

    @Test
    fun `a failed send does not start the cooldown`() = runBlocking {
        gateway.result = FeedbackResult.NoNetwork
        assertEquals(FeedbackResult.NoNetwork, send())
        assertEquals(0, useCase.cooldownSecondsLeft())

        gateway.result = FeedbackResult.Sent
        assertEquals(FeedbackResult.Sent, send())
    }
}
