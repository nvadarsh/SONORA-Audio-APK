package com.sonora.audio.model

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color

enum class EqBandCount(val count: Int, val label: String, val frequencies: List<Float>, val labels: List<String>) {
    BAND_5(
        5, "5 Band",
        listOf(60f, 230f, 910f, 3600f, 14000f),
        listOf("60", "230", "910", "3.6k", "14k")
    ),
    BAND_10(
        10, "10 Band",
        listOf(32f, 64f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f),
        listOf("32", "64", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")
    ),
    BAND_15(
        15, "15 Band",
        listOf(25f, 40f, 63f, 100f, 160f, 250f, 400f, 630f, 1000f, 1600f, 2500f, 4000f, 6300f, 10000f, 16000f),
        listOf("25", "40", "63", "100", "160", "250", "400", "630", "1k", "1.6k", "2.5k", "4k", "6.3k", "10k", "16k")
    ),
    BAND_31(
        31, "31 Band",
        listOf(
            20f, 25f, 31.5f, 40f, 50f, 63f, 80f, 100f, 125f, 160f,
            200f, 250f, 315f, 400f, 500f, 630f, 800f, 1000f, 1250f, 1600f,
            2000f, 2500f, 3150f, 4000f, 5000f, 6300f, 8000f, 10000f, 12500f, 16000f, 20000f
        ),
        listOf(
            "20", "25", "31", "40", "50", "63", "80", "100", "125", "160",
            "200", "250", "315", "400", "500", "630", "800", "1k", "1.2k", "1.6k",
            "2k", "2.5k", "3.1k", "4k", "5k", "6.3k", "8k", "10k", "12k", "16k", "20k"
        )
    )
}

enum class VisualizerMode(val label: String) {
    SPECTRUM("Spectrum"),
    WAVEFORM("Waveform"),
    CIRCLE("Circle"),
    NEON("Neon")
}

enum class UiStyleMode(val label: String) {
    DEFAULT("Default"),
    GLASS("Glass"),
    NEON("Neon"),
    AMOLED("AMOLED")
}

enum class PresetCategory(val label: String) {
    ALL("All"),
    MUSIC("Music"),
    GAMING("Gaming"),
    MOVIES("Movies")
}

data class AudioPreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: PresetCategory,
    val gains10Band: List<Float>,
    val preampDb: Float = 0f,
    val bassBoost: Int = 0,
    val virtualizer: Int = 0,
    val isCustom: Boolean = false
)

data class TwsDeviceProfile(
    val id: String,
    val name: String,
    val brand: String,
    val codecHint: String,
    val gains10Band: List<Float>,
    val bassBoost: Int,
    val virtualizer: Int,
    val tuningNotes: String
)

data class ExternalMediaState(
    val title: String = "No External Audio",
    val artist: String = "Play Spotify, YT Music, or YouTube",
    val sourceApp: String = "Global Engine Ready",
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 228000L,
    val albumArt: Bitmap? = null,
    val hasNotificationAccess: Boolean = false
)

data class ConnectedAudioDevice(
    val name: String = "Phone Speaker",
    val typeLabel: String = "Internal Output",
    val isBluetooth: Boolean = false,
    val isConnected: Boolean = false,
    val sampleRateHint: String = "48 kHz / 24-bit"
)

data class ThemeConfig(
    val accentHex: Long = 0xFFE2E8F0,
    val backgroundIndex: Int = 0,
    val uiStyle: UiStyleMode = UiStyleMode.DEFAULT,
    val bannerStyleIndex: Int = 0,
    val showHeroBanner: Boolean = true,
    val showEqStatusCard: Boolean = true,
    val showMiniPlayer: Boolean = true,
    val compactQuickGrid: Boolean = false,
    val cardCornerRadiusDp: Int = 18,
    val glowIntensity: Float = 0.70f
) {
    val accentColor: Color get() = Color(accentHex)
}

data class SonoraUiState(
    val masterEnabled: Boolean = true,
    val globalMixFallback: Boolean = true,
    val activeSessionId: Int = 0,
    val activeSessionPackage: String = "Global Output Mix",
    val bandCount: EqBandCount = EqBandCount.BAND_10,
    val bandGains: List<Float> = List(10) { 0f },
    val preampDb: Float = 0f,
    val bassBoostEnabled: Boolean = false,
    val bassBoostStrength: Int = 450,
    val virtualizerEnabled: Boolean = false,
    val virtualizerStrength: Int = 350,
    val limiterEnabled: Boolean = true,
    val loudnessGainMb: Int = 0,
    val activePresetName: String = "Normal",
    val presets: List<AudioPreset> = DefaultCatalog.presets,
    val twsProfiles: List<TwsDeviceProfile> = DefaultCatalog.twsProfiles,
    val selectedTwsProfileId: String = "",
    val selectedTwsQuickMode: String = "Normal",
    val autoApplyTws: Boolean = true,
    val connectedDevice: ConnectedAudioDevice = ConnectedAudioDevice(),
    val externalMedia: ExternalMediaState = ExternalMediaState(),
    val visualizerMode: VisualizerMode = VisualizerMode.CIRCLE,
    val visualizerHue: Float = 210f,
    val visualizerSpeed: Float = 0.70f,
    val visualizerSensitivity: Float = 0.80f,
    val fftBars: List<Float> = List(64) { 0.15f },
    val waveformSamples: List<Float> = List(64) { 0f },
    val theme: ThemeConfig = ThemeConfig(),
    val persistentNotification: Boolean = true
)

