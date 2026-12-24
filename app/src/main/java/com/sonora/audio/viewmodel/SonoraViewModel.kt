package com.sonora.audio.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.sonora.audio.audio.AudioDeviceTracker
import com.sonora.audio.audio.AudioSessionBus
import com.sonora.audio.audio.SonoraAudioService
import com.sonora.audio.audio.SonoraDspEngine
import com.sonora.audio.data.SonoraPreferences
import com.sonora.audio.media.ExternalMediaRepository
import com.sonora.audio.model.AudioPreset
import com.sonora.audio.model.DefaultCatalog
import com.sonora.audio.model.EqBandCount
import com.sonora.audio.model.PresetCategory
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.model.ThemeConfig
import com.sonora.audio.model.TwsDeviceProfile
import com.sonora.audio.model.UiStyleMode
import com.sonora.audio.model.VisualizerMode
import com.sonora.audio.model.resampleGains
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.sin

class SonoraViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(SonoraUiState())
    val uiState: StateFlow<SonoraUiState> = _uiState.asStateFlow()

    private val preferences = SonoraPreferences(application)
    private val dspEngine = SonoraDspEngine()
    private val deviceTracker = AudioDeviceTracker(application)

    private var lastLiveVisualizerMs = 0L
    private var lastBluetoothDeviceName: String? = null
    private var hasReceivedInitialDevice = false
    private var prefsLoaded = false
    private var saveJob: Job? = null

    init {
        dspEngine.onVisualizerFrame = { fft, wave ->
            lastLiveVisualizerMs = System.currentTimeMillis()
            _uiState.update { state ->
                val sens = state.visualizerSensitivity.coerceIn(0.2f, 1.5f)
                state.copy(
                    fftBars = if (fft.isNotEmpty()) fft.map { (it * sens).coerceIn(0.05f, 1f) } else state.fftBars,
                    waveformSamples = if (wave.isNotEmpty()) wave.map { (it * sens).coerceIn(-1f, 1f) } else state.waveformSamples
                )
            }
        }

        restorePersistedState()
        deviceTracker.start()
        observeSessions()
        observeDevices()
        observeExternalMedia()
        startAmbientVisualizerLoop()
    }

    private fun restorePersistedState() {
        viewModelScope.launch {
            runCatching { preferences.loadSnapshot() }.getOrNull()?.let { snap ->
                _uiState.update { current ->
                    current.copy(
                        masterEnabled = snap.masterEnabled,
                        globalMixFallback = snap.globalMixFallback,
                        bandCount = snap.bandCount,
                        bandGains = snap.bandGains,
                        preampDb = snap.preampDb,
                        bassBoostEnabled = snap.bassBoostEnabled,
                        bassBoostStrength = snap.bassBoostStrength,
                        virtualizerEnabled = snap.virtualizerEnabled,
                        virtualizerStrength = snap.virtualizerStrength,
                        limiterEnabled = snap.limiterEnabled,
                        loudnessGainMb = snap.loudnessGainMb,
                        activePresetName = snap.activePresetName,
                        presets = snap.customPresets + DefaultCatalog.presets,
                        selectedTwsProfileId = snap.selectedTwsProfileId,
                        selectedTwsQuickMode = snap.selectedTwsQuickMode,
                        autoApplyTws = snap.autoApplyTws,
                        visualizerMode = snap.visualizerMode,
                        visualizerHue = snap.visualizerHue,
                        visualizerSpeed = snap.visualizerSpeed,
                        visualizerSensitivity = snap.visualizerSensitivity,
                        theme = snap.theme,
                        persistentNotification = snap.persistentNotification
                    )
                }
            }
            prefsLoaded = true
            syncDspEngine()
        }
    }

    private fun persistState(immediate: Boolean = false) {
        if (!prefsLoaded) return
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            if (!immediate) delay(250L)
            runCatching { preferences.saveState(_uiState.value) }
        }
    }

    private fun observeSessions() {
        viewModelScope.launch {
            AudioSessionBus.activeSession.collect { session ->
                _uiState.update {
                    it.copy(
                        activeSessionId = session.sessionId,
                        activeSessionPackage = session.packageName
                    )
                }
                syncDspEngine()
            }
        }
    }

    private fun observeDevices() {
        viewModelScope.launch {
            deviceTracker.connectedDevice.collect { device ->
                val isInitial = !hasReceivedInitialDevice
                hasReceivedInitialDevice = true
                val previousBt = lastBluetoothDeviceName
                lastBluetoothDeviceName = if (device.isBluetooth) device.name else null
                _uiState.update { it.copy(connectedDevice = device) }

                // Only auto-apply TWS curve on real Bluetooth transitions after startup
                val isNewConnection = !isInitial && device.isBluetooth && device.name != previousBt
                if (prefsLoaded && isNewConnection && _uiState.value.autoApplyTws) {
                    val matched = _uiState.value.twsProfiles.firstOrNull {
                        device.name.contains(it.brand, ignoreCase = true) ||
                            device.name.contains(it.name, ignoreCase = true)
                    }
                    if (matched != null) {
                        applyTwsProfile(matched)
                    }
                }
            }
        }
    }

    private fun observeExternalMedia() {
        viewModelScope.launch {
            ExternalMediaRepository.mediaState.collect { media ->
                _uiState.update { it.copy(externalMedia = media) }
            }
        }
        viewModelScope.launch {
            while (isActive) {
                ExternalMediaRepository.refreshSessions(getApplication())
                delay(2000L)
            }
        }
    }

    private fun startAmbientVisualizerLoop() {
        viewModelScope.launch {
            var phase = 0f
            while (isActive) {
                val now = System.currentTimeMillis()
                val state = _uiState.value
                if (now - lastLiveVisualizerMs > 900L) {
                    phase += 0.10f * (0.4f + state.visualizerSpeed)
                    val energy = if (state.masterEnabled) (0.35f + state.visualizerSensitivity * 0.55f) else 0.12f
                    val fft = List(64) { i ->
                        val bandFactor = state.bandGains.getOrElse(i % state.bandGains.size) { 0f } / 24f
                        val wave = abs(sin(phase + i * 0.24f)) * 0.65f + abs(sin(phase * 1.6f - i * 0.12f)) * 0.35f
                        ((wave * energy) + bandFactor * 0.15f).coerceIn(0.06f, 0.98f)
                    }
                    val waveform = List(64) { i ->
                        (sin(phase * 1.4f + i * 0.28f) * 0.6f * energy).coerceIn(-1f, 1f)
                    }
                    _uiState.update { it.copy(fftBars = fft, waveformSamples = waveform) }
                }
                delay(45L)
            }
        }
    }

    fun startForegroundEngine() {
        val state = _uiState.value
        if (state.persistentNotification) {
            SonoraAudioService.start(
                getApplication(),
                "${state.activePresetName} • ${state.activeSessionPackage}"
            )
        }
        syncDspEngine()
    }

    fun syncDspEngine() {
        val s = _uiState.value
        val targetSession = if (s.activeSessionId > 0) s.activeSessionId else if (s.globalMixFallback) 0 else return
        dspEngine.attachToSession(
            sessionId = targetSession,
            bandCount = s.bandCount,
            gains = s.bandGains,
            preampDb = s.preampDb,
            masterEnabled = s.masterEnabled,
            bassEnabled = s.bassBoostEnabled,
            bassStrength = s.bassBoostStrength,
            virtEnabled = s.virtualizerEnabled,
            virtStrength = s.virtualizerStrength,
            limiterEnabled = s.limiterEnabled,
            loudnessGainMb = s.loudnessGainMb
        )
    }

    fun toggleMaster(enabled: Boolean) {
        _uiState.update { it.copy(masterEnabled = enabled) }
        syncDspEngine()
        persistState(immediate = true)
    }

    fun setGlobalMixFallback(enabled: Boolean) {
        _uiState.update { it.copy(globalMixFallback = enabled) }
        syncDspEngine()
        persistState(immediate = true)
    }

    fun setBandCount(newCount: EqBandCount) {
        _uiState.update { state ->
            val resampled = resampleGains(state.bandGains, newCount.count)
            state.copy(bandCount = newCount, bandGains = resampled)
        }
        syncDspEngine()
        persistState(immediate = true)
    }

    fun setAllBandGains(gains: List<Float>, label: String = "XY Morph") {
        _uiState.update { state ->
            val resampled = resampleGains(gains, state.bandCount.count)
            state.copy(bandGains = resampled, activePresetName = label)
        }
        syncDspEngine()
        persistState()
    }

    fun exportShortPresetCode(): String {
        val s = _uiState.value
        val g10 = resampleGains(s.bandGains, 10)
        val gStr = g10.joinToString(",") { ((it * 10f).toInt() / 10f).toString() }
        val bass = if (s.bassBoostEnabled) s.bassBoostStrength else 0
        val virt = if (s.virtualizerEnabled) s.virtualizerStrength else 0
        val pre = ((s.preampDb * 10f).toInt() / 10f)
        return "SONORA1:$gStr:$pre:$bass:$virt"
    }

    fun importShortPresetCode(raw: String): Boolean = runCatching {
        val clean = raw.trim()
        if (!clean.startsWith("SONORA1:")) return false
        val parts = clean.removePrefix("SONORA1:").split(":")
        if (parts.isEmpty()) return false
        val gains = parts[0].split(",").map { it.trim().toFloat().coerceIn(-12f, 12f) }
        if (gains.isEmpty()) return false
        val pre = parts.getOrNull(1)?.toFloatOrNull()?.coerceIn(-12f, 12f) ?: 0f
        val bass = parts.getOrNull(2)?.toIntOrNull()?.coerceIn(0, 1000) ?: 0
        val virt = parts.getOrNull(3)?.toIntOrNull()?.coerceIn(0, 1000) ?: 0
        _uiState.update { state ->
            state.copy(
                bandGains = resampleGains(gains, state.bandCount.count),
                preampDb = pre,
                bassBoostEnabled = bass > 0,
                bassBoostStrength = bass.coerceAtLeast(250),
                virtualizerEnabled = virt > 0,
                virtualizerStrength = virt.coerceAtLeast(200),
                activePresetName = "Shared Code"
            )
        }
        syncDspEngine()
        persistState(immediate = true)
        true
    }.getOrDefault(false)

    fun setBandGain(index: Int, gainDb: Float) {
        _uiState.update { state ->
            val mutable = state.bandGains.toMutableList()
            if (index in mutable.indices) {
                mutable[index] = gainDb.coerceIn(-12f, 12f)
            }
            state.copy(bandGains = mutable, activePresetName = "Custom")
        }
        syncDspEngine()
        persistState()
    }

    fun setPreamp(db: Float) {
        _uiState.update { it.copy(preampDb = db.coerceIn(-12f, 12f)) }
        syncDspEngine()
        persistState()
    }

    fun toggleBassBoost(enabled: Boolean) {
        _uiState.update { it.copy(bassBoostEnabled = enabled) }
        syncDspEngine()
        persistState(immediate = true)
    }

    fun setBassBoostStrength(strength: Int) {
        _uiState.update { it.copy(bassBoostStrength = strength.coerceIn(0, 1000)) }
        syncDspEngine()
        persistState()
    }

    fun toggleVirtualizer(enabled: Boolean) {
        _uiState.update { it.copy(virtualizerEnabled = enabled) }
        syncDspEngine()
        persistState(immediate = true)
    }

    fun setVirtualizerStrength(strength: Int) {
        _uiState.update { it.copy(virtualizerStrength = strength.coerceIn(0, 1000)) }
        syncDspEngine()
        persistState()
    }

    fun toggleLimiter(enabled: Boolean) {
        _uiState.update { it.copy(limiterEnabled = enabled) }
        syncDspEngine()
        persistState(immediate = true)
    }

    fun setLoudnessGain(mb: Int) {
        _uiState.update { it.copy(loudnessGainMb = mb.coerceIn(0, 1000)) }
        syncDspEngine()
        persistState()
    }

    fun resetEq() {
        _uiState.update { state ->
            state.copy(
                bandGains = List(state.bandCount.count) { 0f },
                preampDb = 0f,
                bassBoostEnabled = false,
                virtualizerEnabled = false,
                loudnessGainMb = 0,
                activePresetName = "Flat"
            )
        }
        syncDspEngine()
        persistState(immediate = true)
    }

    fun applyPreset(preset: AudioPreset) {
        _uiState.update { state ->
            val gains = resampleGains(preset.gains10Band, state.bandCount.count)
            state.copy(
                bandGains = gains,
                preampDb = preset.preampDb,
                bassBoostEnabled = preset.bassBoost > 0,
                bassBoostStrength = preset.bassBoost.coerceAtLeast(250),
                virtualizerEnabled = preset.virtualizer > 0,
                virtualizerStrength = preset.virtualizer.coerceAtLeast(200),
                activePresetName = preset.name
            )
        }
        syncDspEngine()
        persistState(immediate = true)
    }

    fun saveCustomPreset(name: String, category: PresetCategory) {
        val cleanName = name.trim().ifEmpty { "Custom Mix" }
        val state = _uiState.value
        val gains10 = resampleGains(state.bandGains, 10)
        val newPreset = AudioPreset(
            id = "custom_${System.currentTimeMillis()}",
            name = cleanName,
            subtitle = "Custom Curve",
            category = category,
            gains10Band = gains10,
            preampDb = state.preampDb,
            bassBoost = if (state.bassBoostEnabled) state.bassBoostStrength else 0,
            virtualizer = if (state.virtualizerEnabled) state.virtualizerStrength else 0,
            isCustom = true
        )
        _uiState.update {
            it.copy(
                presets = listOf(newPreset) + it.presets,
                activePresetName = cleanName
            )
        }
        persistState(immediate = true)
    }

    fun resetTwsToNormal() {
        _uiState.update { state ->
            state.copy(
                selectedTwsProfileId = "",
                selectedTwsQuickMode = "Normal",
                bandGains = List(state.bandCount.count) { 0f },
                preampDb = 0f,
                bassBoostEnabled = false,
                virtualizerEnabled = false,
                loudnessGainMb = 0,
                activePresetName = "Normal"
            )
        }
        syncDspEngine()
        persistState(immediate = true)
    }

    fun applyTwsProfile(profile: TwsDeviceProfile) {
        if (_uiState.value.selectedTwsProfileId == profile.id) {
            resetTwsToNormal()
            return
        }
        _uiState.update { state ->
            val gains = resampleGains(profile.gains10Band, state.bandCount.count)
            state.copy(
                selectedTwsProfileId = profile.id,
                selectedTwsQuickMode = "Balanced",
                bandGains = gains,
                bassBoostEnabled = profile.bassBoost > 0,
                bassBoostStrength = profile.bassBoost,
                virtualizerEnabled = profile.virtualizer > 0,
                virtualizerStrength = profile.virtualizer,
                activePresetName = profile.name
            )
        }
        syncDspEngine()
        persistState(immediate = true)
    }

    fun applyTwsQuickMode(mode: String) {
        if (mode == "Normal" || (_uiState.value.selectedTwsQuickMode == mode && _uiState.value.selectedTwsProfileId.isEmpty())) {
            resetTwsToNormal()
            return
        }
        val base = when (mode) {
            "Bass Boost" -> listOf(5.5f, 4.5f, 3.0f, 1.0f, 0.0f, 0.0f, 1.0f, 1.5f, 2.0f, 2.0f)
            "Clear Vocals" -> listOf(-1.0f, -0.5f, 0.5f, 2.0f, 3.5f, 4.0f, 3.0f, 2.0f, 1.0f, 0.5f)
            "Night" -> listOf(-2.0f, -1.5f, -0.5f, 1.0f, 2.5f, 3.0f, 2.0f, 0.5f, -1.0f, -2.0f)
            "Lo-Fi" -> listOf(6.0f, 4.5f, 3.0f, 1.5f, 0.0f, -1.5f, -2.5f, -4.0f, -5.0f, -6.0f)
            "Acoustic" -> listOf(1.5f, 2.0f, 1.5f, 0.5f, 0.5f, 1.0f, 2.0f, 2.5f, 3.0f, 2.5f)
            "Treble Air" -> listOf(-0.5f, 0.0f, 0.0f, 0.0f, 0.5f, 1.5f, 3.0f, 4.5f, 5.5f, 6.0f)
            "Deep Sub" -> listOf(8.0f, 6.5f, 4.0f, 1.0f, -0.5f, -1.0f, 0.0f, 1.0f, 1.5f, 1.5f)
            "Podcast" -> listOf(-4.0f, -3.0f, -1.5f, 0.5f, 2.5f, 4.0f, 3.5f, 2.0f, 0.0f, -1.5f)
            else -> listOf(1.5f, 1.0f, 0.5f, 0.0f, 0.5f, 1.0f, 1.5f, 1.5f, 1.0f, 1.0f)
        }
        val useBass = mode == "Bass Boost" || mode == "Deep Sub" || mode == "Lo-Fi"
        val useVirt = mode == "Lo-Fi" || mode == "Night" || mode == "Acoustic" || mode == "Treble Air"
        _uiState.update { state ->
            state.copy(
                selectedTwsQuickMode = mode,
                bandGains = resampleGains(base, state.bandCount.count),
                bassBoostEnabled = useBass,
                bassBoostStrength = if (mode == "Deep Sub") 800 else if (mode == "Bass Boost") 650 else if (mode == "Lo-Fi") 320 else state.bassBoostStrength,
                virtualizerEnabled = useVirt,
                virtualizerStrength = if (mode == "Lo-Fi") 480 else if (mode == "Treble Air") 350 else 240,
                activePresetName = "TWS • $mode"
            )
        }
        syncDspEngine()
        persistState(immediate = true)
    }

    fun setAutoApplyTws(enabled: Boolean) {
        _uiState.update { it.copy(autoApplyTws = enabled) }
        persistState(immediate = true)
    }

    fun setVisualizerMode(mode: VisualizerMode) {
        _uiState.update { it.copy(visualizerMode = mode) }
        persistState(immediate = true)
    }

    fun setVisualizerHue(hue: Float) {
        _uiState.update { it.copy(visualizerHue = hue.coerceIn(0f, 360f)) }
        persistState()
    }

    fun setVisualizerSpeed(speed: Float) {
        _uiState.update { it.copy(visualizerSpeed = speed.coerceIn(0.1f, 1f)) }
        persistState()
    }

    fun setVisualizerSensitivity(sensitivity: Float) {
        _uiState.update { it.copy(visualizerSensitivity = sensitivity.coerceIn(0.2f, 1f)) }
        persistState()
    }

    fun updateThemeConfig(transform: (ThemeConfig) -> ThemeConfig) {
        _uiState.update { state -> state.copy(theme = transform(state.theme)) }
        persistState(immediate = true)
    }

    fun resetThemeToDefault() {
        _uiState.update { state -> state.copy(theme = ThemeConfig()) }
        persistState(immediate = true)
    }

    fun saveThemeNow() {
        persistState(immediate = true)
    }

    fun setPersistentNotification(enabled: Boolean) {
        _uiState.update { it.copy(persistentNotification = enabled) }
        if (enabled) startForegroundEngine() else SonoraAudioService.stop(getApplication())
        persistState(immediate = true)
    }

    fun exportBackupJson(): String {
        val s = _uiState.value
        val customPresets = s.presets.filter { it.isCustom }
        val themeObj = JSONObject().apply {
            put("accentHex", s.theme.accentHex)
            put("backgroundIndex", s.theme.backgroundIndex)
            put("uiStyle", s.theme.uiStyle.name)
            put("bannerStyleIndex", s.theme.bannerStyleIndex)
            put("showHeroBanner", s.theme.showHeroBanner)
            put("showEqStatusCard", s.theme.showEqStatusCard)
            put("showMiniPlayer", s.theme.showMiniPlayer)
            put("compactQuickGrid", s.theme.compactQuickGrid)
            put("cardCornerRadiusDp", s.theme.cardCornerRadiusDp)
            put("glowIntensity", s.theme.glowIntensity.toDouble())
        }
        val vizObj = JSONObject().apply {
            put("mode", s.visualizerMode.name)
            put("hue", s.visualizerHue.toDouble())
            put("speed", s.visualizerSpeed.toDouble())
            put("sensitivity", s.visualizerSensitivity.toDouble())
        }
        val obj = JSONObject().apply {
            put("app", "SONORA")
            put("version", "1.5.0")
            put("masterEnabled", s.masterEnabled)
            put("globalMixFallback", s.globalMixFallback)
            put("preset", s.activePresetName)
            put("bandCount", s.bandCount.count)
            put("preampDb", s.preampDb.toDouble())
            put("bassBoostEnabled", s.bassBoostEnabled)
            put("bassBoostStrength", s.bassBoostStrength)
            put("virtualizerEnabled", s.virtualizerEnabled)
            put("virtualizerStrength", s.virtualizerStrength)
            put("limiterEnabled", s.limiterEnabled)
            put("loudnessGainMb", s.loudnessGainMb)
            put("selectedTwsProfileId", s.selectedTwsProfileId)
            put("selectedTwsQuickMode", s.selectedTwsQuickMode)
            put("autoApplyTws", s.autoApplyTws)
            put("persistentNotification", s.persistentNotification)
            put("gains", JSONArray(s.bandGains.map { it.toDouble() }))
            put("theme", themeObj)
            put("visualizer", vizObj)
            put("customPresets", JSONArray(SonoraPreferences.serializeCustomPresets(customPresets)))
        }
        return obj.toString(2)
    }

    fun importBackupJson(raw: String): Boolean = runCatching {
        val obj = JSONObject(raw.trim())
        val arr = obj.getJSONArray("gains")
        if (arr.length() == 0) return false
        val rawGains = List(arr.length()) { arr.getDouble(it).toFloat().coerceIn(-12f, 12f) }
        val requestedCount = obj.optInt("bandCount", rawGains.size)
        val count = EqBandCount.entries.firstOrNull { it.count == requestedCount }
            ?: EqBandCount.entries.firstOrNull { it.count == rawGains.size }
            ?: EqBandCount.BAND_10
        val gains = resampleGains(rawGains, count.count)

        val current = _uiState.value
        val themeObj = obj.optJSONObject("theme")
        val restoredTheme = if (themeObj != null) {
            val styleName = themeObj.optString("uiStyle", current.theme.uiStyle.name)
            ThemeConfig(
                accentHex = themeObj.optLong("accentHex", current.theme.accentHex),
                backgroundIndex = themeObj.optInt("backgroundIndex", current.theme.backgroundIndex).coerceIn(0, 3),
                uiStyle = UiStyleMode.entries.firstOrNull { it.name == styleName } ?: current.theme.uiStyle,
                bannerStyleIndex = themeObj.optInt("bannerStyleIndex", current.theme.bannerStyleIndex).coerceIn(0, 3),
                showHeroBanner = themeObj.optBoolean("showHeroBanner", current.theme.showHeroBanner),
                showEqStatusCard = themeObj.optBoolean("showEqStatusCard", current.theme.showEqStatusCard),
                showMiniPlayer = themeObj.optBoolean("showMiniPlayer", current.theme.showMiniPlayer),
                compactQuickGrid = themeObj.optBoolean("compactQuickGrid", current.theme.compactQuickGrid),
                cardCornerRadiusDp = themeObj.optInt("cardCornerRadiusDp", current.theme.cardCornerRadiusDp).coerceIn(8, 28),
                glowIntensity = themeObj.optDouble("glowIntensity", current.theme.glowIntensity.toDouble()).toFloat().coerceIn(0f, 1f)
            )
        } else {
            current.theme
        }

        val vizObj = obj.optJSONObject("visualizer")
        val vizMode = vizObj?.optString("mode", current.visualizerMode.name)
            ?.let { name -> VisualizerMode.entries.firstOrNull { it.name == name } }
            ?: current.visualizerMode

        val restoredCustomPresets = obj.optJSONArray("customPresets")
            ?.let { SonoraPreferences.parseCustomPresets(it.toString()) }
            ?: current.presets.filter { it.isCustom }

        val twsId = obj.optString("selectedTwsProfileId", current.selectedTwsProfileId)
            .takeIf { id -> id.isEmpty() || DefaultCatalog.twsProfiles.any { it.id == id } }
            ?: current.selectedTwsProfileId

        val persistentNotif = obj.optBoolean("persistentNotification", current.persistentNotification)

        _uiState.update {
            it.copy(
                masterEnabled = obj.optBoolean("masterEnabled", it.masterEnabled),
                globalMixFallback = obj.optBoolean("globalMixFallback", it.globalMixFallback),
                bandCount = count,
                bandGains = gains,
                preampDb = obj.optDouble("preampDb", 0.0).toFloat().coerceIn(-12f, 12f),
                bassBoostEnabled = obj.optBoolean("bassBoostEnabled", false),
                bassBoostStrength = obj.optInt("bassBoostStrength", 450).coerceIn(0, 1000),
                virtualizerEnabled = obj.optBoolean("virtualizerEnabled", false),
                virtualizerStrength = obj.optInt("virtualizerStrength", 350).coerceIn(0, 1000),
                limiterEnabled = obj.optBoolean("limiterEnabled", it.limiterEnabled),
                loudnessGainMb = obj.optInt("loudnessGainMb", it.loudnessGainMb).coerceIn(0, 1000),
                activePresetName = obj.optString("preset", "Restored").ifBlank { "Restored" },
                presets = restoredCustomPresets + DefaultCatalog.presets,
                selectedTwsProfileId = twsId,
                selectedTwsQuickMode = obj.optString("selectedTwsQuickMode", it.selectedTwsQuickMode),
                autoApplyTws = obj.optBoolean("autoApplyTws", it.autoApplyTws),
                visualizerMode = vizMode,
                visualizerHue = (vizObj?.optDouble("hue", it.visualizerHue.toDouble())?.toFloat() ?: it.visualizerHue).coerceIn(0f, 360f),
                visualizerSpeed = (vizObj?.optDouble("speed", it.visualizerSpeed.toDouble())?.toFloat() ?: it.visualizerSpeed).coerceIn(0.1f, 1f),
                visualizerSensitivity = (vizObj?.optDouble("sensitivity", it.visualizerSensitivity.toDouble())?.toFloat() ?: it.visualizerSensitivity).coerceIn(0.2f, 1f),
                theme = restoredTheme,
                persistentNotification = persistentNotif
            )
        }
        if (persistentNotif) startForegroundEngine() else SonoraAudioService.stop(getApplication())
        syncDspEngine()
        persistState(immediate = true)
        true
    }.getOrDefault(false)

    fun mediaPlayPause() = ExternalMediaRepository.togglePlayPause()
    fun mediaNext() = ExternalMediaRepository.skipNext()
    fun mediaPrevious() = ExternalMediaRepository.skipPrevious()
    fun mediaSeek(ms: Long) = ExternalMediaRepository.seekTo(ms)

    override fun onCleared() {
        super.onCleared()
        saveJob?.cancel()
        deviceTracker.stop()
        dspEngine.releaseEffects()
    }
}
