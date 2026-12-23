package com.sonora.audio.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.sonora.audio.ui.theme.GlassCard
import com.sonora.audio.ui.theme.PillTab
import com.sonora.audio.ui.theme.SonoraColors
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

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
    val vizColor = Color.hsv(state.visualizerHue.coerceIn(0f, 360f), 0.72f, 1f)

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
                text = "Visualizer",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onOpenSettings, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.Settings, "Settings", tint = Color.White)
            }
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

        // Main Visualizer Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(265.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val bars = state.fftBars

                when (state.visualizerMode) {
                    VisualizerMode.CIRCLE, VisualizerMode.NEON -> {
                        val baseR = size.minDimension * 0.27f
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(vizColor.copy(alpha = 0.24f), Color.Transparent)
                            ),
                            radius = baseR * 1.9f,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.25f),
                            radius = baseR,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.5f)
                        )
                        val count = bars.size.coerceAtLeast(1)
                        bars.forEachIndexed { idx, amp ->
                            val angle = (idx.toFloat() / count) * (Math.PI * 2.0) - Math.PI / 2.0
                            val len = (amp * size.minDimension * 0.19f).coerceAtLeast(8f)
                            val x1 = cx + (baseR + 6f) * cos(angle).toFloat()
                            val y1 = cy + (baseR + 6f) * sin(angle).toFloat()
                            val x2 = cx + (baseR + 6f + len) * cos(angle).toFloat()
                            val y2 = cy + (baseR + 6f + len) * sin(angle).toFloat()
                            drawLine(
                                color = if (state.visualizerMode == VisualizerMode.NEON) vizColor else Color.White.copy(alpha = 0.9f),
                                start = Offset(x1, y1),
                                end = Offset(x2, y2),
                                strokeWidth = if (state.visualizerMode == VisualizerMode.NEON) 5.5f else 4f,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    VisualizerMode.SPECTRUM -> {
                        val barCount = 32
                        val step = size.width / barCount
                        for (i in 0 until barCount) {
                            val amp = bars.getOrElse(i * 2) { 0.1f }
                            val bh = amp * size.height * 0.72f
                            val x = i * step + step * 0.5f
                            drawLine(
                                brush = Brush.verticalGradient(listOf(Color.White, vizColor)),
                                start = Offset(x, size.height * 0.85f),
                                end = Offset(x, size.height * 0.85f - bh),
                                strokeWidth = step * 0.52f,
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
                            drawPath(path, vizColor.copy(alpha = 0.35f), style = Stroke(10f, cap = StrokeCap.Round))
                            drawPath(path, Color.White, style = Stroke(3f, cap = StrokeCap.Round))
                        }
                    }
                }
            }

            if (state.visualizerMode == VisualizerMode.CIRCLE || state.visualizerMode == VisualizerMode.NEON) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.GraphicEq, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "SONORA",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
            }
        }

        // Controls Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            theme = state.theme,
            cornerRadius = 18.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Style", color = SonoraColors.TextSecondary, fontSize = 13.sp)
                    Text("Circular ${state.visualizerMode.label}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                // Rainbow Color Slider (gradient layered directly behind Slider track)
                Column {
                    Text("Color", color = SonoraColors.TextSecondary, fontSize = 12.sp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp)
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .border(0.6.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color.Red, Color.Yellow, Color.Green,
                                            Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                                        )
                                    )
                                )
                        )
                        Slider(
                            value = state.visualizerHue,
                            onValueChange = onHueChange,
                            valueRange = 0f..360f,
                            modifier = Modifier.fillMaxWidth(),
                            colors = SliderDefaults.colors(
                                thumbColor = vizColor,
                                activeTrackColor = Color.Transparent,
                                inactiveTrackColor = Color.Transparent,
                                activeTickColor = Color.Transparent,
                                inactiveTickColor = Color.Transparent
                            )
                        )
                    }
                }

                // Speed Slider
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Speed", color = SonoraColors.TextSecondary, fontSize = 12.sp)
                        Text("${(state.visualizerSpeed * 100).roundToInt()}%", color = Color.White, fontSize = 12.sp)
                    }
                    Slider(
                        value = state.visualizerSpeed,
                        onValueChange = onSpeedChange,
                        valueRange = 0.1f..1f,
                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = vizColor)
                    )
                }

                // Sensitivity Slider
                Column {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Sensitivity", color = SonoraColors.TextSecondary, fontSize = 12.sp)
                        Text("${(state.visualizerSensitivity * 100).roundToInt()}%", color = Color.White, fontSize = 12.sp)
                    }
                    Slider(
                        value = state.visualizerSensitivity,
                        onValueChange = onSensitivityChange,
                        valueRange = 0.2f..1f,
                        colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = vizColor)
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}
