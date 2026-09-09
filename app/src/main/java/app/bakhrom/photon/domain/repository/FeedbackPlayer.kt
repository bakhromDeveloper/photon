package app.bakhrom.photon.domain.repository

import app.bakhrom.photon.domain.model.FeedbackCue

/** Ovoz va tebranish chiqaruvchi platforma xizmati. */
interface FeedbackPlayer {
    fun play(cue: FeedbackCue)
    fun updatePreferences(soundEnabled: Boolean, vibrationEnabled: Boolean)
    fun release()
}
