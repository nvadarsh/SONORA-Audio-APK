package com.sonora.audio.audio

import android.media.audiofx.BassBoost
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import android.media.audiofx.Visualizer
import android.os.Build
import android.util.Log
import com.sonora.audio.model.EqBandCount
import kotlin.math.hypot
import kotlin.math.log10

class SonoraDspEngine {
    companion object {
        private const val TAG = "SonoraDspEngine"
    }

    private var dynamicsProcessing: DynamicsProcessing? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var visualizer: Visualizer? = null

    private var currentSessionId: Int = -1
    private var currentBandCount: EqBandCount = EqBandCount.BAND_10

    var onVisualizerFrame: ((fft: List<Float>, waveform: List<Float>) -> Unit)? = null

    @Synchronized
    fun attachToSession(
        sessionId: Int,
        bandCount: EqBandCount,
        gains: List<Float>,
        preampDb: Float,
        masterEnabled: Boolean,
        bassEnabled: Boolean,
        bassStrength: Int,
        virtEnabled: Boolean,
        virtStrength: Int,
        limiterEnabled: Boolean,
        loudnessGainMb: Int
    ): Boolean {
        if (sessionId == currentSessionId && bandCount == currentBandCount && dynamicsProcessing != null) {
            updateParameters(
                gains = gains,
                preampDb = preampDb,
                masterEnabled = masterEnabled,
                bassEnabled = bassEnabled,
                bassStrength = bassStrength,
                virtEnabled = virtEnabled,
                virtStrength = virtStrength,
                limiterEnabled = limiterEnabled,
                loudnessGainMb = loudnessGainMb
            )
            if (visualizer == null) {
                attachVisualizerSafe(sessionId)
            }
            return true
        }

        releaseEffects()
        currentSessionId = sessionId
        currentBandCount = bandCount

        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val config = DynamicsProcessing.Config.Builder(
                    DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                    2,
                    true,
                    bandCount.count,
                    false,
                    0,
                    false,
                    0,
                    true
                ).build()

                val dp = DynamicsProcessing(0, sessionId, config)
                val eq = DynamicsProcessing.Eq(true, true, bandCount.count)
                bandCount.frequencies.forEachIndexed { idx, freq ->
                    val g = gains.getOrElse(idx) { 0f }.coerceIn(-12f, 12f)
                    eq.setBand(idx, DynamicsProcessing.EqBand(true, freq, g))
                }
                dp.setPreEqAllChannelsTo(eq)
                dp.setInputGainAllChannelsTo(preampDb.coerceIn(-12f, 12f))

                val limiter = DynamicsProcessing.Limiter(
                    true,
                    limiterEnabled,
                    0,
                    1f,
                    60f,
                    10f,
                    -0.5f,
                    0f
                )
                dp.setLimiterAllChannelsTo(limiter)
                dp.enabled = masterEnabled
                dynamicsProcessing = dp
            }

            runCatching {
                bassBoost = BassBoost(0, sessionId).apply {
                    if (strengthSupported) {
                        setStrength(bassStrength.coerceIn(0, 1000).toShort())
                    }
                    enabled = masterEnabled && bassEnabled
                }
            }

            runCatching {
                virtualizer = Virtualizer(0, sessionId).apply {
                    if (strengthSupported) {
                        setStrength(virtStrength.coerceIn(0, 1000).toShort())
                    }
                    enabled = masterEnabled && virtEnabled
                }
            }

            runCatching {
                loudnessEnhancer = LoudnessEnhancer(sessionId).apply {
                    setTargetGain(loudnessGainMb.coerceIn(0, 1000))
                    enabled = masterEnabled && loudnessGainMb > 0
                }
            }

