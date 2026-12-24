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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonora.audio.model.EqBandCount
import com.sonora.audio.model.PresetCategory
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.ui.theme.BeveledIconMedallion
import com.sonora.audio.ui.theme.GlassCard
import com.sonora.audio.ui.theme.MetallicHorizontalSlider
import com.sonora.audio.ui.theme.PillTab
import com.sonora.audio.ui.theme.SonoraColors
import com.sonora.audio.ui.theme.drawMetallicKnob
import kotlin.math.roundToInt

@Composable
fun EqualizerScreen(
    state: SonoraUiState,
    onBack: () -> Unit,
    onToggleMaster: (Boolean) -> Unit,
    onSelectBandCount: (EqBandCount) -> Unit,
    onBandGainChange: (Int, Float) -> Unit,
    onMorphGains: (List<Float>, String) -> Unit,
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
    var useXyPad by remember { mutableStateOf(false) }
    var xyX by remember { mutableStateOf(0.5f) }
    var xyY by remember { mutableStateOf(0.5f) }
    var presetName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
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
                    .background(if (state.masterEnabled) accent.copy(alpha = 0.22f) else Color(0xFF141720))
                    .border(
                        1.dp,
                        if (state.masterEnabled) accent else SonoraColors.Hairline,
                        CircleShape
                    )
                    .clickable { onToggleMaster(!state.masterEnabled) }
                    .padding(horizontal = 11.dp, vertical = 6.dp)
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

        // Glowing Smooth Bezier EQ Graph with Studio Cross-Hatch Grid & Metallic Nodes
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
            theme = state.theme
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
                    showVerticalGrid = true,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 36.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
                )
            }
        }

        // Mode Toggle: Sliders / XY Mood Morph Pad
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PillTab(
                label = "Sliders",
                selected = !useXyPad,
                accent = accent,
                onClick = { useXyPad = false },
                modifier = Modifier.weight(1f)
            )
            PillTab(
                label = "XY Morph Pad",
                selected = useXyPad,
                accent = accent,
                onClick = { useXyPad = true },
                modifier = Modifier.weight(1f)
            )
        }

        // 3D Vertical Sliders Row OR XY Mood Morph Pad
        if (useXyPad) {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(194.dp),
                theme = state.theme
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val nx = (offset.x / size.width).coerceIn(0f, 1f)
                                val ny = (offset.y / size.height).coerceIn(0f, 1f)
                                xyX = nx; xyY = ny
                                onMorphGains(computeXyMorphGains(nx, ny), "XY Morph")
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                val nx = (change.position.x / size.width).coerceIn(0f, 1f)
                                val ny = (change.position.y / size.height).coerceIn(0f, 1f)
                                xyX = nx; xyY = ny
                                onMorphGains(computeXyMorphGains(nx, ny), "XY Morph")
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Subtle crosshair grid
                        drawLine(Color.White.copy(alpha = 0.14f), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), 1f)
                        drawLine(Color.White.copy(alpha = 0.14f), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), 1f)
                        // Glowing metallic puck
                        val px = xyX * size.width
                        val py = xyY * size.height
                        drawMetallicKnob(
                            center = Offset(px, py),
                            radius = 15f,
                            accent = accent,
                            glowAlpha = 0.48f
                        )
                    }
                    Text("Warm", color = SonoraColors.TextSecondary, fontSize = 10.sp, modifier = Modifier.align(Alignment.TopStart))
                    Text("Vocal Clear", color = SonoraColors.TextSecondary, fontSize = 10.sp, modifier = Modifier.align(Alignment.TopEnd))
                    Text("Bass Heavy", color = SonoraColors.TextSecondary, fontSize = 10.sp, modifier = Modifier.align(Alignment.BottomStart))
                    Text("Airy Bright", color = SonoraColors.TextSecondary, fontSize = 10.sp, modifier = Modifier.align(Alignment.BottomEnd))
                }
            }
        } else GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(194.dp),
            theme = state.theme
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

        // Preamp Row with 3D Metallic Horizontal Slider
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            theme = state.theme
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
                MetallicHorizontalSlider(
                    value = state.preampDb,
                    onValueChange = onPreampChange,
                    valueRange = -12f..12f,
                    accent = accent
                )
            }
        }

        // Bass Boost & Virtualizer Toggles Row with 3D Metallic Strength Sliders
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassCard(
                modifier = Modifier.weight(1f),
                theme = state.theme,
                highlighted = state.bassBoostEnabled
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.GraphicEq, null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Bass Boost",
                            color = Color.White,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = state.bassBoostEnabled,
                            onCheckedChange = onToggleBassBoost,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = accent.copy(alpha = 0.50f)
                            )
                        )
                    }
                    if (state.bassBoostEnabled) {
                        MetallicHorizontalSlider(
                            value = state.bassBoostStrength.toFloat(),
                            onValueChange = { onBassStrengthChange(it.roundToInt()) },
                            valueRange = 0f..1000f,
                            accent = accent,
                            knobRadius = 8.5.dp,
                            trackHeight = 5.5.dp
                        )
                    }
                }
            }

            GlassCard(
                modifier = Modifier.weight(1f),
                theme = state.theme,
                highlighted = state.virtualizerEnabled
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.SurroundSound, null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Virtualizer",
                            color = Color.White,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = state.virtualizerEnabled,
                            onCheckedChange = onToggleVirtualizer,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = accent.copy(alpha = 0.50f)
                            )
                        )
                    }
                    if (state.virtualizerEnabled) {
                        MetallicHorizontalSlider(
                            value = state.virtualizerStrength.toFloat(),
                            onValueChange = { onVirtualizerStrengthChange(it.roundToInt()) },
                            valueRange = 0f..1000f,
                            accent = accent,
                            knobRadius = 8.5.dp,
                            trackHeight = 5.5.dp
                        )
                    }
                }
            }
        }

        // Bottom Actions: 3D Beveled Circles (Reset / Save Preset / More)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            EqActionCircle("Reset", Icons.Rounded.Refresh, accent, onReset)
            EqActionCircle("Save Preset", Icons.Rounded.Save, accent) { showSaveDialog = true }
            EqActionCircle("More", Icons.Rounded.MoreHoriz, accent, onOpenPresets)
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
    showVerticalGrid: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val midY = h / 2f

        // Subtle studio horizontal gridlines
        for (i in 0..4) {
            val y = h * (i / 4f)
            drawLine(
                color = Color.White.copy(alpha = if (i == 2) 0.22f else 0.06f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f
            )
        }

        // Optional vertical frequency gridlines matching studio EQ graph
        if (showVerticalGrid && gains.size >= 2) {
            val vSteps = gains.size.coerceAtMost(12)
            for (i in 0 until vSteps) {
                val x = (i.toFloat() / (vSteps - 1)) * w
                drawLine(
                    color = Color.White.copy(alpha = 0.05f),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1f
                )
            }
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
                listOf(accent.copy(alpha = 0.30f), accent.copy(alpha = 0.05f), Color.Transparent)
            )
        )
        drawPath(
            path = strokePath,
            color = accent.copy(alpha = 0.42f),
            style = Stroke(width = 10f, cap = StrokeCap.Round)
        )
        drawPath(
            path = strokePath,
            color = Color.White,
            style = Stroke(width = 2.6f, cap = StrokeCap.Round)
        )

        val nodeRadius = if (gains.size > 15) 3.2f else 5.2f
        pts.forEach { p ->
            drawCircle(color = accent.copy(alpha = 0.40f), radius = nodeRadius * 2f, center = p)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color.White, Color(0xFFB8C4D4)),
                    center = Offset(p.x - 1.2f, p.y - 1.2f),
                    radius = nodeRadius * 1.4f
                ),
                radius = nodeRadius,
                center = p
            )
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
    val currentOnGainChange by rememberUpdatedState(onGainChange)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(28.dp)
    ) {
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(140.dp)
                .pointerInput(label) {
                    detectTapGestures { offset ->
                        val pad = 12f
                        val usable = (size.height - pad * 2f).coerceAtLeast(1f)
                        val yRatio = ((offset.y - pad) / usable).coerceIn(0f, 1f)
                        val newGain = (1f - yRatio) * 24f - 12f
                        currentOnGainChange((newGain * 2f).roundToInt() / 2f)
                    }
                }
                .pointerInput(label) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val pad = 12f
                        val usable = (size.height - pad * 2f).coerceAtLeast(1f)
                        val yRatio = ((change.position.y - pad) / usable).coerceIn(0f, 1f)
                        val newGain = (1f - yRatio) * 24f - 12f
                        currentOnGainChange((newGain * 2f).roundToInt() / 2f)
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val pad = 12f
                val trackW = 6.5f
                val usableH = size.height - pad * 2f
                val norm = ((gainDb + 12f) / 24f).coerceIn(0f, 1f)
                val thumbY = pad + usableH * (1f - norm)
                val midY = pad + usableH / 2f

                // Subtle center zero tick marks
                drawLine(
                    color = Color.White.copy(alpha = 0.22f),
                    start = Offset(cx - 8f, midY),
                    end = Offset(cx - 5f, midY),
                    strokeWidth = 1.2f
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.22f),
                    start = Offset(cx + 5f, midY),
                    end = Offset(cx + 8f, midY),
                    strokeWidth = 1.2f
                )

                // Recessed groove outer rim
                drawRoundRect(
                    color = Color(0x2EFFFFFF),
                    topLeft = Offset(cx - trackW / 2f - 1f, pad - 1f),
                    size = Size(trackW + 2f, usableH + 2f),
                    cornerRadius = CornerRadius(trackW, trackW)
                )

                // Deep inner recessed slot
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color(0xFF07090D), Color(0xFF212633), Color(0xFF0B0E14)),
                        startX = cx - trackW / 2f,
                        endX = cx + trackW / 2f
                    ),
                    topLeft = Offset(cx - trackW / 2f, pad),
                    size = Size(trackW, usableH),
                    cornerRadius = CornerRadius(trackW, trackW)
                )

                // Luminous active fill from 0dB center to knob position
                val fillTop = minOf(midY, thumbY)
                val fillH = kotlin.math.abs(midY - thumbY)
                if (fillH > 1f) {
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.94f), accent)
                        ),
                        topLeft = Offset(cx - trackW / 2f + 0.5f, fillTop),
                        size = Size(trackW - 1f, fillH),
                        cornerRadius = CornerRadius(trackW, trackW)
                    )
                }

                // 3D Brushed-Chrome Spherical Knob
                drawMetallicKnob(
                    center = Offset(cx, thumbY),
                    radius = 10.5f,
                    accent = accent,
                    glowAlpha = 0.34f
                )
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
private fun EqActionCircle(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        BeveledIconMedallion(
            icon = icon,
            size = 46.dp,
            iconSize = 20.dp,
            accent = accent
        )
        Spacer(Modifier.height(5.dp))
        Text(label, color = SonoraColors.TextSecondary, fontSize = 11.sp)
    }
}

private fun computeXyMorphGains(x: Float, y: Float): List<Float> {
    val warm = listOf(4.5f, 3.5f, 2.0f, 1.0f, 0.0f, -1.0f, -1.5f, -2.5f, -3.5f, -4.0f)
    val vocal = listOf(-2.0f, -1.5f, -0.5f, 1.5f, 3.5f, 4.5f, 3.5f, 1.5f, 0.5f, 0.0f)
    val bass = listOf(7.5f, 6.0f, 4.0f, 1.5f, 0.0f, -0.5f, 0.5f, 1.0f, 1.5f, 1.5f)
    val airy = listOf(-1.0f, -0.5f, 0.0f, 0.5f, 1.0f, 2.0f, 3.5f, 5.0f, 6.0f, 6.5f)
    return List(10) { i ->
        val top = warm[i] * (1f - x) + vocal[i] * x
        val bot = bass[i] * (1f - x) + airy[i] * x
        (top * (1f - y) + bot * y).coerceIn(-12f, 12f)
    }
}
