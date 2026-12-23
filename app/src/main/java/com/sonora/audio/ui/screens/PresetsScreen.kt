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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
    onCreateCustomPreset: (String, PresetCategory) -> Unit
) {
    val accent = state.theme.accentColor
    var selectedCategory by remember { mutableStateOf(PresetCategory.ALL) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    val filtered = state.presets.filter {
        selectedCategory == PresetCategory.ALL || it.category == selectedCategory
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.ArrowBackIosNew, "Back", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Text("Presets", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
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

        // 2-Column Visual Cards Grid
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            filtered.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { preset ->
                        val active = state.activePresetName == preset.name
                        val icon = when (preset.id) {
                            "bass_boost" -> Icons.Rounded.GraphicEq
                            "vocal" -> Icons.Rounded.Mic
                            "gaming" -> Icons.Rounded.SportsEsports
                            "cinematic" -> Icons.Rounded.Movie
                            else -> Icons.Rounded.MusicNote
                        }
                        GlassCard(
                            modifier = Modifier
                                .weight(1f)
                                .height(114.dp),
                            theme = state.theme,
                            cornerRadius = 18.dp,
                            highlighted = active,
                            onClick = { onApplyPreset(preset) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                accent.copy(alpha = if (active) 0.22f else 0.08f),
                                                Color(0xFF0A0C12)
                                            )
                                        )
                                    )
                                    .padding(14.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.28f),
                                    modifier = Modifier.size(46.dp).align(Alignment.TopEnd)
                                )
                                Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                    Text(
                                        text = preset.name,
                                        color = Color.White,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = preset.subtitle,
                                        color = SonoraColors.TextSecondary,
                                        fontSize = 11.sp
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
                .background(Color(0xFF141720))
                .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(50))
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
