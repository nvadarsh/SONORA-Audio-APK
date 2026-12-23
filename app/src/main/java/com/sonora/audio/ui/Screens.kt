package com.sonora.audio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sonora.audio.audio.DspUiState
import com.sonora.audio.audio.EqPreset
import com.sonora.audio.audio.SonoraAudioEngine
import com.sonora.audio.audio.SonoraAudioProcessor
import com.sonora.audio.player.PlayerUiState
import com.sonora.audio.ui.theme.AccentPalette
import com.sonora.audio.ui.theme.LocalSonoraColors
import com.sonora.audio.ui.theme.SurfaceMode
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SonoraCard(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val c = LocalSonoraColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(c.surface)
            .border(1.dp, c.divider, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

@Composable
fun HomeTab(
    dsp: DspUiState,
    player: PlayerUiState,
    onOpenSettings: () -> Unit,
    onGoPlayer: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit
) {
    val c = LocalSonoraColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("SONORA AUDIO ENGINE", style = MaterialTheme.typography.labelSmall, color = c.accentPrimary)
                Text("Studio Console", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Rounded.Settings, "Settings", tint = c.textSecondary)
            }
        }

        SonoraCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Master DSP Engine", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                    Text(
                        if (dsp.masterEnabled) "Active • ${dsp.activePresetName}" else "Bypassed (Pure Direct)",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (dsp.masterEnabled) c.accentPrimary else c.textSecondary
                    )
                }
                Switch(checked = dsp.masterEnabled, onCheckedChange = SonoraAudioEngine::setMasterEnabled)
            }
        }

        SonoraCard(modifier = Modifier.clickable(onClick = onGoPlayer)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.surfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    if (player.currentTrack != null) {
                        AsyncImage(
                            model = player.currentTrack.albumArtUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Rounded.MusicNote, null, tint = c.accentPrimary)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        player.currentTrack?.title ?: "No Track Playing",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        player.currentTrack?.artist ?: "Tap to browse local music",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                        maxLines = 1
                    )
                }
                IconButton(
                    onClick = onTogglePlay,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(c.accentPrimary)
                ) {
                    Icon(
                        if (player.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        null,
                        tint = Color(0xFF06090F)
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.Rounded.SkipNext, null, tint = c.textPrimary)
                }
            }
        }

        SonoraCard {
            Text("Quick Studio Presets", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SonoraAudioEngine.builtInPresets.take(6).forEach { preset ->
                    FilterChip(
                        selected = dsp.activePresetId == preset.id,
                        onClick = { SonoraAudioEngine.applyPreset(preset) },
                        label = { Text(preset.name) }
                    )
                }
            }
        }

        SonoraCard {
            Text("Quick Bass & Spatial", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
            LabeledSlider("Bass Boost", "${(dsp.bassBoost * 100).roundToInt()}%", dsp.bassBoost, 0f..1f, SonoraAudioEngine::setBassBoost)
            LabeledSlider("Stereo Width", "${(dsp.stereoWidth * 100).roundToInt()}%", dsp.stereoWidth, 0f..1.8f, SonoraAudioEngine::setStereoWidth)
        }
        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun EqualizerTab(dsp: DspUiState) {
    val c = LocalSonoraColors.current
    val labels = listOf("32", "64", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("10-BAND BIQUAD EQ", style = MaterialTheme.typography.labelSmall, color = c.accentPrimary)
                Text(dsp.activePresetName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = SonoraAudioEngine::resetFlat) {
                    Icon(Icons.Rounded.RestartAlt, "Reset flat", tint = c.textSecondary)
                }
                Switch(checked = dsp.eqEnabled, onCheckedChange = SonoraAudioEngine::setEqEnabled)
            }
        }

        SonoraCard {
            Canvas(modifier = Modifier.fillMaxWidth().height(96.dp)) {
                val midY = size.height * 0.5f
                drawLine(c.divider, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 2f)
                val path = Path()
                dsp.bands.forEachIndexed { idx, gain ->
                    val x = (idx.toFloat() / (dsp.bands.lastIndex)) * size.width
                    val y = midY - (gain / 12f) * (size.height * 0.42f)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    drawCircle(c.accentPrimary, radius = 5f, center = Offset(x, y))
                }
                drawPath(path, Brush.horizontalGradient(listOf(c.accentPrimary, c.accentSecondary)), style = Stroke(4f, cap = StrokeCap.Round))
            }
        }

        SonoraCard {
            LabeledSlider(
                "Preamp Gain",
                String.format(Locale.US, "%+.1f dB", dsp.preampDb),
                dsp.preampDb,
                -12f..12f,
                SonoraAudioEngine::setPreampDb
            )
            dsp.bands.forEachIndexed { idx, gain ->
                LabeledSlider(
                    "${labels[idx]} Hz",
                    String.format(Locale.US, "%+.1f dB", gain),
                    gain,
                    -12f..12f
                ) { SonoraAudioEngine.setBandGain(idx, it) }
            }
        }
        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun EffectsTab(dsp: DspUiState) {
    val c = LocalSonoraColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("REAL-TIME DSP FX", style = MaterialTheme.typography.labelSmall, color = c.accentPrimary)
        Text("Effects Rack", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)

        SonoraCard {
            LabeledSlider("Low-Shelf Bass Boost", "${(dsp.bassBoost * 100).roundToInt()}%", dsp.bassBoost, 0f..1f, SonoraAudioEngine::setBassBoost)
            LabeledSlider("High-Shelf Treble Air", "${(dsp.trebleBoost * 100).roundToInt()}%", dsp.trebleBoost, 0f..1f, SonoraAudioEngine::setTrebleBoost)
            LabeledSlider("Stereo Widener", "${(dsp.stereoWidth * 100).roundToInt()}%", dsp.stereoWidth, 0f..1.8f, SonoraAudioEngine::setStereoWidth)
        }

        SonoraCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Soft Clipping Limiter", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                    Text("Prevents harsh digital distortion on heavy bass", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
                Switch(checked = dsp.limiterEnabled, onCheckedChange = SonoraAudioEngine::setLimiterEnabled)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Mono Fold-Down", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                    Text("Sum L+R channels for single-earbud listening", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
                Switch(checked = dsp.monoEnabled, onCheckedChange = SonoraAudioEngine::setMonoEnabled)
            }
        }
        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun PresetsTab(dsp: DspUiState) {
    val c = LocalSonoraColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("STUDIO PRESETS", style = MaterialTheme.typography.labelSmall, color = c.accentPrimary)
        Text("Sound Profiles", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)

        SonoraAudioEngine.builtInPresets.forEach { preset: EqPreset ->
            val selected = dsp.activePresetId == preset.id
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selected) c.accentPrimary.copy(alpha = 0.16f) else c.surface)
                    .border(1.dp, if (selected) c.accentPrimary else c.divider, RoundedCornerShape(16.dp))
                    .clickable { SonoraAudioEngine.applyPreset(preset) }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(preset.name, style = MaterialTheme.typography.titleMedium, color = if (selected) c.accentPrimary else c.textPrimary)
                    Text(preset.category, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                }
                Icon(Icons.Rounded.AutoAwesome, null, tint = if (selected) c.accentPrimary else c.textSecondary)
            }
        }
        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun VisualizerTab(batterySaver: Boolean) {
    val c = LocalSonoraColors.current
    val styles = listOf("Spectrum Bars", "Circular", "Waveform", "Retro LED")
    var styleIdx by remember { mutableIntStateOf(0) }
    var sensitivity by remember { mutableFloatStateOf(1.2f) }
    var tick by remember { mutableIntStateOf(0) }

    val bands = remember { FloatArray(SonoraAudioProcessor.SPECTRUM_BANDS) }
    val wave = remember { FloatArray(SonoraAudioProcessor.WAVEFORM_SAMPLES) }

    LaunchedEffect(batterySaver) {
        val minNanos = 1_000_000_000L / if (batterySaver) 30 else 60
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (now - last >= minNanos) {
                    last = now
                    SonoraAudioEngine.processor.readVisualizerFrame(bands, wave)
                    tick++
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("ZERO-PERMISSION PCM FFT", style = MaterialTheme.typography.labelSmall, color = c.accentPrimary)
        Text("Visualizer Studio", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF05070C))
                .border(1.dp, c.divider, RoundedCornerShape(22.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                val _t = tick
                if (_t < 0) return@Canvas
                when (styleIdx) {
                    0 -> {
                        val gap = 6f
                        val barW = ((size.width - gap * (bands.size - 1)) / bands.size).coerceAtLeast(3f)
                        for (i in bands.indices) {
                            val h = (bands[i] * sensitivity).coerceIn(0.03f, 1f) * size.height
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(c.accentPrimary, c.accentSecondary)),
                                topLeft = Offset(i * (barW + gap), size.height - h),
                                size = Size(barW, h),
                                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                            )
                        }
                    }
                    1 -> {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val r = min(cx, cy) * 0.45f
                        drawCircle(c.accentPrimary.copy(alpha = 0.4f), r, Offset(cx, cy), style = Stroke(3f))
                        for (i in bands.indices) {
                            val a = (i.toFloat() / bands.size) * 2f * PI.toFloat()
                            val len = (bands[i] * sensitivity).coerceIn(0.05f, 1f) * r * 0.95f
                            drawLine(
                                color = if (i % 2 == 0) c.accentPrimary else c.accentSecondary,
                                start = Offset(cx + cos(a) * r, cy + sin(a) * r),
                                end = Offset(cx + cos(a) * (r + len), cy + sin(a) * (r + len)),
                                strokeWidth = 6f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    2 -> {
                        val path = Path()
                        val midY = size.height / 2f
                        for (i in wave.indices) {
                            val x = (i.toFloat() / (wave.lastIndex)) * size.width
                            val y = midY - (wave[i] * sensitivity).coerceIn(-1f, 1f) * (size.height * 0.44f)
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(path, Brush.horizontalGradient(listOf(c.accentPrimary, c.accentSecondary)), style = Stroke(5f, cap = StrokeCap.Round))
                    }
                    else -> {
                        val segs = 14
                        val cols = 20
                        val gap = 6f
                        val cw = (size.width - gap * (cols - 1)) / cols
                        val ch = (size.height - gap * (segs - 1)) / segs
                        for (col in 0 until cols) {
                            val mag = (bands[col * bands.size / cols] * sensitivity).coerceIn(0f, 1f)
                            val lit = (mag * segs).roundToInt()
                            for (s in 0 until segs) {
                                val y = size.height - (s + 1) * ch - s * gap
                                val colColor = when {
                                    s >= segs - 2 -> Color(0xFFFF3B7F)
                                    s >= segs - 5 -> Color(0xFFFFB020)
                                    else -> c.accentPrimary
                                }
                                drawRoundRect(
                                    color = if (s < lit) colColor else Color.White.copy(alpha = 0.08f),
                                    topLeft = Offset(col * (cw + gap), y),
                                    size = Size(cw, ch),
                                    cornerRadius = CornerRadius(3f, 3f)
                                )
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            styles.forEachIndexed { idx, name ->
                FilterChip(selected = styleIdx == idx, onClick = { styleIdx = idx }, label = { Text(name) })
            }
        }

        SonoraCard {
            LabeledSlider("Sensitivity", String.format(Locale.US, "%.1f×", sensitivity), sensitivity, 0.5f..2.5f) { sensitivity = it }
        }
        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
fun PlayerTab(
    state: PlayerUiState,
    onRequestPermission: () -> Unit,
    onRefresh: () -> Unit,
    onPlayAt: (Int) -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onSpeed: () -> Unit
) {
    val c = LocalSonoraColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("LOCAL MEDIA3 PLAYER", style = MaterialTheme.typography.labelSmall, color = c.accentPrimary)
                Text("${state.tracks.size} Local Tracks", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = c.textPrimary)
            }
            if (state.hasPermission) {
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, "Rescan", tint = c.textSecondary)
                }
            }
        }

        if (state.currentTrack != null) {
            SonoraCard {
                Text(state.currentTrack.title, style = MaterialTheme.typography.titleMedium, color = c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(state.currentTrack.artist, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1)
                val frac = if (state.durationMs > 0L) (state.positionMs.toFloat() / state.durationMs).coerceIn(0f, 1f) else 0f
                Slider(
                    value = frac,
                    onValueChange = { onSeek((it * state.durationMs).toLong()) },
                    colors = SliderDefaults.colors(thumbColor = c.accentPrimary, activeTrackColor = c.accentPrimary)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onShuffle) { Icon(Icons.Rounded.Shuffle, null, tint = if (state.shuffle) c.accentPrimary else c.textSecondary) }
                    IconButton(onClick = onPrev) { Icon(Icons.Rounded.SkipPrevious, null, tint = c.textPrimary) }
                    IconButton(
                        onClick = onTogglePlay,
                        modifier = Modifier.size(46.dp).clip(CircleShape).background(c.accentPrimary)
                    ) {
                        Icon(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, tint = Color(0xFF06090F))
                    }
                    IconButton(onClick = onNext) { Icon(Icons.Rounded.SkipNext, null, tint = c.textPrimary) }
                    IconButton(onClick = onRepeat) { Icon(Icons.Rounded.RepeatOne, null, tint = if (state.repeatOne) c.accentPrimary else c.textSecondary) }
                    TextButton(onClick = onSpeed) { Text("${state.speed}x", color = c.accentPrimary) }
                }
            }
        }

        if (!state.hasPermission) {
            SonoraCard {
                Text("Audio Permission Required", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                Text("Grant access so SONORA can scan your local MP3/FLAC/WAV music and route it through the DSP engine.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
                Button(
                    onClick = onRequestPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = c.accentPrimary)
                ) {
                    Text("Grant Audio Access", color = Color(0xFF06090F))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(state.tracks, key = { _, t -> t.id }) { idx, track ->
                    val active = state.currentTrack?.id == track.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) c.accentPrimary.copy(alpha = 0.14f) else c.surface)
                            .border(1.dp, if (active) c.accentPrimary else c.divider, RoundedCornerShape(14.dp))
                            .clickable { onPlayAt(idx) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AsyncImage(
                            model = track.albumArtUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)).background(c.surfaceElevated)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, color = if (active) c.accentPrimary else c.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, style = MaterialTheme.typography.bodySmall, color = c.textSecondary, maxLines = 1)
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }
}

@Composable
fun SettingsSheetContent(
    surfaceMode: SurfaceMode,
    accentPalette: AccentPalette,
    batterySaver: Boolean,
    onSurfaceChange: (SurfaceMode) -> Unit,
    onAccentChange: (AccentPalette) -> Unit,
    onBatterySaverChange: (Boolean) -> Unit
) {
    val c = LocalSonoraColors.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("SONORA Settings", style = MaterialTheme.typography.titleLarge, color = c.textPrimary)
        Text("Surface Theme", style = MaterialTheme.typography.labelLarge, color = c.textSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SurfaceMode.entries.forEach { m ->
                FilterChip(selected = surfaceMode == m, onClick = { onSurfaceChange(m) }, label = { Text(m.label) })
            }
        }
        Text("Accent Palette", style = MaterialTheme.typography.labelLarge, color = c.textSecondary)
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AccentPalette.entries.forEach { p ->
                FilterChip(selected = accentPalette == p, onClick = { onAccentChange(p) }, label = { Text(p.label) })
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Battery Saver (30 FPS Cap)", color = c.textPrimary)
                Text("Reduces visualizer frame rate for 4 GB RAM devices", style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
            }
            Switch(checked = batterySaver, onCheckedChange = onBatterySaverChange)
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    val c = LocalSonoraColors.current
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = c.textPrimary)
            Text(valueText, style = MaterialTheme.typography.labelMedium, color = c.accentPrimary)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = c.accentPrimary,
                activeTrackColor = c.accentPrimary,
                inactiveTrackColor = c.divider
            )
        )
    }
}
