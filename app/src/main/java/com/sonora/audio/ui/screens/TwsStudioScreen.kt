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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Headset
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.model.TwsDeviceProfile
import com.sonora.audio.ui.theme.BeveledIconMedallion
import com.sonora.audio.ui.theme.GlassCard
import com.sonora.audio.ui.theme.PillTab
import com.sonora.audio.ui.theme.SonoraBrandBadge
import com.sonora.audio.ui.theme.SonoraColors

@Composable
fun TwsStudioScreen(
    state: SonoraUiState,
    onSelectQuickMode: (String) -> Unit,
    onApplyTwsProfile: (TwsDeviceProfile) -> Unit,
    onResetToNormal: () -> Unit,
    onOpenEq: () -> Unit
) {
    val accent = state.theme.accentColor
    var selectedTab by remember { mutableIntStateOf(0) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val activeProfile = state.twsProfiles.firstOrNull { it.id == state.selectedTwsProfileId }
    val isNormalActive = activeProfile == null && state.selectedTwsQuickMode == "Normal"
    val displayDeviceName = when {
        state.connectedDevice.isBluetooth -> state.connectedDevice.name
        activeProfile != null -> activeProfile.name
        else -> "Normal (Flat)"
    }
    val statusLine = when {
        state.connectedDevice.isBluetooth -> "Connected • ${state.connectedDevice.sampleRateHint}"
        activeProfile != null -> "Profile Active • ${activeProfile.codecHint}"
        else -> "No TWS tuning applied"
    }

    val filteredProfiles = remember(searchQuery, state.twsProfiles) {
        if (searchQuery.isBlank()) state.twsProfiles
        else state.twsProfiles.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.brand.contains(searchQuery, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header with 3D Vector Logo & Search Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SonoraBrandBadge(36.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("TWS Studio", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Perfect Sound for Your Buds", color = SonoraColors.TextSecondary, fontSize = 11.sp)
            }
            BeveledIconMedallion(
                icon = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                size = 36.dp,
                iconSize = 18.dp,
                accent = accent,
                highlighted = showSearch,
                onClick = {
                    showSearch = !showSearch
                    if (!showSearch) searchQuery = ""
                }
            )
        }

        if (showSearch) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search earbuds or brand…", fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Connected TWS Hero Card with Crisp Vector 3D Earbuds + Charging Case
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            theme = state.theme,
            highlighted = state.connectedDevice.isBluetooth || !isNormalActive
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayDeviceName,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(5.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        state.connectedDevice.isBluetooth -> SonoraColors.ActiveGreen
                                        !isNormalActive -> accent
                                        else -> Color.Gray
                                    }
                                )
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = statusLine,
                            color = SonoraColors.TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (!isNormalActive) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(50))
                                .clickable { onResetToNormal() }
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.RestartAlt, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Switch to Normal",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Pure Compose Vector 3D Earbuds & Open Case Render
                Canvas(modifier = Modifier.size(width = 112.dp, height = 94.dp)) {
                    drawTwsEarbudsVector(
                        accent = accent,
                        isConnected = state.connectedDevice.isBluetooth
                    )
                }
            }
        }

        // Sub-Tabs: Presets / Tuning / Device Info
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Presets", "Tuning", "Device Info").forEachIndexed { idx, label ->
                PillTab(
                    label = label,
                    selected = selectedTab == idx,
                    accent = accent,
                    onClick = { selectedTab = idx },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        when (selectedTab) {
            0 -> {
                // Quick Sound Signatures Grid (2x5)
                val modes = listOf(
                    Triple("Normal", "Flat / Off", Icons.Rounded.HorizontalRule),
                    Triple("Balanced", "Light V-Lift", Icons.Rounded.GraphicEq),
                    Triple("Bass Boost", "Deep Punch", Icons.Rounded.Equalizer),
                    Triple("Clear Vocals", "Crisp Mids", Icons.Rounded.RecordVoiceOver),
                    Triple("Night", "Low-Vol Soft", Icons.Rounded.NightsStay),
                    Triple("Lo-Fi", "Warm Slope", Icons.Rounded.Headset),
                    Triple("Acoustic", "Natural Air", Icons.Rounded.MusicNote),
                    Triple("Treble Air", "Wide Sparkle", Icons.Rounded.Air),
                    Triple("Deep Sub", "Heavy Sub", Icons.Rounded.Speaker),
                    Triple("Podcast", "Voice Focus", Icons.Rounded.Mic)
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    modes.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { (title, sub, icon) ->
                                val active = if (title == "Normal") isNormalActive else state.selectedTwsQuickMode == title
                                GlassCard(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(84.dp),
                                    theme = state.theme,
                                    highlighted = active,
                                    onClick = { onSelectQuickMode(title) }
                                ) {
                                    Box(modifier = Modifier.fillMaxSize().padding(11.dp)) {
                                        if (active) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                null,
                                                tint = accent,
                                                modifier = Modifier.size(16.dp).align(Alignment.TopEnd)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.align(Alignment.CenterStart),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            BeveledIconMedallion(
                                                icon = icon,
                                                size = 36.dp,
                                                iconSize = 18.dp,
                                                accent = accent,
                                                highlighted = active
                                            )
                                            Spacer(Modifier.width(9.dp))
                                            Column {
                                                Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                                Text(sub, color = SonoraColors.TextSecondary, fontSize = 10.sp, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Curated Earbuds Profiles Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TWS Earbuds Profiles",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    if (activeProfile != null) {
                        Text(
                            text = "Tap selected to turn off",
                            color = SonoraColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                if (filteredProfiles.isEmpty()) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), theme = state.theme) {
                        Text(
                            text = "No matching earbuds profiles found.",
                            color = SonoraColors.TextSecondary,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    filteredProfiles.forEach { profile ->
                        val selected = profile.id == state.selectedTwsProfileId
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            theme = state.theme,
                            highlighted = selected,
                            onClick = { onApplyTwsProfile(profile) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(profile.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                        if (selected) {
                                            Spacer(Modifier.width(6.dp))
                                            Icon(Icons.Rounded.CheckCircle, null, tint = accent, modifier = Modifier.size(15.dp))
                                        }
                                    }
                                    Text(profile.tuningNotes, color = SonoraColors.TextSecondary, fontSize = 11.sp)
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (selected) "Active" else profile.codecHint,
                                    color = accent,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                GlassCard(modifier = Modifier.fillMaxWidth(), theme = state.theme) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Active Curve: ${activeProfile?.name ?: state.selectedTwsQuickMode}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = activeProfile?.tuningNotes ?: if (isNormalActive) "Flat 0 dB response across all frequency bands." else "Quick tuning preset active.",
                            color = SonoraColors.TextSecondary,
                            fontSize = 12.sp
                        )
                        EqCurveCanvas(
                            gains = state.bandGains,
                            accent = accent,
                            showVerticalGrid = true,
                            modifier = Modifier.fillMaxWidth().height(110.dp)
                        )
                        if (!isNormalActive) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(50))
                                    .clickable { onResetToNormal() }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Reset Curve to Normal (Flat)", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            else -> {
                GlassCard(modifier = Modifier.fillMaxWidth(), theme = state.theme) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Hardware Output Routing", color = Color.White, fontWeight = FontWeight.Bold)
                        InfoLine("Output Device", state.connectedDevice.name)
                        InfoLine("Connection Type", state.connectedDevice.typeLabel)
                        InfoLine("Audio Format", state.connectedDevice.sampleRateHint)
                        InfoLine("Active TWS Profile", activeProfile?.name ?: "None (Normal)")
                        InfoLine("Auto-Apply Profile", if (state.autoApplyTws) "Enabled" else "Manual")
                    }
                }
            }
        }

        // Custom Equalizer Mini-Graph Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            theme = state.theme,
            onClick = onOpenEq
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Custom Equalizer",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Rounded.ChevronRight, null, tint = SonoraColors.TextSecondary)
                }
                Spacer(Modifier.height(8.dp))
                EqCurveCanvas(
                    gains = state.bandGains,
                    accent = accent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

/**
 * Pure Compose vector 3D wireless earbuds perched inside a glossy open charging case.
 */
private fun DrawScope.drawTwsEarbudsVector(accent: Color, isConnected: Boolean) {
    val w = size.width
    val h = size.height

    // Soft ambient studio glow
    drawCircle(
        brush = Brush.radialGradient(
            listOf(accent.copy(alpha = 0.28f), Color.Transparent),
            center = Offset(w * 0.54f, h * 0.52f),
            radius = w * 0.58f
        ),
        radius = w * 0.58f,
        center = Offset(w * 0.54f, h * 0.52f)
    )

    // Floor contact shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.55f),
        topLeft = Offset(w * 0.14f, h * 0.85f),
        size = Size(w * 0.72f, h * 0.11f)
    )

    // Left Earbud (white pearl dome + glossy dark stem accent)
    rotate(degrees = -16f, pivot = Offset(w * 0.34f, h * 0.38f)) {
        // Stem
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFFFFFFF), Color(0xFF94A3B8))),
            topLeft = Offset(w * 0.29f, h * 0.32f),
            size = Size(w * 0.095f, h * 0.34f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        // Earbud dark accent band
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(w * 0.305f, h * 0.35f),
            size = Size(w * 0.065f, h * 0.14f),
            cornerRadius = CornerRadius(5f, 5f)
        )
        // Rounded glossy head
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFFFFF), Color(0xFFCBD5E1), Color(0xFF64748B)),
                center = Offset(w * 0.31f, h * 0.22f),
                radius = w * 0.20f
            ),
            topLeft = Offset(w * 0.20f, h * 0.16f),
            size = Size(w * 0.26f, h * 0.21f)
        )
        // Ear tip silicone cap
        drawOval(
            color = Color(0xFF1E2430),
            topLeft = Offset(w * 0.17f, h * 0.22f),
            size = Size(w * 0.08f, h * 0.12f)
        )
    }

    // Right Earbud
    rotate(degrees = 14f, pivot = Offset(w * 0.68f, h * 0.42f)) {
        drawRoundRect(
            brush = Brush.horizontalGradient(listOf(Color(0xFF94A3B8), Color(0xFFFFFFFF), Color(0xFFE2E8F0))),
            topLeft = Offset(w * 0.625f, h * 0.34f),
            size = Size(w * 0.095f, h * 0.32f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(w * 0.64f, h * 0.37f),
            size = Size(w * 0.065f, h * 0.13f),
            cornerRadius = CornerRadius(5f, 5f)
        )
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFFFFFF), Color(0xFFCBD5E1), Color(0xFF64748B)),
                center = Offset(w * 0.68f, h * 0.25f),
                radius = w * 0.20f
            ),
            topLeft = Offset(w * 0.54f, h * 0.20f),
            size = Size(w * 0.26f, h * 0.21f)
        )
        drawOval(
            color = Color(0xFF1E2430),
            topLeft = Offset(w * 0.75f, h * 0.26f),
            size = Size(w * 0.08f, h * 0.12f)
        )
    }

    // Open Charging Case Recessed Dark Interior Top Lip
    drawRoundRect(
        color = Color(0xFF1A202E),
        topLeft = Offset(w * 0.14f, h * 0.49f),
        size = Size(w * 0.72f, h * 0.12f),
        cornerRadius = CornerRadius(14f, 14f)
    )

    // Charging Case Body (glossy pearl silver-white with 3D cylindrical lighting)
    drawRoundRect(
        brush = Brush.horizontalGradient(
            listOf(Color(0xFF8B96A8), Color(0xFFEAF0F7), Color(0xFFFFFFFF), Color(0xFFCBD5E1), Color(0xFF64748B))
        ),
        topLeft = Offset(w * 0.13f, h * 0.52f),
        size = Size(w * 0.74f, h * 0.38f),
        cornerRadius = CornerRadius(24f, 24f)
    )
    // Specular rim along case front top lip
    drawLine(
        brush = Brush.horizontalGradient(
            listOf(Color.Transparent, Color.White, Color.Transparent)
        ),
        start = Offset(w * 0.18f, h * 0.54f),
        end = Offset(w * 0.82f, h * 0.54f),
        strokeWidth = 2.6f,
        cap = StrokeCap.Round
    )
    // Center thumb notch
    drawRoundRect(
        color = Color(0xFF94A3B8).copy(alpha = 0.72f),
        topLeft = Offset(w * 0.41f, h * 0.525f),
        size = Size(w * 0.18f, h * 0.036f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    // Case status LED indicator
    drawCircle(
        color = if (isConnected) SonoraColors.ActiveGreen else accent,
        radius = 3.2f,
        center = Offset(w * 0.50f, h * 0.72f)
    )
    drawCircle(
        color = (if (isConnected) SonoraColors.ActiveGreen else accent).copy(alpha = 0.36f),
        radius = 7f,
        center = Offset(w * 0.50f, h * 0.72f)
    )
    // Crisp outer rim stroke
    drawRoundRect(
        color = Color.White.copy(alpha = 0.45f),
        topLeft = Offset(w * 0.13f, h * 0.52f),
        size = Size(w * 0.74f, h * 0.38f),
        cornerRadius = CornerRadius(24f, 24f),
        style = Stroke(width = 1.4f)
    )
}

@Composable
private fun InfoLine(k: String, v: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(k, color = SonoraColors.TextSecondary, fontSize = 12.sp)
        Text(v, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