object DefaultCatalog {
    val presets = listOf(
        AudioPreset(
            id = "bass_boost",
            name = "Bass Boost",
            subtitle = "Deep Bass",
            category = PresetCategory.MUSIC,
            gains10Band = listOf(6.5f, 5.5f, 3.8f, 1.5f, 0.0f, -0.5f, 0.5f, 1.5f, 2.0f, 2.5f),
            preampDb = -1.5f,
            bassBoost = 650,
            virtualizer = 150
        ),
        AudioPreset(
            id = "vocal",
            name = "Vocal",
            subtitle = "Clear Vocals",
            category = PresetCategory.MUSIC,
            gains10Band = listOf(-1.5f, -1.0f, 0.0f, 1.8f, 3.5f, 4.2f, 3.5f, 2.0f, 0.8f, 0.0f),
            preampDb = 0f,
            bassBoost = 100,
            virtualizer = 200
        ),
        AudioPreset(
            id = "rock",
            name = "Rock",
            subtitle = "Powerful Sound",
            category = PresetCategory.MUSIC,
            gains10Band = listOf(4.5f, 3.5f, 2.0f, 0.5f, -1.0f, -0.5f, 1.5f, 3.0f, 4.0f, 4.5f),
            preampDb = -1.0f,
            bassBoost = 350,
            virtualizer = 250
        ),
        AudioPreset(
            id = "classical",
            name = "Classical",
            subtitle = "Pure Audio",
            category = PresetCategory.MUSIC,
            gains10Band = listOf(0.5f, 0.5f, 0.0f, 0.0f, 0.0f, 0.5f, 1.2f, 2.0f, 2.5f, 3.0f),
            preampDb = 0f,
            bassBoost = 0,
            virtualizer = 300
        ),
        AudioPreset(
            id = "gaming",
            name = "Gaming",
            subtitle = "Low Latency",
            category = PresetCategory.GAMING,
            gains10Band = listOf(2.0f, 1.0f, -0.5f, 0.5f, 2.0f, 3.5f, 5.0f, 5.5f, 3.5f, 2.0f),
            preampDb = 0.5f,
            bassBoost = 200,
            virtualizer = 500
        ),
        AudioPreset(
            id = "cinematic",
            name = "Cinematic",
            subtitle = "Surround Sound",
            category = PresetCategory.MOVIES,
            gains10Band = listOf(5.0f, 4.0f, 2.0f, 1.0f, 1.5f, 2.5f, 2.0f, 3.0f, 3.5f, 4.0f),
            preampDb = -1.0f,
            bassBoost = 500,
            virtualizer = 700
        ),
        AudioPreset(
            id = "v_shape_hifi",
            name = "V-Shape Hi-Fi",
            subtitle = "Crisp & Punchy",
            category = PresetCategory.MUSIC,
            gains10Band = listOf(3.5f, 4.0f, 2.5f, 1.0f, 0.0f, -0.5f, 1.0f, 2.0f, 3.0f, 3.5f),
            preampDb = -0.5f,
            bassBoost = 250,
            virtualizer = 200
        ),
        AudioPreset(
            id = "lofi_spatial",
            name = "Lo-Fi Spatial",
            subtitle = "Warm & Wide",
            category = PresetCategory.MUSIC,
            gains10Band = listOf(6.0f, 4.5f, 3.0f, 1.5f, 0.0f, -1.5f, -2.5f, -4.0f, -5.0f, -6.0f),
            preampDb = -0.5f,
            bassBoost = 320,
            virtualizer = 480
        ),
        AudioPreset(
            id = "night",
            name = "Night",
            subtitle = "Low-Vol Clarity",
            category = PresetCategory.MOVIES,
            gains10Band = listOf(-2.0f, -1.5f, -0.5f, 1.0f, 2.5f, 3.0f, 2.0f, 0.5f, -1.0f, -2.0f),
            preampDb = 1.0f,
            bassBoost = 0,
            virtualizer = 220
        ),
        AudioPreset(
            id = "acoustic",
            name = "Acoustic",
            subtitle = "Natural Strings",
            category = PresetCategory.MUSIC,
            gains10Band = listOf(1.5f, 2.0f, 1.5f, 0.5f, 0.5f, 1.0f, 2.0f, 2.5f, 3.0f, 2.5f),
            preampDb = 0f,
            bassBoost = 120,
            virtualizer = 260
        ),
        AudioPreset(
            id = "treble_air",
            name = "Treble Air",
            subtitle = "Open Sparkle",
            category = PresetCategory.MUSIC,
            gains10Band = listOf(-0.5f, 0.0f, 0.0f, 0.0f, 0.5f, 1.5f, 3.0f, 4.5f, 5.5f, 6.0f),
            preampDb = -0.5f,
            bassBoost = 0,
            virtualizer = 350
        ),
        AudioPreset(
            id = "deep_sub",
            name = "Deep Sub",
            subtitle = "Sub-Bass Punch",
            category = PresetCategory.MUSIC,
            gains10Band = listOf(8.0f, 6.5f, 4.0f, 1.0f, -0.5f, -1.0f, 0.0f, 1.0f, 1.5f, 1.5f),
            preampDb = -2.0f,
            bassBoost = 800,
            virtualizer = 180
        ),
        AudioPreset(
            id = "podcast",
            name = "Podcast",
            subtitle = "Voice Focus",
            category = PresetCategory.MOVIES,
            gains10Band = listOf(-4.0f, -3.0f, -1.5f, 0.5f, 2.5f, 4.0f, 3.5f, 2.0f, 0.0f, -1.5f),
            preampDb = 0.5f,
            bassBoost = 0,
            virtualizer = 0
        )
    )

