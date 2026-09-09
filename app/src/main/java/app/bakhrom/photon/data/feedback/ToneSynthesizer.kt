package app.bakhrom.photon.data.feedback

import app.bakhrom.photon.domain.model.FeedbackCue
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * There are no sound files - every cue is synthesised here and turned into WAV bytes.
 *
 * Each voice is FM: a sine carrier whose phase is modulated by a second sine that
 * fades faster than the note itself. That is what a struck object does - bright at
 * the moment of the hit, mellow while it rings out - and it is the difference
 * between a marimba and a bare beep. On top of that:
 *
 * - every pitch comes from one C major pentatonic scale, so two cues that overlap
 *   still agree with each other;
 * - a small Schroeder reverb puts the longer cues in a room instead of leaving
 *   them dry;
 * - each cue is normalised to its own peak, so the balance between them is decided
 *   here rather than by guessing playback volumes.
 */
object ToneSynthesizer {

    const val SAMPLE_RATE = 44100

    fun wavFor(cue: FeedbackCue): ByteArray = wrapAsWav(render(cue))

    private fun render(cue: FeedbackCue): ShortArray = when (cue) {
        FeedbackCue.TAP -> tap()
        FeedbackCue.ROTATE -> rotate()
        FeedbackCue.CONNECT -> connect()
        FeedbackCue.WIN -> win()
        FeedbackCue.FAIL -> fail()
    }

    // ---------------------------------------------------------------- cues

    /** A soft wooden tick. The quietest cue - it fires on every single touch. */
    private fun tap(): ShortArray {
        val body = voice(freq = A5, lengthMs = 170, decayMs = 120, ratio = 3.0, index = 1.5, modDecayMs = 22)
        lowPass(body, cutoffHz = 5200.0)
        return finish(body, peak = 0.30)
    }

    /** The same wood a few steps down, with a breath of noise for the click. */
    private fun rotate(): ShortArray {
        val body = voice(freq = E5, lengthMs = 150, decayMs = 95, ratio = 2.0, index = 2.2, modDecayMs = 18)
        mixInto(body, noise(lengthMs = 20, decayMs = 8, cutoffHz = 3200.0, seed = 7), gain = 0.35)
        lowPass(body, cutoffHz = 6000.0)
        return finish(body, peak = 0.34)
    }

    /** A bell: the inharmonic ratio is what makes it read as metal rather than wood. */
    private fun connect(): ShortArray {
        val bell = voice(freq = C6, lengthMs = 420, decayMs = 300, ratio = 3.5, index = 2.8, modDecayMs = 70)
        lowPass(bell, cutoffHz = 7500.0)
        return finish(reverb(bell, tailMs = 220, feedback = 0.72, mix = 0.30), peak = 0.50)
    }

    /** The victory jingle: an ascending arpeggio whose notes ring over each other. */
    private fun win(): ShortArray {
        val notes = doubleArrayOf(C5, E5, G5, C6)
        val canvas = DoubleArray(samples(WIN_STEP_MS * (notes.size + 1) + WIN_RING_MS))
        for ((index, freq) in notes.withIndex()) {
            val note = voice(freq, lengthMs = WIN_RING_MS, decayMs = 520, ratio = 2.0, index = 2.0, modDecayMs = 90)
            mixInto(canvas, note, offsetMs = WIN_STEP_MS * index, gain = 0.75)
        }
        // A third above the last note, so the jingle opens up instead of stopping.
        val shimmer = voice(E6, lengthMs = WIN_RING_MS, decayMs = 620, ratio = 2.0, index = 1.4, modDecayMs = 110)
        mixInto(canvas, shimmer, offsetMs = WIN_STEP_MS * notes.size, gain = 0.35)
        lowPass(canvas, cutoffHz = 8000.0)
        return finish(reverb(canvas, tailMs = 400, feedback = 0.78, mix = 0.32), peak = 0.85)
    }

    /** Low and muffled on purpose - a harsh buzz would punish the player twice. */
    private fun fail(): ShortArray {
        val body = voice(
            freq = 220.0,
            lengthMs = 520,
            decayMs = 300,
            ratio = 1.5,
            index = 1.1,
            modDecayMs = 120,
            glideTo = 110.0
        )
        mixInto(body, noise(lengthMs = 90, decayMs = 45, cutoffHz = 700.0, seed = 3), gain = 0.5)
        lowPass(body, cutoffHz = 950.0)
        return finish(reverb(body, tailMs = 200, feedback = 0.60, mix = 0.18), peak = 0.55)
    }

    // ------------------------------------------------------------- synthesis

