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
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
    onOpenEq: () -> Unit
) {
    val accent = state.theme.accentColor
    var selectedTab by remember { mutableIntStateOf(0) }
    val activeProfile = state.twsProfiles.firstOrNull { it.id == state.selectedTwsProfileId } ?: state.twsProfiles.first()
    val displayDeviceName = if (state.connectedDevice.isBluetooth) state.connectedDevice.name else activeProfile.name

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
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
            Icon(Icons.Rounded.Search, "Search", tint = Color.White)
        }

        // Connected TWS Hero Card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp),
            theme = state.theme,
            cornerRadius = 22.dp,
            highlighted = state.connectedDevice.isBluetooth
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .border(1.dp, SonoraColors.Hairline, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BluetoothAudio,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayDeviceName,
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (state.connectedDevice.isBluetooth) SonoraColors.ActiveGreen else accent)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (state.connectedDevice.isBluetooth) "Connected • ${state.connectedDevice.sampleRateHint}" else "Profile Ready • ${activeProfile.codecHint}",
                            color = SonoraColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.Headphones,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(46.dp)
                )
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
                // Quick 3-Card Row (Balanced / Bass Boost / Clear Vocals)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val modes = listOf(
                        Triple("Balanced", "(Default)", Icons.Rounded.GraphicEq),
                        Triple("Bass Boost", "Deep Punch", Icons.Rounded.Equalizer),
                        Triple("Clear Vocals", "Crisp Mids", Icons.Rounded.RecordVoiceOver)
                    )
                    modes.forEach { (title, sub, icon) ->
                        val active = state.selectedTwsQuickMode == title
                        GlassCard(
                            modifier = Modifier
                                .weight(1f)
                                .height(104.dp),
                            theme = state.theme,
                            cornerRadius = 16.dp,
                            highlighted = active,
                            onClick = { onSelectQuickMode(title) }
                        ) {
                            Box(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                                if (active) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp).align(Alignment.TopEnd)
                                    )
                                }
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp))
                                    Spacer(Modifier.height(6.dp))
                                    Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text(sub, color = SonoraColors.TextSecondary, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }

                // Curated Earbuds AutoEQ List
                Text("TWS Earbuds Profiles", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                state.twsProfiles.forEach { profile ->
                    val selected = profile.id == state.selectedTwsProfileId
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        theme = state.theme,
                        cornerRadius = 16.dp,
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
                                Text(profile.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text(profile.tuningNotes, color = SonoraColors.TextSecondary, fontSize = 11.sp)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(profile.codecHint, color = accent, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            1 -> {
                GlassCard(modifier = Modifier.fillMaxWidth(), theme = state.theme, cornerRadius = 18.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Active Curve: ${activeProfile.name}", color = Color.White, fontWeight = FontWeight.Bold)
                        Text(activeProfile.tuningNotes, color = SonoraColors.TextSecondary, fontSize = 12.sp)
                        EqCurveCanvas(
                            gains = state.bandGains,
                            accent = accent,
                            modifier = Modifier.fillMaxWidth().height(110.dp)
                        )
                    }
                }
            }

            else -> {
                GlassCard(modifier = Modifier.fillMaxWidth(), theme = state.theme, cornerRadius = 18.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Hardware Output Routing", color = Color.White, fontWeight = FontWeight.Bold)
                        InfoLine("Output Device", state.connectedDevice.name)
                        InfoLine("Connection Type", state.connectedDevice.typeLabel)
                        InfoLine("Audio Format", state.connectedDevice.sampleRateHint)
                        InfoLine("Auto-Apply Profile", if (state.autoApplyTws) "Enabled" else "Manual")
                    }
                }
            }
        }

        // Custom Equalizer Mini-Graph Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            theme = state.theme,
            cornerRadius = 18.dp,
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