            attachVisualizerSafe(sessionId)
            true
        } catch (t: Throwable) {
            Log.w(TAG, "Failed attaching DSP to session=$sessionId: ${t.message}")
            false
        }
    }

    @Synchronized
    fun updateParameters(
        gains: List<Float>,
        preampDb: Float,
        masterEnabled: Boolean,
        bassEnabled: Boolean,
        bassStrength: Int,
        virtEnabled: Boolean,
        virtStrength: Int,
        limiterEnabled: Boolean,
        loudnessGainMb: Int
    ) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                dynamicsProcessing?.let { dp ->
                    dp.setInputGainAllChannelsTo(preampDb.coerceIn(-12f, 12f))
                    currentBandCount.frequencies.forEachIndexed { idx, freq ->
                        val g = gains.getOrElse(idx) { 0f }.coerceIn(-12f, 12f)
                        dp.setPreEqBandAllChannelsTo(idx, DynamicsProcessing.EqBand(true, freq, g))
                    }
                    dp.setLimiterAllChannelsTo(
                        DynamicsProcessing.Limiter(
                            true,
                            limiterEnabled,
                            0,
                            1f,
                            60f,
                            10f,
                            -0.5f,
                            0f
                        )
                    )
                    dp.enabled = masterEnabled
                }
            }

            bassBoost?.let {
                if (it.strengthSupported) it.setStrength(bassStrength.coerceIn(0, 1000).toShort())
                it.enabled = masterEnabled && bassEnabled
            }

            virtualizer?.let {
                if (it.strengthSupported) it.setStrength(virtStrength.coerceIn(0, 1000).toShort())
                it.enabled = masterEnabled && virtEnabled
            }

            loudnessEnhancer?.let {
                it.setTargetGain(loudnessGainMb.coerceIn(0, 1000))
                it.enabled = masterEnabled && loudnessGainMb > 0
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Update DSP failed: ${t.message}")
        }
    }

    private fun attachVisualizerSafe(sessionId: Int) {
        runCatching {
            visualizer?.release()
            val v = Visualizer(sessionId).apply {
                captureSize = Visualizer.getCaptureSizeRange()[1].coerceAtMost(1024)
                setDataCaptureListener(
                    object : Visualizer.OnDataCaptureListener {
                        override fun onWaveFormDataCapture(
                            visualizer: Visualizer?,
                            waveform: ByteArray?,
                            samplingRate: Int
                        ) {
                            if (waveform == null || waveform.isEmpty()) return
                            val step = (waveform.size / 64).coerceAtLeast(1)
                            val out = List(64) { i ->
                                val raw = waveform[(i * step).coerceAtMost(waveform.lastIndex)].toInt() and 0xFF
                                ((raw - 128) / 128f).coerceIn(-1f, 1f)
                            }
                            onVisualizerFrame?.invoke(emptyList(), out)
                        }

                        override fun onFftDataCapture(
                            visualizer: Visualizer?,
                            fft: ByteArray?,
                            samplingRate: Int
                        ) {
                            if (fft == null || fft.size < 4) return
                            val bins = 64
                            val usablePairs = (fft.size / 2 - 1).coerceAtLeast(1)
                            val out = List(bins) { idx ->
                                val pairIndex = ((idx.toFloat() / bins) * usablePairs).toInt()
                                    .coerceIn(0, usablePairs - 1)
                                val re = fft[pairIndex * 2].toFloat()
                                val im = fft[pairIndex * 2 + 1].toFloat()
                                val mag = hypot(re.toDouble(), im.toDouble()).toFloat()
                                val db = (20f * log10((mag + 1f).toDouble()).toFloat()) / 42f
                                db.coerceIn(0.04f, 1f)
                            }
                            onVisualizerFrame?.invoke(out, emptyList())
                        }
                    },
                    Visualizer.getMaxCaptureRate() / 2,
                    true,
                    true
                )
                enabled = true
            }
            visualizer = v
        }.onFailure {
            Log.w(TAG, "Visualizer unavailable (permission or session): ${it.message}")
        }
    }

    @Synchronized
    fun releaseEffects() {
        runCatching { visualizer?.enabled = false; visualizer?.release() }
        runCatching { dynamicsProcessing?.release() }
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        runCatching { loudnessEnhancer?.release() }
        visualizer = null
        dynamicsProcessing = null
        bassBoost = null
        virtualizer = null
        loudnessEnhancer = null
    }
}
