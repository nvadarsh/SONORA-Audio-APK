package com.sonora.audio.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sonora.audio.model.AudioPreset
import com.sonora.audio.model.DefaultCatalog
import com.sonora.audio.model.EqBandCount
import com.sonora.audio.model.PresetCategory
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.model.ThemeConfig
import com.sonora.audio.model.UiStyleMode
import com.sonora.audio.model.VisualizerMode
import com.sonora.audio.model.resampleGains
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

private val Context.sonoraDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "sonora_settings"
)

data class PersistedSonoraSnapshot(
    val masterEnabled: Boolean,
    val globalMixFallback: Boolean,
    val bandCount: EqBandCount,
    val bandGains: List<Float>,
    val preampDb: Float,
    val bassBoostEnabled: Boolean,
    val bassBoostStrength: Int,
    val virtualizerEnabled: Boolean,
    val virtualizerStrength: Int,
    val limiterEnabled: Boolean,
    val loudnessGainMb: Int,
    val activePresetName: String,
    val customPresets: List<AudioPreset>,
    val selectedTwsProfileId: String,
    val selectedTwsQuickMode: String,
    val autoApplyTws: Boolean,
    val visualizerMode: VisualizerMode,
    val visualizerHue: Float,
    val visualizerSpeed: Float,
    val visualizerSensitivity: Float,
    val theme: ThemeConfig,
    val persistentNotification: Boolean
)

class SonoraPreferences(private val context: Context) {

    private object Keys {
        val MASTER_ENABLED = booleanPreferencesKey("master_enabled")
        val GLOBAL_MIX_FALLBACK = booleanPreferencesKey("global_mix_fallback")
        val BAND_COUNT = intPreferencesKey("band_count")
        val BAND_GAINS_JSON = stringPreferencesKey("band_gains_json")
        val PREAMP_DB = floatPreferencesKey("preamp_db")
        val BASS_BOOST_ENABLED = booleanPreferencesKey("bass_boost_enabled")
        val BASS_BOOST_STRENGTH = intPreferencesKey("bass_boost_strength")
        val VIRTUALIZER_ENABLED = booleanPreferencesKey("virtualizer_enabled")
        val VIRTUALIZER_STRENGTH = intPreferencesKey("virtualizer_strength")
        val LIMITER_ENABLED = booleanPreferencesKey("limiter_enabled")
        val LOUDNESS_GAIN_MB = intPreferencesKey("loudness_gain_mb")
        val ACTIVE_PRESET_NAME = stringPreferencesKey("active_preset_name")
        val CUSTOM_PRESETS_JSON = stringPreferencesKey("custom_presets_json")
        val SELECTED_TWS_PROFILE_ID = stringPreferencesKey("selected_tws_profile_id")
        val SELECTED_TWS_QUICK_MODE = stringPreferencesKey("selected_tws_quick_mode")
        val AUTO_APPLY_TWS = booleanPreferencesKey("auto_apply_tws")
        val VISUALIZER_MODE = stringPreferencesKey("visualizer_mode")
        val VISUALIZER_HUE = floatPreferencesKey("visualizer_hue")
        val VISUALIZER_SPEED = floatPreferencesKey("visualizer_speed")
        val VISUALIZER_SENSITIVITY = floatPreferencesKey("visualizer_sensitivity")
        val THEME_ACCENT_HEX = longPreferencesKey("theme_accent_hex")
        val THEME_BG_INDEX = intPreferencesKey("theme_bg_index")
        val THEME_UI_STYLE = stringPreferencesKey("theme_ui_style")
        val THEME_BANNER_INDEX = intPreferencesKey("theme_banner_index")
        val THEME_SHOW_HERO = booleanPreferencesKey("theme_show_hero")
        val THEME_SHOW_EQ_STATUS = booleanPreferencesKey("theme_show_eq_status")
        val THEME_SHOW_MINI_PLAYER = booleanPreferencesKey("theme_show_mini_player")
        val THEME_COMPACT_GRID = booleanPreferencesKey("theme_compact_grid")
        val THEME_CORNER_RADIUS = intPreferencesKey("theme_corner_radius")
        val THEME_GLOW_INTENSITY = floatPreferencesKey("theme_glow_intensity")
        val PERSISTENT_NOTIFICATION = booleanPreferencesKey("persistent_notification")
    }

