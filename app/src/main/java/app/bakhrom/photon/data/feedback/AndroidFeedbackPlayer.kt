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

/** SoundPool va Vibrator ustidagi [FeedbackPlayer] amalga oshirilishi. */
class AndroidFeedbackPlayer(
    context: Context,
    soundEnabled: Boolean,
    vibrationEnabled: Boolean
) : FeedbackPlayer {

    private val appContext = context.applicationContext

    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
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
                val file = File(appContext.cacheDir, "sfx_${cue.name.lowercase()}_v1.wav")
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
                val volume = volumeFor(cue)
                runCatching { pool.play(id, volume, volume, 1, 0, 1f) }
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

    private fun volumeFor(cue: FeedbackCue) = when (cue) {
        FeedbackCue.TAP -> 0.5f
        FeedbackCue.ROTATE, FeedbackCue.CONNECT -> 0.8f
        FeedbackCue.WIN, FeedbackCue.FAIL -> 1f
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
}
