package com.sonora.audio.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.model.VisualizerMode
import com.sonora.audio.ui.theme.BeveledIconMedallion
import com.sonora.audio.ui.theme.GlassCard
import com.sonora.audio.ui.theme.MetallicHorizontalSlider
import com.sonora.audio.ui.theme.PillTab
import com.sonora.audio.ui.theme.SonoraColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private fun visualizerStyleLabel(mode: VisualizerMode): String = when (mode) {
    VisualizerMode.SPECTRUM -> "Vertical Bars"
    VisualizerMode.WAVEFORM -> "Smooth Waveform"
    VisualizerMode.CIRCLE -> "Circular Spectrum"
    VisualizerMode.NEON -> "Neon Pulse"
}

@Composable
fun VisualizerScreen(
    state: SonoraUiState,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onModeChange: (VisualizerMode) -> Unit,
    onHueChange: (Float) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onSensitivityChange: (Float) -> Unit
) {
    val vizColor = Color.hsv(state.visualizerHue.coerceIn(0f, 360f), 0.78f, 1f)
    var isFullscreen by remember { mutableStateOf(false) }
    var styleMenuExpanded by remember { mutableStateOf(false) }

    // Continuous smooth wave phase for bottom silky ribbon
    val infiniteTransition = rememberInfiniteTransition(label = "vizWave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val effectivePhase = wavePhase * (0.4f + state.visualizerSpeed * 1.4f)
    val avgEnergy = remember(state.fftBars) {
        if (state.fftBars.isEmpty()) 0.25f else state.fftBars.average().toFloat().coerceIn(0.12f, 1f)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Silky Animated Bottom Wave Ribbon pinned behind everything (zero raster image!)
        SilkyWaveRibbonCanvas(
            color = vizColor,
            phase = effectivePhase,
            energy = avgEnergy * state.visualizerSensitivity.coerceIn(0.35f, 1.2f),
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isFullscreen) 170.dp else 118.dp)
                .align(Alignment.BottomCenter)
        )

        if (isFullscreen) {
            // Fullscreen Mode: Visualizer dominates the entire canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { isFullscreen = false },
                contentAlignment = Alignment.Center
            ) {
                VisualizerCoreCanvas(
                    state = state,
                    vizColor = vizColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                        .padding(horizontal = 16.dp)
                )

                Text(
                    text = "${visualizerStyleLabel(state.visualizerMode)} • Tap anywhere to exit",
                    color = Color.White.copy(alpha = 0.55f),
                    fontSize = 11.sp,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 18.dp)
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(18.dp)
                ) {
                    BeveledIconMedallion(
                        icon = Icons.Rounded.FullscreenExit,
                        size = 42.dp,
                        iconSize = 22.dp,
                        accent = vizColor,
                        highlighted = true,
                        onClick = { isFullscreen = false }
                    )
                }
            }
        } else {
            // Standard Mode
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
                        text = "Visualizer",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    BeveledIconMedallion(
                        icon = Icons.Rounded.Settings,
                        size = 36.dp,
                        iconSize = 18.dp,
                        accent = vizColor,
                        onClick = onOpenSettings
                    )
                }

                // Mode Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    VisualizerMode.entries.forEach { mode ->
                        PillTab(
                            label = mode.label,
                            selected = state.visualizerMode == mode,
                            accent = vizColor,
                            onClick = { onModeChange(mode) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Main Reactive Visualizer Canvas
                VisualizerCoreCanvas(
                    state = state,
                    vizColor = vizColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(255.dp)
                )

                // Style Dropdown + 3D Sliders Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    theme = state.theme
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Interactive Style Dropdown Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Style", color = SonoraColors.TextSecondary, fontSize = 13.sp)
                            Box {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .border(1.dp, vizColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                        .clickable { styleMenuExpanded = true }
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = visualizerStyleLabel(state.visualizerMode),
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Choose style",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = styleMenuExpanded,
                                    onDismissRequest = { styleMenuExpanded = false },
                                    modifier = Modifier.background(Color(0xFF131722))
                                ) {
                                    VisualizerMode.entries.forEach { mode ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = visualizerStyleLabel(mode),
                                                    color = if (mode == state.visualizerMode) vizColor else Color.White,
                                                    fontWeight = if (mode == state.visualizerMode) FontWeight.Bold else FontWeight.Normal
                                                )
                                            },
                                            onClick = {
                                                onModeChange(mode)
                                                styleMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Rainbow Color Slider (3D Chrome Knob centered over gradient track)
                        Column {
                            Text("Color", color = SonoraColors.TextSecondary, fontSize = 12.sp)
                            MetallicHorizontalSlider(
                                value = state.visualizerHue,
                                onValueChange = onHueChange,
                                valueRange = 0f..360f,
                                accent = vizColor,
                                rainbowTrack = true,
                                knobTint = vizColor,
                                trackHeight = 8.dp,
                                knobRadius = 10.5.dp
                            )
                        }

                        // Speed Slider
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Speed", color = SonoraColors.TextSecondary, fontSize = 12.sp)
                                Text("${(state.visualizerSpeed * 100).roundToInt()}%", color = Color.White, fontSize = 12.sp)
                            }
                            MetallicHorizontalSlider(
                                value = state.visualizerSpeed,
                                onValueChange = onSpeedChange,
                                valueRange = 0.1f..1f,
                                accent = vizColor
                            )
                        }

                        // Sensitivity Slider
                        Column {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Sensitivity", color = SonoraColors.TextSecondary, fontSize = 12.sp)
                                Text("${(state.visualizerSensitivity * 100).roundToInt()}%", color = Color.White, fontSize = 12.sp)
                            }
                            MetallicHorizontalSlider(
                                value = state.visualizerSensitivity,
                                onValueChange = onSensitivityChange,
                                valueRange = 0.2f..1f,
                                accent = vizColor
                            )
                        }
                    }
                }

                // Space for wave ribbon + Fullscreen Expand button on bottom right
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(88.dp)
                ) {
                    Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                        BeveledIconMedallion(
                            icon = Icons.Rounded.Fullscreen,
                            size = 42.dp,
                            iconSize = 22.dp,
                            accent = vizColor,
                            onClick = { isFullscreen = true }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VisualizerCoreCanvas(
    state: SonoraUiState,
    vizColor: Color,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val bars = state.fftBars

            when (state.visualizerMode) {
                VisualizerMode.CIRCLE, VisualizerMode.NEON -> {
                    val baseR = size.minDimension * 0.28f
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(vizColor.copy(alpha = 0.30f), Color.Transparent)
                        ),
                        radius = baseR * 1.95f,
                        center = Offset(cx, cy)
                    )
                    // Outer double metallic halo ring
                    drawCircle(
                        color = vizColor.copy(alpha = 0.28f),
                        radius = baseR + 2f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 7f)
                    )
                    drawCircle(
                        brush = Brush.linearGradient(listOf(Color.White, vizColor, Color.White)),
                        radius = baseR,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.6f)
                    )
                    val count = bars.size.coerceAtLeast(1)
                    bars.forEachIndexed { idx, amp ->
                        val angle = (idx.toFloat() / count) * (PI * 2.0) - PI / 2.0
                        val len = (amp * size.minDimension * 0.20f).coerceAtLeast(8f)
                        val x1 = cx + (baseR + 7f) * cos(angle).toFloat()
                        val y1 = cy + (baseR + 7f) * sin(angle).toFloat()
                        val x2 = cx + (baseR + 7f + len) * cos(angle).toFloat()
                        val y2 = cy + (baseR + 7f + len) * sin(angle).toFloat()
                        if (state.visualizerMode == VisualizerMode.NEON) {
                            drawLine(
                                color = vizColor.copy(alpha = 0.45f),
                                start = Offset(x1, y1),
                                end = Offset(x2, y2),
                                strokeWidth = 9f,
                                cap = StrokeCap.Round
                            )
                        }
                        drawLine(
                            brush = Brush.linearGradient(
                                colors = if (state.visualizerMode == VisualizerMode.NEON) {
                                    listOf(vizColor, Color.White)
                                } else {
                                    listOf(vizColor.copy(alpha = 0.85f), Color.White)
                                },
                                start = Offset(x1, y1),
                                end = Offset(x2, y2)
                            ),
                            start = Offset(x1, y1),
                            end = Offset(x2, y2),
                            strokeWidth = if (state.visualizerMode == VisualizerMode.NEON) 4.6f else 4f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                VisualizerMode.SPECTRUM -> {
                    val barCount = 32
                    val step = size.width / barCount
                    val baseline = size.height * 0.72f
                    for (i in 0 until barCount) {
                        val amp = bars.getOrElse(i * 2) { 0.1f }
                        val bh = amp * size.height * 0.58f
                        val x = i * step + step * 0.5f
                        drawLine(
                            brush = Brush.verticalGradient(listOf(Color.White, vizColor)),
                            start = Offset(x, baseline),
                            end = Offset(x, baseline - bh),
                            strokeWidth = step * 0.50f,
                            cap = StrokeCap.Round
                        )
                        // Subtle floor reflection
                        drawLine(
                            brush = Brush.verticalGradient(listOf(vizColor.copy(alpha = 0.34f), Color.Transparent)),
                            start = Offset(x, baseline + 6f),
                            end = Offset(x, baseline + 6f + bh * 0.28f),
                            strokeWidth = step * 0.50f,
                            cap = StrokeCap.Round
                        )
                    }
                }

                VisualizerMode.WAVEFORM -> {
                    val samples = state.waveformSamples
                    if (samples.size > 1) {
                        val path = Path()
                        samples.forEachIndexed { i, v ->
                            val x = (i.toFloat() / (samples.size - 1)) * size.width
                            val y = cy + v * (size.height * 0.34f)
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        drawPath(path, vizColor.copy(alpha = 0.38f), style = Stroke(12f, cap = StrokeCap.Round))
                        drawPath(path, Color.White, style = Stroke(3f, cap = StrokeCap.Round))
                    }
                }
            }
        }

        if (state.visualizerMode == VisualizerMode.CIRCLE || state.visualizerMode == VisualizerMode.NEON) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Rounded.GraphicEq, null, tint = Color.White, modifier = Modifier.size(30.dp))
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "SONORA",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }
        }
    }
}