    suspend fun loadSnapshot(): PersistedSonoraSnapshot? {
        val prefs = context.sonoraDataStore.data.first()
        if (prefs.asMap().isEmpty()) return null

        val bandCountValue = prefs[Keys.BAND_COUNT] ?: EqBandCount.BAND_10.count
        val bandCount = EqBandCount.entries.firstOrNull { it.count == bandCountValue }
            ?: EqBandCount.BAND_10

        val rawGains = prefs[Keys.BAND_GAINS_JSON]?.let { parseFloatList(it) }
        val bandGains = if (rawGains != null && rawGains.isNotEmpty()) {
            resampleGains(rawGains, bandCount.count)
        } else {
            List(bandCount.count) { 0f }
        }

        val customPresets = prefs[Keys.CUSTOM_PRESETS_JSON]
            ?.let { parseCustomPresets(it) }
            ?: emptyList()

        val vizMode = prefs[Keys.VISUALIZER_MODE]
            ?.let { name -> VisualizerMode.entries.firstOrNull { it.name == name } }
            ?: VisualizerMode.CIRCLE

        val uiStyle = prefs[Keys.THEME_UI_STYLE]
            ?.let { name -> UiStyleMode.entries.firstOrNull { it.name == name } }
            ?: UiStyleMode.DEFAULT

        val twsProfileId = prefs[Keys.SELECTED_TWS_PROFILE_ID]
            ?.takeIf { id -> id.isEmpty() || DefaultCatalog.twsProfiles.any { it.id == id } }
            ?: ""

        return PersistedSonoraSnapshot(
            masterEnabled = prefs[Keys.MASTER_ENABLED] ?: true,
            globalMixFallback = prefs[Keys.GLOBAL_MIX_FALLBACK] ?: true,
            bandCount = bandCount,
            bandGains = bandGains,
            preampDb = (prefs[Keys.PREAMP_DB] ?: 0f).coerceIn(-12f, 12f),
            bassBoostEnabled = prefs[Keys.BASS_BOOST_ENABLED] ?: false,
            bassBoostStrength = (prefs[Keys.BASS_BOOST_STRENGTH] ?: 450).coerceIn(0, 1000),
            virtualizerEnabled = prefs[Keys.VIRTUALIZER_ENABLED] ?: false,
            virtualizerStrength = (prefs[Keys.VIRTUALIZER_STRENGTH] ?: 350).coerceIn(0, 1000),
            limiterEnabled = prefs[Keys.LIMITER_ENABLED] ?: true,
            loudnessGainMb = (prefs[Keys.LOUDNESS_GAIN_MB] ?: 0).coerceIn(0, 1000),
            activePresetName = prefs[Keys.ACTIVE_PRESET_NAME] ?: "Normal",
            customPresets = customPresets,
            selectedTwsProfileId = twsProfileId,
            selectedTwsQuickMode = prefs[Keys.SELECTED_TWS_QUICK_MODE] ?: "Normal",
            autoApplyTws = prefs[Keys.AUTO_APPLY_TWS] ?: true,
            visualizerMode = vizMode,
            visualizerHue = (prefs[Keys.VISUALIZER_HUE] ?: 210f).coerceIn(0f, 360f),
            visualizerSpeed = (prefs[Keys.VISUALIZER_SPEED] ?: 0.70f).coerceIn(0.1f, 1f),
            visualizerSensitivity = (prefs[Keys.VISUALIZER_SENSITIVITY] ?: 0.80f).coerceIn(0.2f, 1f),
            theme = ThemeConfig(
                accentHex = prefs[Keys.THEME_ACCENT_HEX] ?: 0xFFE2E8F0,
                backgroundIndex = (prefs[Keys.THEME_BG_INDEX] ?: 0).coerceIn(0, 3),
                uiStyle = uiStyle,
                bannerStyleIndex = (prefs[Keys.THEME_BANNER_INDEX] ?: 0).coerceIn(0, 3),
                showHeroBanner = prefs[Keys.THEME_SHOW_HERO] ?: true,
                showEqStatusCard = prefs[Keys.THEME_SHOW_EQ_STATUS] ?: true,
                showMiniPlayer = prefs[Keys.THEME_SHOW_MINI_PLAYER] ?: true,
                compactQuickGrid = prefs[Keys.THEME_COMPACT_GRID] ?: false,
                cardCornerRadiusDp = (prefs[Keys.THEME_CORNER_RADIUS] ?: 18).coerceIn(8, 28),
                glowIntensity = (prefs[Keys.THEME_GLOW_INTENSITY] ?: 0.70f).coerceIn(0f, 1f)
            ),
            persistentNotification = prefs[Keys.PERSISTENT_NOTIFICATION] ?: true
        )
    }

