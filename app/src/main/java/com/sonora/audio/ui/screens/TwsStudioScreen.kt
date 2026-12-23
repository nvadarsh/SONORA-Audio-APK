package com.sonora.audio.ui.screens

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
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.HorizontalRule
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.model.TwsDeviceProfile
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
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SonoraBrandBadge(32.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("TWS Studio", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Perfect Sound for Your Buds", color = SonoraColors.TextSecondary, fontSize = 11.sp)
            }
            IconButton(
                onClick = {
                    showSearch = !showSearch
                    if (!showSearch) searchQuery = ""
                },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = Color.White
                )
            }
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

        // Connected TWS Hero Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            theme = state.theme,
            highlighted = state.connectedDevice.isBluetooth || !isNormalActive
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(1.dp, SonoraColors.Hairline, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.connectedDevice.isBluetooth) Icons.Rounded.BluetoothAudio else Icons.Rounded.Headphones,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayDeviceName,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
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
                        Spacer(Modifier.height(8.dp))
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
                // Quick 2x2 Mode Grid (Normal / Balanced / Bass Boost / Clear Vocals)
                val modes = listOf(
                    Triple("Normal", "Flat / Off", Icons.Rounded.HorizontalRule),
                    Triple("Balanced", "Light V-Lift", Icons.Rounded.GraphicEq),
                    Triple("Bass Boost", "Deep Punch", Icons.Rounded.Equalizer),
                    Triple("Clear Vocals", "Crisp Mids", Icons.Rounded.RecordVoiceOver)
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
                                        .height(82.dp),
                                    theme = state.theme,
                                    highlighted = active,
                                    onClick = { onSelectQuickMode(title) }
                                ) {
                                    Box(modifier = Modifier.fillMaxSize().padding(12.dp)) {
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
                                            Icon(icon, null, tint = Color.White, modifier = Modifier.size(22.dp))
                                            Spacer(Modifier.width(10.dp))
                                            Column {
                                                Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                                Text(sub, color = SonoraColors.TextSecondary, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Curated Earbuds Profiles Header + Normal reset chip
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

@Composable
private fun InfoLine(k: String, v: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(k, color = SonoraColors.TextSecondary, fontSize = 12.sp)
        Text(v, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
