package com.sonora.audio.ui.screens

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonora.audio.model.AudioPreset
import com.sonora.audio.model.PresetCategory
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.ui.theme.GlassCard
import com.sonora.audio.ui.theme.PillTab
import com.sonora.audio.ui.theme.SonoraColors

@Composable
fun PresetsScreen(
    state: SonoraUiState,
    onBack: () -> Unit,
    onApplyPreset: (AudioPreset) -> Unit,
    onCreateCustomPreset: (String, PresetCategory) -> Unit,
    onExportShortCode: () -> String,
    onImportShortCode: (String) -> Boolean
) {
    val accent = state.theme.accentColor
    var selectedCategory by remember { mutableStateOf(PresetCategory.ALL) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var showShareDialog by remember { mutableStateOf(false) }
    var shareCodeInput by remember { mutableStateOf("") }
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val filtered = state.presets.filter {
        selectedCategory == PresetCategory.ALL || it.category == selectedCategory
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.ArrowBackIosNew, "Back", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Text("Presets", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            IconButton(onClick = { shareCodeInput = onExportShortCode(); showShareDialog = true }, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.Share, "Share Code", tint = accent, modifier = Modifier.size(20.dp))
            }
            Icon(Icons.Rounded.Search, null, tint = Color.White)
        }

        // Category Filter Pills
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PresetCategory.entries.forEach { cat ->
                PillTab(
                    label = cat.label,
                    selected = selectedCategory == cat,
                    accent = accent,
                    onClick = { selectedCategory = cat },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 2-Column Vector Studio Artwork Cards Grid
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            filtered.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { preset ->
                        val active = state.activePresetName == preset.name
                        GlassCard(
                            modifier = Modifier
                                .weight(1f)
                                .height(118.dp),
                            theme = state.theme,
                            highlighted = active,
                            onClick = { onApplyPreset(preset) }
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                // Pure Compose vector studio backdrop art
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawPresetVectorArt(presetId = preset.id, accent = accent)
                                }
                                // Soft bottom-left scrim so text stays crystal legible
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    Color.Transparent,
                                                    Color(0x8806080D),
                                                    Color(0xE805070B)
                                                ),
                                                start = Offset(220f, 0f),
                                                end = Offset(0f, 260f)
                                            )
                                        )
                                )
                                if (active) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Active",
                                        tint = accent,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .align(Alignment.TopEnd)
                                            .padding(2.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(13.dp)
                                ) {
                                    Text(
                                        text = preset.name,
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = preset.subtitle,
                                        color = SonoraColors.TextSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        // + Create Custom Preset Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1F2433), Color(0xFF10131C))
                    )
                )
                .border(1.1.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(50))
                .clickable { showCreateDialog = true },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Add, null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Create Custom Preset", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
    }

    if (showShareDialog) {
        AlertDialog(
            onDismissRequest = { showShareDialog = false },
            containerColor = Color(0xFF141720),
            title = { Text("Share Preset Code", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Copy this one-line code to share your curve on Discord, or paste a friend's SONORA1 code below.",
                        color = SonoraColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    OutlinedTextField(
                        value = shareCodeInput,
                        onValueChange = { shareCodeInput = it },
                        singleLine = false,
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = {
                            val code = onExportShortCode()
                            shareCodeInput = code
                            clipboard.setText(AnnotatedString(code))
                            Toast.makeText(context, "Preset code copied!", Toast.LENGTH_SHORT).show()
                        }) { Text("Copy Current", color = accent) }
                        TextButton(onClick = {
                            val pasted = clipboard.getText()?.text.orEmpty()
                            if (pasted.isNotBlank()) shareCodeInput = pasted
                        }) { Text("Paste", color = Color.White) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (onImportShortCode(shareCodeInput)) {
                        Toast.makeText(context, "Preset code applied!", Toast.LENGTH_SHORT).show()
                        showShareDialog = false
                    } else {
                        Toast.makeText(context, "Invalid SONORA1 preset code", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Apply Code", color = accent) }
            },
            dismissButton = {
                TextButton(onClick = { showShareDialog = false }) {
                    Text("Close", color = SonoraColors.TextSecondary)
                }
            }
        )
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = Color(0xFF141720),
            title = { Text("Create Custom Preset", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = { Text("Preset Name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onCreateCustomPreset(newName, selectedCategory)
                    newName = ""
                    showCreateDialog = false
                }) { Text("Save", color = accent) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", color = SonoraColors.TextSecondary)
                }
            }
        )
    }
}

private fun DrawScope.drawPresetVectorArt(presetId: String, accent: Color) {
    val w = size.width
    val h = size.height
    when (presetId) {
        "bass_boost" -> {
            // Deep blue radial glow + symmetrical equalizer waveform + reflection
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF3B82F6).copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(w * 0.62f, h * 0.36f),
                    radius = w * 0.52f
                ),
                radius = w * 0.52f,
                center = Offset(w * 0.62f, h * 0.36f)
            )
            val heights = listOf(0.18f, 0.32f, 0.24f, 0.48f, 0.62f, 0.42f, 0.72f, 0.56f, 0.44f, 0.68f, 0.38f, 0.26f, 0.16f)
            val step = (w * 0.80f) / heights.size
            val baseY = h * 0.52f
            heights.forEachIndexed { idx, f ->
                val x = w * 0.14f + idx * step
                val bh = f * h * 0.46f
                drawLine(
                    brush = Brush.verticalGradient(listOf(Color.White, Color(0xFF60A5FA))),
                    start = Offset(x, baseY),
                    end = Offset(x, baseY - bh),
                    strokeWidth = step * 0.46f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    brush = Brush.verticalGradient(listOf(Color(0xFF60A5FA).copy(alpha = 0.42f), Color.Transparent)),
                    start = Offset(x, baseY + 6f),
                    end = Offset(x, baseY + 6f + bh * 0.42f),
                    strokeWidth = step * 0.46f,
                    cap = StrokeCap.Round
                )
            }
        }

        "vocal" -> {
            // Vintage chrome studio condenser mic on right
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFCBD5E1).copy(alpha = 0.30f), Color.Transparent),
                    center = Offset(w * 0.74f, h * 0.35f),
                    radius = w * 0.46f
                ),
                radius = w * 0.46f,
                center = Offset(w * 0.74f, h * 0.35f)
            )
            // Stand pole
            drawLine(
                brush = Brush.horizontalGradient(listOf(Color(0xFF475569), Color(0xFFE2E8F0))),
                start = Offset(w * 0.74f, h * 0.62f),
                end = Offset(w * 0.74f, h * 0.96f),
                strokeWidth = 6f,
                cap = StrokeCap.Round
            )
            // U-bracket cradle
            drawArc(
                color = Color(0xFFCBD5E1),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.61f, h * 0.25f),
                size = Size(w * 0.26f, h * 0.37f),
                style = Stroke(width = 4.2f, cap = StrokeCap.Round)
            )
            // Chrome mic capsule body
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFF475569), Color(0xFFFFFFFF), Color(0xFF94A3B8), Color(0xFF334155))
                ),
                topLeft = Offset(w * 0.65f, h * 0.14f),
                size = Size(w * 0.18f, h * 0.39f),
                cornerRadius = CornerRadius(24f, 24f)
            )
            // Horizontal mesh grille slats
            for (row in 0..4) {
                val y = h * (0.20f + row * 0.05f)
                drawLine(
                    color = Color(0xFF1E293B).copy(alpha = 0.65f),
                    start = Offset(w * 0.675f, y),
                    end = Offset(w * 0.805f, y),
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
            }
        }

        "rock" -> {
            // Amber stage flare + angled electric guitar silhouette
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFB923C).copy(alpha = 0.36f), Color.Transparent),
                    center = Offset(w * 0.38f, h * 0.28f),
                    radius = w * 0.44f
                ),
                radius = w * 0.44f,
                center = Offset(w * 0.38f, h * 0.28f)
            )
            rotate(degrees = 26f, pivot = Offset(w * 0.72f, h * 0.56f)) {
                // Neck
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFF94A3B8), Color(0xFFFFFFFF))),
                    topLeft = Offset(w * 0.695f, h * 0.08f),
                    size = Size(w * 0.045f, h * 0.44f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                // Headstock
                drawOval(
                    color = Color(0xFFE2E8F0),
                    topLeft = Offset(w * 0.68f, h * 0.02f),
                    size = Size(w * 0.075f, h * 0.11f)
                )
                // Body
                drawOval(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFE2E8F0), Color(0xFF334155), Color(0xFF0F172A)),
                        center = Offset(w * 0.69f, h * 0.58f),
                        radius = w * 0.20f
                    ),
                    topLeft = Offset(w * 0.57f, h * 0.48f),
                    size = Size(w * 0.29f, h * 0.36f)
                )
                drawOval(
                    color = Color.White.copy(alpha = 0.55f),
                    topLeft = Offset(w * 0.57f, h * 0.48f),
                    size = Size(w * 0.29f, h * 0.36f),
                    style = Stroke(width = 2.2f)
                )
                // Pickups
                drawRoundRect(Color(0xFF0B0E14), Offset(w * 0.675f, h * 0.58f), Size(w * 0.085f, h * 0.045f), CornerRadius(3f, 3f))
                drawRoundRect(Color(0xFF0B0E14), Offset(w * 0.675f, h * 0.66f), Size(w * 0.085f, h * 0.045f), CornerRadius(3f, 3f))
            }
        }

        "classical" -> {
            // Warm bronze violin silhouette
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFD97706).copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(w * 0.72f, h * 0.46f),
                    radius = w * 0.46f
                ),
                radius = w * 0.46f,
                center = Offset(w * 0.72f, h * 0.46f)
            )
            rotate(degrees = 18f, pivot = Offset(w * 0.72f, h * 0.52f)) {
                drawLine(Color(0xFF1C1917), Offset(w * 0.72f, h * 0.05f), Offset(w * 0.72f, h * 0.52f), strokeWidth = 8f, cap = StrokeCap.Round)
                drawCircle(Color(0xFFF59E0B), radius = 6f, center = Offset(w * 0.72f, h * 0.05f))
                // Upper bout
                drawOval(
                    brush = Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFF92400E))),
                    topLeft = Offset(w * 0.60f, h * 0.36f),
                    size = Size(w * 0.24f, h * 0.24f)
                )
                // Lower bout
                drawOval(
                    brush = Brush.linearGradient(listOf(Color(0xFFFBBF24), Color(0xFF78350F))),
                    topLeft = Offset(w * 0.57f, h * 0.54f),
                    size = Size(w * 0.30f, h * 0.30f)
                )
                // Bridge & strings
                drawLine(Color(0xFFFEF3C7), Offset(w * 0.67f, h * 0.63f), Offset(w * 0.77f, h * 0.63f), strokeWidth = 2.5f)
                drawLine(Color(0xFF1C1917), Offset(w * 0.72f, h * 0.68f), Offset(w * 0.72f, h * 0.84f), strokeWidth = 6f, cap = StrokeCap.Round)
            }
        }

        "gaming" -> {
            // Sleek dark wireless controller + glowing neon buttons
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF38BDF8).copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(w * 0.68f, h * 0.42f),
                    radius = w * 0.46f
                ),
                radius = w * 0.46f,
                center = Offset(w * 0.68f, h * 0.42f)
            )
            rotate(degrees = -12f, pivot = Offset(w * 0.66f, h * 0.46f)) {
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF475569), Color(0xFF1E293B), Color(0xFF0F172A))),
                    topLeft = Offset(w * 0.40f, h * 0.25f),
                    size = Size(w * 0.50f, h * 0.36f),
                    cornerRadius = CornerRadius(28f, 28f)
                )
                // Grips
                drawOval(Color(0xFF1E293B), Offset(w * 0.39f, h * 0.42f), Size(w * 0.16f, h * 0.32f))
                drawOval(Color(0xFF1E293B), Offset(w * 0.75f, h * 0.42f), Size(w * 0.16f, h * 0.32f))
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.35f),
                    topLeft = Offset(w * 0.40f, h * 0.25f),
                    size = Size(w * 0.50f, h * 0.36f),
                    cornerRadius = CornerRadius(28f, 28f),
                    style = Stroke(width = 1.8f)
                )
                // Analog sticks
                drawCircle(Color(0xFF090D16), 9f, Offset(w * 0.54f, h * 0.45f))
                drawCircle(Color(0xFF94A3B8), 5f, Offset(w * 0.54f, h * 0.45f))
                drawCircle(Color(0xFF090D16), 9f, Offset(w * 0.68f, h * 0.50f))
                drawCircle(Color(0xFF94A3B8), 5f, Offset(w * 0.68f, h * 0.50f))
                // Glowing ABXY LEDs
                drawCircle(Color(0xFF38BDF8), 3.6f, Offset(w * 0.76f, h * 0.36f))
                drawCircle(Color(0xFFFB7185), 3.6f, Offset(w * 0.82f, h * 0.40f))
                drawCircle(Color(0xFF4ADE80), 3.6f, Offset(w * 0.76f, h * 0.44f))
            }
        }

        "cinematic" -> {
            // Angled studio clapperboard with crisp white stripes
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF94A3B8).copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(w * 0.70f, h * 0.38f),
                    radius = w * 0.44f
                ),
                radius = w * 0.44f,
                center = Offset(w * 0.70f, h * 0.38f)
            )
            rotate(degrees = 10f, pivot = Offset(w * 0.70f, h * 0.54f)) {
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF334155), Color(0xFF0F172A))),
                    topLeft = Offset(w * 0.50f, h * 0.34f),
                    size = Size(w * 0.40f, h * 0.42f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.38f),
                    topLeft = Offset(w * 0.50f, h * 0.34f),
                    size = Size(w * 0.40f, h * 0.42f),
                    cornerRadius = CornerRadius(8f, 8f),
                    style = Stroke(width = 1.6f)
                )
                // White diagonal lines on slate
                drawLine(Color.White.copy(alpha = 0.4f), Offset(w * 0.54f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), strokeWidth = 1.6f)
                drawLine(Color.White.copy(alpha = 0.26f), Offset(w * 0.54f, h * 0.62f), Offset(w * 0.78f, h * 0.62f), strokeWidth = 1.6f)
            }
            // Open hinged top clapper bar
            rotate(degrees = -16f, pivot = Offset(w * 0.50f, h * 0.31f)) {
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(w * 0.48f, h * 0.19f),
                    size = Size(w * 0.42f, h * 0.11f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                for (i in 0..3) {
                    val sx = w * (0.52f + i * 0.095f)
                    val stripe = Path().apply {
                        moveTo(sx, h * 0.19f)
                        lineTo(sx + w * 0.045f, h * 0.19f)
                        lineTo(sx + w * 0.020f, h * 0.30f)
                        lineTo(sx - w * 0.025f, h * 0.30f)
                        close()
                    }
                    drawPath(stripe, Color.White.copy(alpha = 0.90f))
                }
            }
        }

        "v_shape_hifi" -> {
            // Crisp cyan V-shape EQ curve with floating glowing nodes
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF38BDF8).copy(alpha = 0.32f), Color.Transparent),
                    center = Offset(w * 0.62f, h * 0.42f),
                    radius = w * 0.48f
                ),
                radius = w * 0.48f,
                center = Offset(w * 0.62f, h * 0.42f)
            )
            val pts = listOf(
                Offset(w * 0.10f, h * 0.28f),
                Offset(w * 0.30f, h * 0.46f),
                Offset(w * 0.52f, h * 0.62f),
                Offset(w * 0.74f, h * 0.36f),
                Offset(w * 0.92f, h * 0.22f)
            )
            val path = Path().apply {
                moveTo(pts.first().x, pts.first().y)
                for (i in 0 until pts.lastIndex) {
                    val cx = (pts[i].x + pts[i + 1].x) / 2f
                    cubicTo(cx, pts[i].y, cx, pts[i + 1].y, pts[i + 1].x, pts[i + 1].y)
                }
            }
            drawPath(path, Color(0xFF38BDF8).copy(alpha = 0.40f), style = Stroke(8f, cap = StrokeCap.Round))
            drawPath(path, Color.White, style = Stroke(2.5f, cap = StrokeCap.Round))
            pts.forEach { p ->
                drawCircle(Color(0xFF38BDF8), 6f, p)
                drawCircle(Color.White, 3f, p)
            }
        }

        "lofi_spatial" -> {
            // Concentric lavender/amber vinyl disc grooves
            val c = Offset(w * 0.74f, h * 0.42f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFC084FC).copy(alpha = 0.35f), Color.Transparent),
                    center = c,
                    radius = w * 0.46f
                ),
                radius = w * 0.46f,
                center = c
            )
            listOf(0.32f, 0.25f, 0.18f).forEachIndexed { i, rf ->
                drawCircle(
                    color = if (i == 1) Color(0xFFFB923C).copy(alpha = 0.55f) else Color(0xFFC084FC).copy(alpha = 0.48f),
                    radius = w * rf,
                    center = c,
                    style = Stroke(width = 2f)
                )
            }
            drawCircle(Color(0xFF14121E), w * 0.16f, c)
            drawCircle(Color(0xFFFBBF24), w * 0.055f, c)
            drawCircle(Color(0xFF0A0A10), w * 0.018f, c)
        }

        "night" -> {
            // Crescent moon glow with calm horizontal waves
            val c = Offset(w * 0.74f, h * 0.34f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF818CF8).copy(alpha = 0.34f), Color.Transparent),
                    center = c,
                    radius = w * 0.42f
                ),
                radius = w * 0.42f,
                center = c
            )
            drawCircle(Color(0xFFE0E7FF), w * 0.14f, c)
            drawCircle(Color(0xFF0A0D16), w * 0.12f, Offset(c.x + w * 0.055f, c.y - w * 0.035f))
            drawLine(Color(0xFF818CF8).copy(alpha = 0.45f), Offset(w * 0.46f, h * 0.64f), Offset(w * 0.88f, h * 0.64f), strokeWidth = 3f, cap = StrokeCap.Round)
            drawLine(Color(0xFFE0E7FF).copy(alpha = 0.35f), Offset(w * 0.56f, h * 0.74f), Offset(w * 0.86f, h * 0.74f), strokeWidth = 2.2f, cap = StrokeCap.Round)
        }

        "acoustic" -> {
            // Warm wooden soundhole + crisp guitar strings
            val c = Offset(w * 0.74f, h * 0.46f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFF59E0B).copy(alpha = 0.28f), Color.Transparent),
                    center = c,
                    radius = w * 0.44f
                ),
                radius = w * 0.44f,
                center = c
            )
            drawCircle(Color(0xFF1C1917), w * 0.20f, c)
            drawCircle(Color(0xFFFBBF24).copy(alpha = 0.70f), w * 0.22f, c, style = Stroke(width = 3f))
            drawCircle(Color(0xFFFDE68A).copy(alpha = 0.40f), w * 0.25f, c, style = Stroke(width = 1.4f))
            for (i in -2..2) {
                val y = c.y + i * 7f
                drawLine(Color.White.copy(alpha = 0.55f), Offset(w * 0.42f, y), Offset(w * 0.96f, y), strokeWidth = 1.2f)
            }
        }

        "treble_air" -> {
            // Rising airy cyan-white sparkle arcs
            val c = Offset(w * 0.74f, h * 0.44f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF38BDF8).copy(alpha = 0.34f), Color.Transparent),
                    center = c,
                    radius = w * 0.46f
                ),
                radius = w * 0.46f,
                center = c
            )
            listOf(0.14f, 0.23f, 0.32f).forEachIndexed { i, rf ->
                drawArc(
                    color = Color.White.copy(alpha = 0.70f - i * 0.18f),
                    startAngle = 210f,
                    sweepAngle = 120f,
                    useCenter = false,
                    topLeft = Offset(c.x - w * rf, c.y - w * rf),
                    size = Size(w * rf * 2f, w * rf * 2f),
                    style = Stroke(width = 2.6f, cap = StrokeCap.Round)
                )
            }
            drawCircle(Color.White, 5f, c)
        }

        "deep_sub" -> {
            // Heavy concentric subwoofer cone pulse rings
            val c = Offset(w * 0.72f, h * 0.44f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF2563EB).copy(alpha = 0.46f), Color.Transparent),
                    center = c,
                    radius = w * 0.48f
                ),
                radius = w * 0.48f,
                center = c
            )
            drawCircle(Color(0xFF0B1020), w * 0.28f, c)
            drawCircle(Color(0xFF60A5FA).copy(alpha = 0.65f), w * 0.28f, c, style = Stroke(width = 4f))
            drawCircle(Color(0xFF1E293B), w * 0.16f, c)
            drawCircle(Color(0xFFE2E8F0).copy(alpha = 0.72f), w * 0.11f, c, style = Stroke(width = 2f))
        }

        "podcast" -> {
            // Clean minimalist speech waveform rings
            val c = Offset(w * 0.72f, h * 0.42f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF4ADE80).copy(alpha = 0.28f), Color.Transparent),
                    center = c,
                    radius = w * 0.42f
                ),
                radius = w * 0.42f,
                center = c
            )
            listOf(18f, 34f, 48f, 30f, 16f).forEachIndexed { i, bh ->
                val x = w * 0.56f + i * 18f
                drawLine(
                    brush = Brush.verticalGradient(listOf(Color.White, Color(0xFF4ADE80))),
                    start = Offset(x, c.y - bh * 0.5f),
                    end = Offset(x, c.y + bh * 0.5f),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round
                )
            }
        }

        else -> {
            // Custom user preset: sleek dual acoustic halo rings
            val c = Offset(w * 0.74f, h * 0.42f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.32f), Color.Transparent),
                    center = c,
                    radius = w * 0.42f
                ),
                radius = w * 0.42f,
                center = c
            )
            drawCircle(accent.copy(alpha = 0.55f), w * 0.24f, c, style = Stroke(2.2f))
            drawCircle(Color.White.copy(alpha = 0.42f), w * 0.14f, c, style = Stroke(1.8f))
        }
    }
}
