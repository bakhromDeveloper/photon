package app.bakhrom.photon.data.feedback

import app.bakhrom.photon.domain.model.FeedbackCue
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Ovoz fayllari yoq - to'lqinlar shu yerda sintez qilinadi va WAV bayt
 * massiviga aylantiriladi.
 */
object ToneSynthesizer {

    const val SAMPLE_RATE = 44100

    fun wavFor(cue: FeedbackCue): ByteArray = wrapAsWav(render(cue))

    private fun render(cue: FeedbackCue): ShortArray = when (cue) {
        FeedbackCue.TAP -> tone(durationMs = 40, from = 1500f, to = 1200f, decay = 26f, gain = 0.35f)
        FeedbackCue.ROTATE -> tone(durationMs = 80, from = 620f, to = 880f, decay = 18f, gain = 0.55f)
        FeedbackCue.CONNECT -> tone(durationMs = 110, from = 1046f, to = 1318f, decay = 14f, gain = 0.6f)
        FeedbackCue.WIN -> arpeggio(
            notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f),
            noteMs = 120,
            gain = 0.6f
        )

        FeedbackCue.FAIL -> tone(durationMs = 620, from = 420f, to = 130f, decay = 3.4f, gain = 0.6f)
    }

    /** Chastotasi [from] dan [to] gacha siljiydigan, eksponensial sonuvchi ohang. */
    private fun tone(durationMs: Int, from: Float, to: Float, decay: Float, gain: Float): ShortArray {
        val count = SAMPLE_RATE * durationMs / 1000
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / count
            val freq = from + (to - from) * t
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val envelope = attack(i) * exp(-decay * t)
            val value = sin(phase) + 0.28 * sin(2 * phase)
            samples[i] = clamp(value * envelope * gain)
        }
        return samples
    }

    /** Bir nechta nota ketma-ket - galaba ohangi. */
    private fun arpeggio(notes: FloatArray, noteMs: Int, gain: Float): ShortArray {
        val perNote = SAMPLE_RATE * noteMs / 1000
        val tail = SAMPLE_RATE * 220 / 1000
        val samples = ShortArray(perNote * notes.size + tail)
        for ((index, freq) in notes.withIndex()) {
            var phase = 0.0
            val start = index * perNote
            val length = perNote + tail
            for (i in 0 until length) {
                val position = start + i
                if (position >= samples.size) break
                val t = i.toFloat() / length
                phase += 2.0 * PI * freq / SAMPLE_RATE
                val envelope = attack(i) * exp(-5.5f * t)
                val value = sin(phase) + 0.22 * sin(2 * phase)
                val mixed = samples[position] / 32767.0 + value * envelope * gain * 0.8
                samples[position] = clamp(mixed)
            }
        }
        return samples
    }

    /** Boshlanishdagi chiqillashni yoqotish uchun qisqa kirish. */
    private fun attack(sampleIndex: Int): Double {
        val attackSamples = SAMPLE_RATE * 4 / 1000
        return min(1.0, sampleIndex.toDouble() / attackSamples)
    }

    private fun clamp(value: Double): Short =
        (value.coerceIn(-1.0, 1.0) * 32767.0).toInt().toShort()

    /** 16-bit mono PCM ni WAV konteyneriga oraydi. */
    private fun wrapAsWav(samples: ShortArray): ByteArray {
        val dataSize = samples.size * 2
        val out = ByteArray(44 + dataSize)

        fun putAscii(offset: Int, text: String) {
            for (i in text.indices) out[offset + i] = text[i].code.toByte()
        }

        fun putInt(offset: Int, value: Int) {
            out[offset] = (value and 0xFF).toByte()
            out[offset + 1] = ((value shr 8) and 0xFF).toByte()
            out[offset + 2] = ((value shr 16) and 0xFF).toByte()
            out[offset + 3] = ((value shr 24) and 0xFF).toByte()
        }

        fun putShort(offset: Int, value: Int) {
            out[offset] = (value and 0xFF).toByte()
            out[offset + 1] = ((value shr 8) and 0xFF).toByte()
        }

        putAscii(0, "RIFF")
        putInt(4, 36 + dataSize)
        putAscii(8, "WAVE")
        putAscii(12, "fmt ")
        putInt(16, 16)
        putShort(20, 1)
        putShort(22, 1)
        putInt(24, SAMPLE_RATE)
        putInt(28, SAMPLE_RATE * 2)
        putShort(32, 2)
        putShort(34, 16)
        putAscii(36, "data")
        putInt(40, dataSize)
        for (i in samples.indices) putShort(44 + i * 2, samples[i].toInt())
        return out
    }
}
