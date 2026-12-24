package com.sonora.audio.ui.screens

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.ui.theme.BeveledIconMedallion
import com.sonora.audio.ui.theme.GlassCard
import com.sonora.audio.ui.theme.SonoraBrandBadge
import com.sonora.audio.ui.theme.SonoraColors

@Composable
fun SettingsScreen(
    state: SonoraUiState,
    onBack: () -> Unit,
    onToggleGlobalMix: (Boolean) -> Unit,
    onToggleLimiter: (Boolean) -> Unit,
    onToggleAutoTws: (Boolean) -> Unit,
    onTogglePersistentNotification: (Boolean) -> Unit,
    onExportJson: () -> String,
    onImportJson: (String) -> Boolean,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val accent = state.theme.accentColor
    var showAudioEngineSheet by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var restoreInput by remember { mutableStateOf("") }
    var restoreError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Bar
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.ArrowBackIosNew, "Back", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Text("Settings", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.Search, null, tint = Color.White)
        }

        // Pro App Header Card with 3D Vector Logo
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            theme = state.theme,
            highlighted = true
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SonoraBrandBadge(52.dp)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("SONORA", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("v1.5.0 Pro", color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Premium Global Audio Experience", color = SonoraColors.TextSecondary, fontSize = 11.sp)
                }
                Icon(Icons.Rounded.ChevronRight, null, tint = SonoraColors.TextSecondary)
            }
        }

        // Settings Menu Card with Beveled Icon Medallions
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            theme = state.theme
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SettingsRow("Audio Engine", Icons.Rounded.Speaker, accent) { showAudioEngineSheet = true }
                SettingsDivider()
                SettingsRow("Appearance", Icons.Rounded.Palette, accent) { onNavigate("themes") }
                SettingsDivider()
                SettingsRow("External Media Bridge", Icons.Rounded.Tune, accent) {
                    context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                }
                SettingsDivider()
                SettingsRow("TWS Studio", Icons.Rounded.Headphones, accent) { onNavigate("tws") }
                SettingsDivider()
                SettingsToggleRow(
                    title = "Persistent Engine Notification",
                    icon = Icons.Rounded.Notifications,
                    checked = state.persistentNotification,
                    accent = accent,
                    onCheckedChange = onTogglePersistentNotification
                )
                SettingsDivider()
                SettingsRow("Backup & Restore (JSON)", Icons.Rounded.Backup, accent) {
                    restoreError = null
                    showBackupDialog = true
                }
                SettingsDivider()
                SettingsRow("About App", Icons.Rounded.Info, accent) {
                    Toast.makeText(context, "SONORA Global Audio Engine v1.5.0 Pro", Toast.LENGTH_SHORT).show()
                }
                SettingsDivider()
                SettingsRow("Privacy Policy", Icons.Rounded.PrivacyTip, accent) {
                    Toast.makeText(context, "Offline DSP — audio stays on your device", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Footer Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            theme = state.theme
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Made with ♥ for Music Lovers", color = SonoraColors.TextSecondary, fontSize = 12.sp)
                Text("SONORA", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
    }

    if (showAudioEngineSheet) {
        AlertDialog(
            onDismissRequest = { showAudioEngineSheet = false },
            containerColor = Color(0xFF141720),
            title = { Text("Global Audio Engine", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Active Session: ${state.activeSessionPackage} (ID ${state.activeSessionId})",
                        color = accent,
                        fontSize = 12.sp
                    )
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Global Mix Fallback (Session 0)", color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Switch(checked = state.globalMixFallback, onCheckedChange = onToggleGlobalMix)
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Anti-Clipping Limiter", color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Switch(checked = state.limiterEnabled, onCheckedChange = onToggleLimiter)
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Auto-Apply TWS Profile", color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        Switch(checked = state.autoApplyTws, onCheckedChange = onToggleAutoTws)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAudioEngineSheet = false }) {
                    Text("Done", color = accent)
                }
            }
        )
    }

    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            containerColor = Color(0xFF141720),
            title = { Text("Backup & Restore (JSON)", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Export saves your EQ curve, custom presets, TWS preferences, visualizer, and theme. Paste a saved JSON below to restore.",
                        color = SonoraColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val json = onExportJson()
                                clipboard.setText(AnnotatedString(json))
                                restoreInput = json
                                restoreError = null
                                Toast.makeText(context, "Backup JSON copied to clipboard", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, null, tint = accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export", color = Color.White, fontSize = 12.sp)
                        }
                        OutlinedButton(
                            onClick = {
                                val pasted = clipboard.getText()?.text.orEmpty()
                                if (pasted.isBlank()) {
                                    restoreError = "Clipboard is empty."
                                } else {
                                    restoreInput = pasted
                                    restoreError = null
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ContentPaste, null, tint = accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Paste", color = Color.White, fontSize = 12.sp)
                        }
                    }
                    OutlinedTextField(
                        value = restoreInput,
                        onValueChange = {
                            restoreInput = it
                            if (restoreError != null) restoreError = null
                        },
                        placeholder = { Text("Paste SONORA backup JSON here…", fontSize = 12.sp) },
                        minLines = 4,
                        maxLines = 7,
                        isError = restoreError != null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    restoreError?.let { err ->
                        Text(err, color = Color(0xFFFB7185), fontSize = 11.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (restoreInput.isBlank()) {
                        restoreError = "Paste backup JSON first."
                    } else if (onImportJson(restoreInput)) {
                        Toast.makeText(context, "Backup restored and saved", Toast.LENGTH_SHORT).show()
                        restoreError = null
                        showBackupDialog = false
                    } else {
                        restoreError = "Invalid JSON format. Must include a non-empty \"gains\" array."
                    }
                }) {
                    Text("Restore", color = accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBackupDialog = false }) {
                    Text("Close", color = SonoraColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingsRow(title: String, icon: ImageVector, accent: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BeveledIconMedallion(icon = icon, size = 34.dp, iconSize = 17.dp, accent = accent)
        Spacer(Modifier.width(12.dp))
        Text(title, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.ChevronRight, null, tint = SonoraColors.TextSecondary, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    icon: ImageVector,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BeveledIconMedallion(icon = icon, size = 34.dp, iconSize = 17.dp, accent = accent, highlighted = checked)
        Spacer(Modifier.width(12.dp))
        Text(title, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accent.copy(alpha = 0.50f))
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(color = SonoraColors.Hairline, thickness = 0.7.dp)
}