    /**
     * One FM voice. [ratio] sets the modulator against the carrier - whole numbers
     * ring like wood or a string, fractions like a bell - and [index] how deep the
     * modulation reaches at the attack. A [modDecayMs] shorter than [decayMs] is
     * what makes the tone darken as it fades, the way a struck object behaves.
     */
    private fun voice(
        freq: Double,
        lengthMs: Int,
        decayMs: Int,
        ratio: Double,
        index: Double,
        modDecayMs: Int,
        glideTo: Double = freq,
        attackMs: Double = 2.5
    ): DoubleArray {
        val count = samples(lengthMs)
        val out = DoubleArray(count)
        val ampDecay = decayRate(decayMs)
        val modDecay = decayRate(modDecayMs)
        val attackSamples = attackMs * SAMPLE_RATE / 1000.0
        var carrier = 0.0
        var modulator = 0.0
        for (i in 0 until count) {
            val seconds = i.toDouble() / SAMPLE_RATE
            val current = freq + (glideTo - freq) * (i.toDouble() / count)
            carrier += TWO_PI * current / SAMPLE_RATE
            modulator += TWO_PI * current * ratio / SAMPLE_RATE
            val depth = index * exp(-modDecay * seconds)
            val attack = min(1.0, i / attackSamples)
            out[i] = sin(carrier + depth * sin(modulator)) * exp(-ampDecay * seconds) * attack
        }
        return out
    }

    /** A filtered noise burst - the transient of the hit, before the pitch takes over. */
    private fun noise(lengthMs: Int, decayMs: Int, cutoffHz: Double, seed: Int): DoubleArray {
        val out = DoubleArray(samples(lengthMs))
        val random = Random(seed)
        val decay = decayRate(decayMs)
        for (i in out.indices) {
            out[i] = (random.nextDouble() * 2.0 - 1.0) * exp(-decay * i / SAMPLE_RATE)
        }
        lowPass(out, cutoffHz)
        return out
    }

    /**
     * Schroeder reverb: the parallel comb filters build up density, the allpass pair
     * smears what is left so single echoes stop being audible. The dry signal is kept
     * and the wet one added on top of a [tailMs] extension.
     */
    private fun reverb(input: DoubleArray, tailMs: Int, feedback: Double, mix: Double): DoubleArray {
        val out = DoubleArray(input.size + samples(tailMs))
        input.copyInto(out)

        val wet = DoubleArray(out.size)
        for (delay in COMB_DELAYS) {
            val line = DoubleArray(delay)
            var cursor = 0
            for (i in out.indices) {
                val delayed = line[cursor]
                wet[i] += delayed
                line[cursor] = (if (i < input.size) input[i] else 0.0) + delayed * feedback
                cursor = (cursor + 1) % delay
            }
        }
        for (delay in ALLPASS_DELAYS) {
            val line = DoubleArray(delay)
            var cursor = 0
            for (i in wet.indices) {
                val delayed = line[cursor]
                val value = wet[i]
                line[cursor] = value + delayed * ALLPASS_GAIN
                wet[i] = delayed - value * ALLPASS_GAIN
                cursor = (cursor + 1) % delay
            }
        }

        val scale = mix / COMB_DELAYS.size
        for (i in out.indices) out[i] += wet[i] * scale
        return out
    }

    /** One-pole low pass. Takes the edge off the FM sidebands, which sit high and sharp. */
    private fun lowPass(buffer: DoubleArray, cutoffHz: Double) {
        val rc = 1.0 / (TWO_PI * cutoffHz)
        val dt = 1.0 / SAMPLE_RATE
        val alpha = dt / (rc + dt)
        var previous = 0.0
        for (i in buffer.indices) {
            previous += alpha * (buffer[i] - previous)
            buffer[i] = previous
        }
    }

    private fun mixInto(target: DoubleArray, source: DoubleArray, offsetMs: Int = 0, gain: Double) {
        val start = samples(offsetMs)
        for (i in source.indices) {
            val position = start + i
            if (position >= target.size) break
            target[position] += source[i] * gain
        }
    }

    /** Fades the tail out, normalises to [peak] and packs the result as 16-bit PCM. */
    private fun finish(buffer: DoubleArray, peak: Double): ShortArray {
        val fade = samples(FADE_OUT_MS).coerceAtMost(buffer.size)
        for (i in 0 until fade) {
            buffer[buffer.size - fade + i] *= 1.0 - i.toDouble() / fade
        }
        var loudest = 0.0
        for (value in buffer) loudest = maxOf(loudest, abs(value))
        val scale = if (loudest > 1e-9) peak / loudest else 0.0
        return ShortArray(buffer.size) {
            ((buffer[it] * scale).coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun samples(millis: Int): Int = SAMPLE_RATE * millis / 1000

    /** Rate that brings a level down to roughly -60 dB after [millis]. */
    private fun decayRate(millis: Int): Double = 6.908 / (millis / 1000.0)

    // ------------------------------------------------------------- container

    /** Wraps 16-bit mono PCM in a WAV container. */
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

    private const val TWO_PI = 2.0 * PI
    private const val FADE_OUT_MS = 12

    /** C major pentatonic - every cue is picked from here, so nothing ever clashes. */
    private const val C5 = 523.25
    private const val E5 = 659.25
    private const val G5 = 783.99
    private const val A5 = 880.00
    private const val C6 = 1046.50
    private const val E6 = 1318.51

    private const val WIN_STEP_MS = 105
    private const val WIN_RING_MS = 900

    /** Mutually prime delays, so the comb peaks never line up into a ringing note. */
    private val COMB_DELAYS = intArrayOf(1557, 1617, 1491, 1422)
    private val ALLPASS_DELAYS = intArrayOf(225, 556)
    private const val ALLPASS_GAIN = 0.5
}
