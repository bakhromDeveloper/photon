package uz.bakhrom.photon.domain.repository

import uz.bakhrom.photon.domain.model.FeedbackCue

/** Platform service that plays sound and vibration. */
interface FeedbackPlayer {
    fun play(cue: FeedbackCue)
    fun updatePreferences(soundEnabled: Boolean, vibrationEnabled: Boolean)
    fun release()
}