    val twsProfiles = listOf(
        TwsDeviceProfile(
            id = "nothing_ear_a",
            name = "Nothing Ear (a)",
            brand = "Nothing",
            codecHint = "LDAC / AAC",
            gains10Band = listOf(2.0f, 1.5f, 0.5f, 0.0f, 0.5f, 1.2f, 1.8f, 2.2f, 1.5f, 1.0f),
            bassBoost = 250,
            virtualizer = 200,
            tuningNotes = "Tightens sub-bass punch and opens upper-mid vocal clarity."
        ),
        TwsDeviceProfile(
            id = "boult_astro_neo",
            name = "Boult Astro Neo",
            brand = "Boult",
            codecHint = "AAC / SBC",
            gains10Band = listOf(3.5f, 4.0f, 2.5f, 1.0f, 0.0f, -0.5f, 1.0f, 2.0f, 3.0f, 3.5f),
            bassBoost = 200,
            virtualizer = 180,
            tuningNotes = "Balanced V-shape curve tuned for clean highs without mid-bass mud."
        ),
        TwsDeviceProfile(
            id = "airpods_pro_2",
            name = "AirPods Pro 2",
            brand = "Apple",
            codecHint = "AAC",
            gains10Band = listOf(1.5f, 1.0f, 0.0f, -0.5f, 0.5f, 1.0f, 1.5f, 2.0f, 2.5f, 2.0f),
            bassBoost = 150,
            virtualizer = 250,
            tuningNotes = "Subtle air extension and refined sub-bass warmth."
        ),
        TwsDeviceProfile(
            id = "sony_wf1000xm5",
            name = "Sony WF-1000XM5",
            brand = "Sony",
            codecHint = "LDAC",
            gains10Band = listOf(1.0f, 0.5f, -1.0f, -0.5f, 0.5f, 1.5f, 2.5f, 3.0f, 2.5f, 2.0f),
            bassBoost = 100,
            virtualizer = 220,
            tuningNotes = "Clears warm upper-bass veil and lifts sparkle above 4kHz."
        ),
        TwsDeviceProfile(
            id = "galaxy_buds2_pro",
            name = "Galaxy Buds2 Pro",
            brand = "Samsung",
            codecHint = "SSC / AAC",
            gains10Band = listOf(1.5f, 1.0f, 0.0f, 0.5f, 0.5f, 0.0f, -0.5f, 0.5f, 1.5f, 1.0f),
            bassBoost = 150,
            virtualizer = 200,
            tuningNotes = "Tames 4kHz sibilance while preserving Harman detail."
        ),
        TwsDeviceProfile(
            id = "oneplus_buds_3",
            name = "OnePlus Buds 3",
            brand = "OnePlus",
            codecHint = "LHDC / AAC",
            gains10Band = listOf(1.0f, 0.5f, -0.5f, 0.0f, 1.0f, 1.8f, 2.0f, 1.5f, 2.0f, 2.5f),
            bassBoost = 120,
            virtualizer = 240,
            tuningNotes = "Balances dual-driver bass response with crisp treble imaging."
        )
    )

    val accentSwatches = listOf(
        0xFFE2E8F0L, // Silver Chrome
        0xFF38BDF8L, // Ice Blue
        0xFFC084FCL, // Violet Glow
        0xFFFB7185L, // Coral Pulse
        0xFF4ADE80L, // Emerald
        0xFF22C55EL  // Neon Green
    )
}

fun resampleGains(sourceGains: List<Float>, targetCount: Int): List<Float> {
    if (sourceGains.isEmpty()) return List(targetCount) { 0f }
    if (sourceGains.size == targetCount) return sourceGains
    if (targetCount == 1) return listOf(sourceGains.average().toFloat())
    return List(targetCount) { idx ->
        val pos = idx.toFloat() * (sourceGains.size - 1) / (targetCount - 1)
        val lo = pos.toInt().coerceIn(0, sourceGains.lastIndex)
        val hi = (lo + 1).coerceIn(0, sourceGains.lastIndex)
        val frac = pos - lo
        (sourceGains[lo] * (1f - frac) + sourceGains[hi] * frac).coerceIn(-12f, 12f)
    }
}
