package com.sonora.audio.audio

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import androidx.media3.common.util.UnstableApi
import java.nio.ByteBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tanh

@OptIn(UnstableApi::class)
class SonoraAudioProcessor : BaseAudioProcessor() {

    companion object {
        val BAND_FREQS_HZ = floatArrayOf(32f, 64f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f)
        const val SPECTRUM_BANDS = 32
        const val WAVEFORM_SAMPLES = 64
    }

    @Volatile var masterEnabled: Boolean = true
    @Volatile var eqEnabled: Boolean = true
    @Volatile var preampDb: Float = 0f
    @Volatile var bassBoostAmount: Float = 0f
    @Volatile var trebleBoostAmount: Float = 0f
    @Volatile var stereoWidth: Float = 1.0f
    @Volatile var limiterEnabled: Boolean = true
    @Volatile var monoEnabled: Boolean = false

    private val bandGainsDb = FloatArray(BAND_FREQS_HZ.size)
    @Volatile private var coeffsDirty = true

    private var sampleRate = 48000
    private var channels = 2

    private val filterCount = 12
    private val b0 = DoubleArray(filterCount) { 1.0 }
    private val b1 = DoubleArray(filterCount)
    private val b2 = DoubleArray(filterCount)
    private val a1 = DoubleArray(filterCount)
    private val a2 = DoubleArray(filterCount)

    private val z1L = DoubleArray(filterCount)
    private val z2L = DoubleArray(filterCount)
    private val z1R = DoubleArray(filterCount)
    private val z2R = DoubleArray(filterCount)

    private val spectrumOut = FloatArray(SPECTRUM_BANDS)
    private val waveformOut = FloatArray(WAVEFORM_SAMPLES)
    private val vizLock = Any()

    fun setBandGain(index: Int, gainDb: Float) {
        if (index in bandGainsDb.indices) {
            bandGainsDb[index] = gainDb.coerceIn(-12f, 12f)
            coeffsDirty = true
        }
    }

    fun setAllBandGains(gains: FloatArray) {
        for (i in bandGainsDb.indices) {
            bandGainsDb[i] = gains.getOrElse(i) { 0f }.coerceIn(-12f, 12f)
        }
        coeffsDirty = true
    }

    fun markDirty() {
        coeffsDirty = true
    }

