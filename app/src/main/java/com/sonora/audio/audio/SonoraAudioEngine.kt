package com.sonora.audio.audio

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class EqPreset(
    val id: String,
    val name: String,
    val category: String,
    val gains: List<Float>,
    val bassBoost: Float = 0f,
    val trebleBoost: Float = 0f,
    val stereoWidth: Float = 1.0f
)

data class DspUiState(
    val masterEnabled: Boolean = true,
    val eqEnabled: Boolean = true,
    val activePresetId: String = "flat",
    val activePresetName: String = "Flat Studio",
    val bands: List<Float> = List(10) { 0f },
    val preampDb: Float = 0f,
    val bassBoost: Float = 0f,
    val trebleBoost: Float = 0f,
    val stereoWidth: Float = 1.0f,
    val limiterEnabled: Boolean = true,
    val monoEnabled: Boolean = false
)

object SonoraAudioEngine {

    val processor = SonoraAudioProcessor()

    val builtInPresets: List<EqPreset> = listOf(
        EqPreset("flat", "Flat Studio", "Reference", listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f)),
        EqPreset("bass_head", "Deep Bass", "Bass", listOf(7f, 6f, 4f, 1f, 0f, 0f, 1f, 2f, 2f, 1f), bassBoost = 0.45f),
        EqPreset("vocal", "Vocal Clarity", "Voice", listOf(-2f, -1f, 0f, 2f, 4f, 4.5f, 3f, 2f, 1f, 0f)),
        EqPreset("lofi", "Warm Lofi", "Chill", listOf(3f, 4f, 2.5f, 1f, 0f, -1f, -2f, -3f, -4f, -5f), stereoWidth = 1.2f),
        EqPreset("electronic", "Electronic", "Genre", listOf(5.5f, 4.5f, 1.5f, 0f, -1f, 1f, 2.5f, 4f, 5f, 4.5f), bassBoost = 0.25f, stereoWidth = 1.3f),
        EqPreset("rock", "Rock Punch", "Genre", listOf(4f, 3f, 1f, -1f, -1.5f, 1f, 3f, 4f, 4.5f, 3.5f)),
        EqPreset("acoustic", "Acoustic", "Genre", listOf(2f, 1.5f, 1f, 1.5f, 2f, 2f, 2.5f, 3f, 2.5f, 2f)),
        EqPreset("gaming", "FPS Footsteps", "Gaming", listOf(-4f, -3f, -1f, 1f, 3f, 4.5f, 6f, 5f, 3f, 1f), stereoWidth = 1.4f),
        EqPreset("cinema", "Cinema Wide", "Spatial", listOf(5f, 4f, 2f, 0f, 1f, 2f, 3f, 3.5f, 4f, 3f), stereoWidth = 1.55f),
        EqPreset("night", "Night Mode", "Utility", listOf(-3f, -2f, 0f, 1.5f, 2f, 2f, 1.5f, 0f, -2f, -3f)),
        EqPreset("treble", "Air & Sparkle", "Detail", listOf(0f, 0f, 0f, 0f, 0f, 1f, 2.5f, 4.5f, 6f, 6.5f), trebleBoost = 0.35f),
        EqPreset("podcast", "Podcast", "Voice", listOf(-5f, -3f, 0f, 2.5f, 4f, 4f, 2.5f, 1f, -1f, -2f))
    )

    private val _state = MutableStateFlow(DspUiState())
    val state: StateFlow<DspUiState> = _state.asStateFlow()

    @OptIn(UnstableApi::class)
    fun buildMedia3AudioSink(context: Context): AudioSink {
        return DefaultAudioSink.Builder(context)
            .setAudioProcessors(arrayOf(processor))
            .build()
    }

    fun setMasterEnabled(enabled: Boolean) {
        processor.masterEnabled = enabled
        _state.update { it.copy(masterEnabled = enabled) }
    }

    fun setEqEnabled(enabled: Boolean) {
        processor.eqEnabled = enabled
        processor.markDirty()
        _state.update { it.copy(eqEnabled = enabled) }
    }

    fun setBandGain(index: Int, gainDb: Float) {
        val clamped = gainDb.coerceIn(-12f, 12f)
        processor.setBandGain(index, clamped)
        _state.update { s ->
            val updated = s.bands.toMutableList().apply { if (index in indices) this[index] = clamped }
            s.copy(bands = updated, activePresetId = "custom", activePresetName = "Custom")
        }
    }

    fun setPreampDb(db: Float) {
        val clamped = db.coerceIn(-12f, 12f)
        processor.preampDb = clamped
        _state.update { it.copy(preampDb = clamped) }
    }

    fun setBassBoost(amount: Float) {
        val clamped = amount.coerceIn(0f, 1f)
        processor.bassBoostAmount = clamped
        processor.markDirty()
        _state.update { it.copy(bassBoost = clamped) }
    }

    fun setTrebleBoost(amount: Float) {
        val clamped = amount.coerceIn(0f, 1f)
        processor.trebleBoostAmount = clamped
        processor.markDirty()
        _state.update { it.copy(trebleBoost = clamped) }
    }

    fun setStereoWidth(width: Float) {
        val clamped = width.coerceIn(0f, 1.8f)
        processor.stereoWidth = clamped
        _state.update { it.copy(stereoWidth = clamped) }
    }

    fun setLimiterEnabled(enabled: Boolean) {
        processor.limiterEnabled = enabled
        _state.update { it.copy(limiterEnabled = enabled) }
    }

    fun setMonoEnabled(enabled: Boolean) {
        processor.monoEnabled = enabled
        _state.update { it.copy(monoEnabled = enabled) }
    }

    fun applyPreset(preset: EqPreset) {
        processor.setAllBandGains(preset.gains.toFloatArray())
        processor.bassBoostAmount = preset.bassBoost
        processor.trebleBoostAmount = preset.trebleBoost
        processor.stereoWidth = preset.stereoWidth
        processor.markDirty()
        _state.update {
            it.copy(
                activePresetId = preset.id,
                activePresetName = preset.name,
                bands = preset.gains,
                bassBoost = preset.bassBoost,
                trebleBoost = preset.trebleBoost,
                stereoWidth = preset.stereoWidth
            )
        }
    }

    fun resetFlat() = applyPreset(builtInPresets.first())
}