    suspend fun saveState(state: SonoraUiState) {
        val customPresets = state.presets.filter { it.isCustom }
        context.sonoraDataStore.edit { prefs ->
            prefs[Keys.MASTER_ENABLED] = state.masterEnabled
            prefs[Keys.GLOBAL_MIX_FALLBACK] = state.globalMixFallback
            prefs[Keys.BAND_COUNT] = state.bandCount.count
            prefs[Keys.BAND_GAINS_JSON] = JSONArray(state.bandGains.map { it.toDouble() }).toString()
            prefs[Keys.PREAMP_DB] = state.preampDb
            prefs[Keys.BASS_BOOST_ENABLED] = state.bassBoostEnabled
            prefs[Keys.BASS_BOOST_STRENGTH] = state.bassBoostStrength
            prefs[Keys.VIRTUALIZER_ENABLED] = state.virtualizerEnabled
            prefs[Keys.VIRTUALIZER_STRENGTH] = state.virtualizerStrength
            prefs[Keys.LIMITER_ENABLED] = state.limiterEnabled
            prefs[Keys.LOUDNESS_GAIN_MB] = state.loudnessGainMb
            prefs[Keys.ACTIVE_PRESET_NAME] = state.activePresetName
            prefs[Keys.CUSTOM_PRESETS_JSON] = serializeCustomPresets(customPresets)
            prefs[Keys.SELECTED_TWS_PROFILE_ID] = state.selectedTwsProfileId
            prefs[Keys.SELECTED_TWS_QUICK_MODE] = state.selectedTwsQuickMode
            prefs[Keys.AUTO_APPLY_TWS] = state.autoApplyTws
            prefs[Keys.VISUALIZER_MODE] = state.visualizerMode.name
            prefs[Keys.VISUALIZER_HUE] = state.visualizerHue
            prefs[Keys.VISUALIZER_SPEED] = state.visualizerSpeed
            prefs[Keys.VISUALIZER_SENSITIVITY] = state.visualizerSensitivity
            prefs[Keys.THEME_ACCENT_HEX] = state.theme.accentHex
            prefs[Keys.THEME_BG_INDEX] = state.theme.backgroundIndex
            prefs[Keys.THEME_UI_STYLE] = state.theme.uiStyle.name
            prefs[Keys.THEME_BANNER_INDEX] = state.theme.bannerStyleIndex
            prefs[Keys.THEME_SHOW_HERO] = state.theme.showHeroBanner
            prefs[Keys.THEME_SHOW_EQ_STATUS] = state.theme.showEqStatusCard
            prefs[Keys.THEME_SHOW_MINI_PLAYER] = state.theme.showMiniPlayer
            prefs[Keys.THEME_COMPACT_GRID] = state.theme.compactQuickGrid
            prefs[Keys.THEME_CORNER_RADIUS] = state.theme.cardCornerRadiusDp
            prefs[Keys.THEME_GLOW_INTENSITY] = state.theme.glowIntensity
            prefs[Keys.PERSISTENT_NOTIFICATION] = state.persistentNotification
        }
    }

    companion object {
        fun parseFloatList(raw: String): List<Float> = runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { idx -> arr.getDouble(idx).toFloat().coerceIn(-12f, 12f) }
        }.getOrDefault(emptyList())

        fun serializeCustomPresets(presets: List<AudioPreset>): String {
            val arr = JSONArray()
            presets.forEach { preset ->
                arr.put(
                    JSONObject().apply {
                        put("id", preset.id)
                        put("name", preset.name)
                        put("subtitle", preset.subtitle)
                        put("category", preset.category.name)
                        put("gains10Band", JSONArray(preset.gains10Band.map { it.toDouble() }))
                        put("preampDb", preset.preampDb.toDouble())
                        put("bassBoost", preset.bassBoost)
                        put("virtualizer", preset.virtualizer)
                    }
                )
            }
            return arr.toString()
        }

        fun parseCustomPresets(raw: String): List<AudioPreset> = runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val gainsArr = obj.optJSONArray("gains10Band") ?: continue
                    val rawGains = List(gainsArr.length()) { idx ->
                        gainsArr.optDouble(idx, 0.0).toFloat().coerceIn(-12f, 12f)
                    }
                    if (rawGains.isEmpty()) continue
                    val catName = obj.optString("category", PresetCategory.MUSIC.name)
                    val category = PresetCategory.entries.firstOrNull { it.name == catName }
                        ?: PresetCategory.MUSIC
                    add(
                        AudioPreset(
                            id = obj.optString("id", "custom_${System.currentTimeMillis()}_$i"),
                            name = obj.optString("name", "Custom Mix").ifBlank { "Custom Mix" },
                            subtitle = obj.optString("subtitle", "Custom Curve"),
                            category = category,
                            gains10Band = resampleGains(rawGains, 10),
                            preampDb = obj.optDouble("preampDb", 0.0).toFloat().coerceIn(-12f, 12f),
                            bassBoost = obj.optInt("bassBoost", 0).coerceIn(0, 1000),
                            virtualizer = obj.optInt("virtualizer", 0).coerceIn(0, 1000),
                            isCustom = true
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