    fun readVisualizerFrame(outBands: FloatArray, outWave: FloatArray) {
        synchronized(vizLock) {
            val bLen = minOf(outBands.size, spectrumOut.size)
            for (i in 0 until bLen) outBands[i] = spectrumOut[i]
            val wLen = minOf(outWave.size, waveformOut.size)
            for (i in 0 until wLen) outWave[i] = waveformOut[i]
        }
    }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        if (inputAudioFormat.encoding != C.ENCODING_PCM_16BIT) {
            throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        }
        sampleRate = inputAudioFormat.sampleRate.coerceAtLeast(8000)
        channels = inputAudioFormat.channelCount.coerceIn(1, 2)
        coeffsDirty = true
        resetFilterStates()
        return inputAudioFormat
    }

    override fun onFlush() = resetFilterStates()
    override fun onReset() = resetFilterStates()

    private fun resetFilterStates() {
        z1L.fill(0.0); z2L.fill(0.0)
        z1R.fill(0.0); z2R.fill(0.0)
    }

    private fun updateCoefficients() {
        val fs = sampleRate.toDouble()
        for (i in BAND_FREQS_HZ.indices) {
            val gain = if (eqEnabled) bandGainsDb[i].toDouble() else 0.0
            computePeakingEq(i, BAND_FREQS_HZ[i].toDouble(), 1.41, gain, fs)
        }
        computeLowShelf(10, 85.0, bassBoostAmount.toDouble() * 9.0, fs)
        computeHighShelf(11, 8500.0, trebleBoostAmount.toDouble() * 8.0, fs)
        coeffsDirty = false
    }

    private fun computePeakingEq(idx: Int, freq: Double, q: Double, gainDb: Double, fs: Double) {
        if (abs(gainDb) < 0.05 || freq >= fs * 0.45) {
            b0[idx] = 1.0; b1[idx] = 0.0; b2[idx] = 0.0; a1[idx] = 0.0; a2[idx] = 0.0
            return
        }
        val a = 10.0.pow(gainDb / 40.0)
        val w0 = 2.0 * PI * freq / fs
        val cosW = cos(w0)
        val alpha = sin(w0) / (2.0 * q)
        val a0 = 1.0 + alpha / a
        b0[idx] = (1.0 + alpha * a) / a0
        b1[idx] = (-2.0 * cosW) / a0
        b2[idx] = (1.0 - alpha * a) / a0
        a1[idx] = (-2.0 * cosW) / a0
        a2[idx] = (1.0 - alpha / a) / a0
    }

    private fun computeLowShelf(idx: Int, freq: Double, gainDb: Double, fs: Double) {
        if (abs(gainDb) < 0.05) {
            b0[idx] = 1.0; b1[idx] = 0.0; b2[idx] = 0.0; a1[idx] = 0.0; a2[idx] = 0.0
            return
        }
        val a = 10.0.pow(gainDb / 40.0)
        val w0 = 2.0 * PI * freq / fs
        val cosW = cos(w0)
        val sinW = sin(w0)
        val alpha = sinW / 2.0 * sqrt(2.0)
        val twoSqrtAAlpha = 2.0 * sqrt(a) * alpha
        val a0 = (a + 1.0) + (a - 1.0) * cosW + twoSqrtAAlpha
        b0[idx] = (a * ((a + 1.0) - (a - 1.0) * cosW + twoSqrtAAlpha)) / a0
        b1[idx] = (2.0 * a * ((a - 1.0) - (a + 1.0) * cosW)) / a0
        b2[idx] = (a * ((a + 1.0) - (a - 1.0) * cosW - twoSqrtAAlpha)) / a0
        a1[idx] = (-2.0 * ((a - 1.0) + (a + 1.0) * cosW)) / a0
        a2[idx] = ((a + 1.0) + (a - 1.0) * cosW - twoSqrtAAlpha) / a0
    }

    private fun computeHighShelf(idx: Int, freq: Double, gainDb: Double, fs: Double) {
        if (abs(gainDb) < 0.05) {
            b0[idx] = 1.0; b1[idx] = 0.0; b2[idx] = 0.0; a1[idx] = 0.0; a2[idx] = 0.0
            return
        }
        val a = 10.0.pow(gainDb / 40.0)
        val w0 = 2.0 * PI * freq / fs
        val cosW = cos(w0)
        val sinW = sin(w0)
        val alpha = sinW / 2.0 * sqrt(2.0)
        val twoSqrtAAlpha = 2.0 * sqrt(a) * alpha
        val a0 = (a + 1.0) - (a - 1.0) * cosW + twoSqrtAAlpha
        b0[idx] = (a * ((a + 1.0) + (a - 1.0) * cosW + twoSqrtAAlpha)) / a0
        b1[idx] = (-2.0 * a * ((a - 1.0) + (a + 1.0) * cosW)) / a0
        b2[idx] = (a * ((a + 1.0) + (a - 1.0) * cosW - twoSqrtAAlpha)) / a0
        a1[idx] = (2.0 * ((a - 1.0) - (a + 1.0) * cosW)) / a0
        a2[idx] = ((a + 1.0) - (a - 1.0) * cosW - twoSqrtAAlpha) / a0
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        val remaining = inputBuffer.remaining()
        if (remaining <= 0) return

        if (coeffsDirty) updateCoefficients()

        val out = replaceOutputBuffer(remaining)
        val preampLinear = 10.0.pow(preampDb.toDouble() / 20.0)
        val width = if (monoEnabled) 0.0 else stereoWidth.toDouble().coerceIn(0.0, 1.8)
        val frameCount = remaining / (2 * channels)

        val waveStride = (frameCount / WAVEFORM_SAMPLES).coerceAtLeast(1)
        var waveIdx = 0
        val tempWave = FloatArray(WAVEFORM_SAMPLES)
        var energySum = 0.0

        for (frame in 0 until frameCount) {
            var l = inputBuffer.short.toDouble() / 32768.0
            var r = if (channels == 2) inputBuffer.short.toDouble() / 32768.0 else l

            if (masterEnabled) {
                l *= preampLinear
                r *= preampLinear

                for (f in 0 until filterCount) {
                    val outL = b0[f] * l + z1L[f]
                    z1L[f] = b1[f] * l - a1[f] * outL + z2L[f]
                    z2L[f] = b2[f] * l - a2[f] * outL
                    l = outL

                    if (channels == 2) {
                        val outR = b0[f] * r + z1R[f]
                        z1R[f] = b1[f] * r - a1[f] * outR + z2R[f]
                        z2R[f] = b2[f] * r - a2[f] * outR
                        r = outR
                    }
                }

                if (channels == 2) {
                    val mid = (l + r) * 0.5
                    val side = (l - r) * 0.5 * width
                    l = mid + side
                    r = mid - side
                }

                if (limiterEnabled) {
                    l = tanh(l)
                    r = tanh(r)
                }
            }

            val monoSample = ((l + r) * 0.5).toFloat()
            energySum += monoSample * monoSample
            if (frame % waveStride == 0 && waveIdx < WAVEFORM_SAMPLES) {
                tempWave[waveIdx++] = monoSample.coerceIn(-1f, 1f)
            }

            val sL = (l.coerceIn(-1.0, 1.0) * 32767.0).toInt().toShort()
            out.putShort(sL)
            if (channels == 2) {
                val sR = (r.coerceIn(-1.0, 1.0) * 32767.0).toInt().toShort()
                out.putShort(sR)
            }
        }

        val rms = sqrt(energySum / frameCount.coerceAtLeast(1)).toFloat().coerceIn(0f, 1f)
        synchronized(vizLock) {
            for (i in 0 until WAVEFORM_SAMPLES) waveformOut[i] = tempWave[i]
            for (b in 0 until SPECTRUM_BANDS) {
                val wA = abs(tempWave[(b * 2) % WAVEFORM_SAMPLES])
                val wB = abs(tempWave[(b * 2 + 1) % WAVEFORM_SAMPLES])
                val tilt = 1.15f - (b.toFloat() / SPECTRUM_BANDS) * 0.35f
                val target = ((wA * 0.55f + wB * 0.25f + rms * 0.85f) * tilt).coerceIn(0f, 1f)
                spectrumOut[b] = spectrumOut[b] * 0.55f + target * 0.45f
            }
        }

        out.flip()
    }
}
