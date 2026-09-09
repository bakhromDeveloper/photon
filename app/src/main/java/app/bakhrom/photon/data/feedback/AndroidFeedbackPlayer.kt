package app.bakhrom.photon.data.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import app.bakhrom.photon.domain.model.FeedbackCue
import app.bakhrom.photon.domain.repository.FeedbackPlayer
import java.io.File

/** [FeedbackPlayer] implementation on top of SoundPool and Vibrator. */
class AndroidFeedbackPlayer(
    context: Context,
    soundEnabled: Boolean,
    vibrationEnabled: Boolean
) : FeedbackPlayer {

    private val appContext = context.applicationContext

    private val pool: SoundPool = SoundPool.Builder()
        // The cues ring longer now, so more of them can be in the air at once.
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val soundIds = HashMap<FeedbackCue, Int>()
    private val vibrator: Vibrator? = resolveVibrator()

    private var soundOn = soundEnabled
    private var vibrationOn = vibrationEnabled

    init {
        runCatching {
            for (cue in FeedbackCue.entries) {
                // The version in the name matters: it is what makes a device that
                // already cached the old waveforms regenerate them after an update.
                val file = File(appContext.cacheDir, "sfx_${cue.name.lowercase()}_v2.wav")
                if (!file.exists() || file.length() < 64L) {
                    file.writeBytes(ToneSynthesizer.wavFor(cue))
                }
                soundIds[cue] = pool.load(file.absolutePath, 1)
            }
        }
    }

    override fun play(cue: FeedbackCue) {
        if (soundOn) {
            soundIds[cue]?.let { id ->
                runCatching { pool.play(id, VOLUME, VOLUME, 1, 0, 1f) }
            }
        }
        vibrateFor(cue)
    }

    override fun updatePreferences(soundEnabled: Boolean, vibrationEnabled: Boolean) {
        soundOn = soundEnabled
        vibrationOn = vibrationEnabled
    }

    override fun release() {
        runCatching { pool.release() }
    }

    private fun vibrateFor(cue: FeedbackCue) {
        if (!vibrationOn) return
        when (cue) {
            FeedbackCue.TAP -> oneShot(12)
            FeedbackCue.ROTATE -> oneShot(14)
            FeedbackCue.CONNECT -> oneShot(22)
            FeedbackCue.WIN -> waveform(longArrayOf(0, 40, 70, 40, 70, 90))
            FeedbackCue.FAIL -> waveform(longArrayOf(0, 130, 90, 220))
        }
    }

    private fun oneShot(millis: Long) {
        val device = vibrator ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                device.vibrate(
                    VibrationEffect.createOneShot(millis, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                device.vibrate(millis)
            }
        }
    }

    private fun waveform(pattern: LongArray) {
        val device = vibrator ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                device.vibrate(VibrationEffect.createWaveform(pattern, -1))
            } else {
                @Suppress("DEPRECATION")
                device.vibrate(pattern, -1)
            }
        }
    }

    private fun resolveVibrator(): Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            appContext.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()?.takeIf { it.hasVibrator() }

    private companion object {
        /** The balance between cues is set while synthesising, so playback is flat. */
        const val VOLUME = 0.9f
    }
}
