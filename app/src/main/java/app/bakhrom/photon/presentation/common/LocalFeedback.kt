package app.bakhrom.photon.presentation.common

import androidx.compose.runtime.staticCompositionLocalOf
import app.bakhrom.photon.domain.model.FeedbackCue
import app.bakhrom.photon.domain.repository.FeedbackPlayer

/**
 * Taqdimot qatlami uchun qulay o'ram: interfeys domainda, chaqiruvlar esa
 * composable lardan bir xil ko'rinishda bo'ladi.
 */
class FeedbackHandle(private val player: FeedbackPlayer?) {
    fun tap() = play(FeedbackCue.TAP)
    fun rotate(connected: Boolean) = play(if (connected) FeedbackCue.CONNECT else FeedbackCue.ROTATE)
    fun win() = play(FeedbackCue.WIN)
    fun fail() = play(FeedbackCue.FAIL)

    private fun play(cue: FeedbackCue) {
        player?.play(cue)
    }
}

val LocalFeedback = staticCompositionLocalOf { FeedbackHandle(null) }