@Composable
private fun SilkyWaveRibbonCanvas(
    color: Color,
    phase: Float,
    energy: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val configs = listOf(
            Triple(0.56f, 0.22f, 0.42f),
            Triple(0.64f, 0.18f, 0.58f),
            Triple(0.72f, 0.24f, 0.28f),
            Triple(0.50f, 0.14f, 0.34f)
        )
        configs.forEachIndexed { idx, (baseYFrac, ampFrac, baseAlpha) ->
            val path = Path()
            val fill = Path()
            val steps = 48
            val freq = 1.4f + idx * 0.35f
            val shift = phase + idx * 1.15f
            for (s in 0..steps) {
                val t = s.toFloat() / steps
                val env = sin(t * PI.toFloat())
                val x = t * w
                val y = h * baseYFrac +
                    sin(t * freq * 2f * PI.toFloat() + shift) * (h * ampFrac * (0.65f + energy * 0.55f)) * env
                if (s == 0) {
                    path.moveTo(x, y)
                    fill.moveTo(x, h)
                    fill.lineTo(x, y)
                } else {
                    path.lineTo(x, y)
                    fill.lineTo(x, y)
                }
            }
            fill.lineTo(w, h)
            fill.close()

            drawPath(
                path = fill,
                brush = Brush.verticalGradient(
                    listOf(color.copy(alpha = 0.08f * baseAlpha), Color.Transparent)
                )
            )
            drawPath(
                path = path,
                color = color.copy(alpha = (0.36f * baseAlpha).coerceIn(0.06f, 0.36f)),
                style = Stroke(width = 8f - idx, cap = StrokeCap.Round)
            )
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.72f * baseAlpha), Color.Transparent)
                ),
                style = Stroke(width = 2.0f, cap = StrokeCap.Round)
            )
        }
    }
}
