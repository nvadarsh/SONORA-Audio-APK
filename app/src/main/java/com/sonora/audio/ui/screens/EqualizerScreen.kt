package com.sonora.audio.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonora.audio.model.EqBandCount
import com.sonora.audio.model.PresetCategory
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.ui.theme.GlassCard
import com.sonora.audio.ui.theme.PillTab
import com.sonora.audio.ui.theme.SonoraColors
import kotlin.math.roundToInt

@Composable
fun EqualizerScreen(
    state: SonoraUiState,
    onBack: () -> Unit,
    onToggleMaster: (Boolean) -> Unit,
    onSelectBandCount: (EqBandCount) -> Unit,
    onBandGainChange: (Int, Float) -> Unit,
    onPreampChange: (Float) -> Unit,
    onToggleBassBoost: (Boolean) -> Unit,
    onBassStrengthChange: (Int) -> Unit,
    onToggleVirtualizer: (Boolean) -> Unit,
    onVirtualizerStrengthChange: (Int) -> Unit,
    onReset: () -> Unit,
    onSavePreset: (String, PresetCategory) -> Unit,
    onOpenPresets: () -> Unit
) {
    val accent = state.theme.accentColor
    var showSaveDialog by remember { mutableStateOf(false) }
    var presetName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.ArrowBackIosNew, "Back", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Text(
                text = "Equalizer",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (state.masterEnabled) accent.copy(alpha = 0.2f) else Color(0xFF141720))
                    .border(1.dp, if (state.masterEnabled) accent else SonoraColors.Hairline, CircleShape)
                    .clickable { onToggleMaster(!state.masterEnabled) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.GraphicEq,
                        contentDescription = "Master",
                        tint = if (state.masterEnabled) Color.White else SonoraColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (state.masterEnabled) "ON" else "OFF",
                        color = if (state.masterEnabled) Color.White else SonoraColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Band Mode Selector Pills (5 / 10 / 15 / 31)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EqBandCount.entries.forEach { mode ->
                PillTab(
                    label = mode.label,
                    selected = state.bandCount == mode,
                    accent = accent,
                    onClick = { onSelectBandCount(mode) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Glowing Smooth Bezier EQ Graph
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp),
            theme = state.theme,
            cornerRadius = 18.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("+12dB", color = SonoraColors.TextSecondary, fontSize = 10.sp)
                    Text("0dB", color = SonoraColors.TextSecondary, fontSize = 10.sp)
                    Text("-12dB", color = SonoraColors.TextSecondary, fontSize = 10.sp)
                }

                EqCurveCanvas(
                    gains = state.bandGains,
                    accent = accent,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 34.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                )
            }
        }

        // Vertical Sliders Row
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(186.dp),
            theme = state.theme,
            cornerRadius = 18.dp
        ) {
            val isScrollable = state.bandCount.count > 10
            val rowMod = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 12.dp)
                .let { if (isScrollable) it.horizontalScroll(rememberScrollState()) else it }

            Row(
                modifier = rowMod,
                horizontalArrangement = if (isScrollable) Arrangement.spacedBy(10.dp) else Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                state.bandCount.labels.forEachIndexed { idx, freqLabel ->
                    val gain = state.bandGains.getOrElse(idx) { 0f }
                    VerticalEqBandSlider(
                        label = freqLabel,
                        gainDb = gain,
                        accent = accent,
                        onGainChange = { onBandGainChange(idx, it) }
                    )
                }
            }
        }

        // Preamp Row
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            theme = state.theme,
            cornerRadius = 16.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Preamp", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text(
                        text = "${if (state.preampDb >= 0f) "+" else ""}${state.preampDb.roundToInt()}dB",
                        color = accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Slider(
                    value = state.preampDb,
                    onValueChange = onPreampChange,
                    valueRange = -12f..12f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = accent,
                        inactiveTrackColor = Color(0xFF232836)
                    )
                )
            }
        }

        // Bass Boost & Virtualizer Toggles Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassCard(
                modifier = Modifier.weight(1f),
                theme = state.theme,
                cornerRadius = 16.dp,
                highlighted = state.bassBoostEnabled
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.GraphicEq, null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Bass Boost", color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Switch(
                            checked = state.bassBoostEnabled,
                            onCheckedChange = onToggleBassBoost,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = accent.copy(alpha = 0.45f)
                            )
                        )
                    }
                    if (state.bassBoostEnabled) {
                        Slider(
                            value = state.bassBoostStrength.toFloat(),
                            onValueChange = { onBassStrengthChange(it.toInt()) },
                            valueRange = 0f..1000f,
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = accent)
                        )
                    }
                }
            }

            GlassCard(
                modifier = Modifier.weight(1f),
                theme = state.theme,
                cornerRadius = 16.dp,
                highlighted = state.virtualizerEnabled
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.SurroundSound, null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Virtualizer", color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Switch(
                            checked = state.virtualizerEnabled,
                            onCheckedChange = onToggleVirtualizer,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = accent.copy(alpha = 0.45f)
                            )
                        )
                    }
                    if (state.virtualizerEnabled) {
                        Slider(
                            value = state.virtualizerStrength.toFloat(),
                            onValueChange = { onVirtualizerStrengthChange(it.toInt()) },
                            valueRange = 0f..1000f,
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = accent)
                        )
                    }
                }
            }
        }

        // Bottom Actions: Reset / Save Preset / More
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            EqActionCircle("Reset", Icons.Rounded.Refresh, onReset)
            EqActionCircle("Save Preset", Icons.Rounded.Save) { showSaveDialog = true }
            EqActionCircle("More", Icons.Rounded.MoreHoriz, onOpenPresets)
        }
        Spacer(Modifier.height(10.dp))
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = Color(0xFF141720),
            title = { Text("Save Custom Preset", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = presetName,
                    onValueChange = { presetName = it },
                    placeholder = { Text("e.g. Night Lo-Fi") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSavePreset(presetName, PresetCategory.MUSIC)
                    presetName = ""
                    showSaveDialog = false
                }) {
                    Text("Save", color = accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel", color = SonoraColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
fun EqCurveCanvas(
    gains: List<Float>,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val midY = h / 2f

        // Subtle gridlines
        for (i in 0..4) {
            val y = h * (i / 4f)
            drawLine(
                color = Color.White.copy(alpha = if (i == 2) 0.18f else 0.06f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f
            )
        }

        if (gains.size < 2) return@Canvas
        val pts = gains.mapIndexed { idx, g ->
            val x = (idx.toFloat() / (gains.size - 1)) * w
            val y = midY - (g / 12f) * (h * 0.44f)
            Offset(x, y)
        }

        val strokePath = Path().apply {
            moveTo(pts.first().x, pts.first().y)
            for (i in 0 until pts.lastIndex) {
                val p0 = pts[i]
                val p1 = pts[i + 1]
                val cx = (p0.x + p1.x) / 2f
                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
            }
        }

        val fillPath = Path().apply {
            addPath(strokePath)
            lineTo(pts.last().x, h)
            lineTo(pts.first().x, h)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                listOf(accent.copy(alpha = 0.28f), Color.Transparent)
            )
        )
        drawPath(
            path = strokePath,
            color = accent.copy(alpha = 0.35f),
            style = Stroke(width = 8f, cap = StrokeCap.Round)
        )
        drawPath(
            path = strokePath,
            color = Color.White,
            style = Stroke(width = 2.6f, cap = StrokeCap.Round)
        )

        pts.forEach { p ->
            drawCircle(color = accent.copy(alpha = 0.35f), radius = 8f, center = p)
            drawCircle(color = Color.White, radius = 3.5f, center = p)
        }
    }
}

@Composable
private fun VerticalEqBandSlider(
    label: String,
    gainDb: Float,
    accent: Color,
    onGainChange: (Float) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(26.dp)
    ) {
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(132.dp)
                .pointerInput(label) {
                    detectTapGestures { offset ->
                        val yRatio = (offset.y / size.height).coerceIn(0f, 1f)
                        val newGain = (1f - yRatio) * 24f - 12f
                        onGainChange((newGain * 2f).roundToInt() / 2f)
                    }
                }
                .pointerInput(label) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val yRatio = (change.position.y / size.height).coerceIn(0f, 1f)
                        val newGain = (1f - yRatio) * 24f - 12f
                        onGainChange((newGain * 2f).roundToInt() / 2f)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val norm = ((gainDb + 12f) / 24f).coerceIn(0f, 1f)
                val thumbY = size.height * (1f - norm)

                // Track background
                drawLine(
                    color = Color(0xFF232735),
                    start = Offset(cx, 6f),
                    end = Offset(cx, size.height - 6f),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
                // Active track from center
                drawLine(
                    color = accent,
                    start = Offset(cx, size.height / 2f),
                    end = Offset(cx, thumbY),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
                // Metallic thumb knob
                drawCircle(color = accent.copy(alpha = 0.3f), radius = 14f, center = Offset(cx, thumbY))
                drawCircle(color = Color.White, radius = 8.5f, center = Offset(cx, thumbY))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            color = SonoraColors.TextSecondary,
            fontSize = 9.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun EqActionCircle(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color(0xFF141720))
                .border(1.dp, SonoraColors.Hairline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, label, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = SonoraColors.TextSecondary, fontSize = 11.sp)
    }
}
