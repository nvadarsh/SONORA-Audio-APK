package com.sonora.audio.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonora.audio.model.DefaultCatalog
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.model.ThemeConfig
import com.sonora.audio.model.UiStyleMode
import com.sonora.audio.ui.theme.GlassCard
import com.sonora.audio.ui.theme.PillTab
import com.sonora.audio.ui.theme.SonoraColors
import com.sonora.audio.ui.theme.backgroundNameFor
import com.sonora.audio.ui.theme.backgroundPaletteFor
import kotlin.math.roundToInt

@Composable
fun CustomizationScreen(
    state: SonoraUiState,
    onUpdateTheme: ((ThemeConfig) -> ThemeConfig) -> Unit,
    onResetTheme: () -> Unit,
    onSaveTheme: () -> Unit
) {
    val context = LocalContext.current
    val theme = state.theme
    val accent = theme.accentColor
    var selectedSection by remember { mutableIntStateOf(0) }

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
            Icon(Icons.Rounded.Palette, null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Customization",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Rounded.RestartAlt,
                contentDescription = "Reset Theme",
                tint = SonoraColors.TextSecondary,
                modifier = Modifier
                    .size(24.dp)
                    .clickable {
                        onResetTheme()
                        Toast.makeText(context, "Theme reset to defaults", Toast.LENGTH_SHORT).show()
                    }
            )
        }

        // Functional Section Pills
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Themes", "Banners", "Layout", "More").forEachIndexed { i, label ->
                PillTab(
                    label = label,
                    selected = selectedSection == i,
                    accent = accent,
                    onClick = { selectedSection = i },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Live Preview Hero Card (mirrors selected Banner Style, UI Style & Accent)
        SonoraHeroBanner(
            theme = theme,
            fftBars = state.fftBars,
            title = "SONORA",
            subtitle = "Your Sound. Your Style.",
            ctaLabel = "${theme.uiStyle.label} • ${backgroundNameFor(theme.backgroundIndex)}"
        )

        when (selectedSection) {
            0 -> {
                // THEMES TAB
                Text("Theme Colors", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DefaultCatalog.accentSwatches.forEach { hex ->
                        val selected = theme.accentHex == hex
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) Color.White else SonoraColors.Hairline,
                                    shape = CircleShape
                                )
                                .clickable { onUpdateTheme { it.copy(accentHex = hex) } }
                        )
                    }
                }

                Text("Background", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    (0..3).forEach { idx ->
                        val (topC, midC, botC) = backgroundPaletteFor(idx)
                        val selected = theme.backgroundIndex == idx
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onUpdateTheme { it.copy(backgroundIndex = idx) } },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(58.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.verticalGradient(listOf(topC, midC, botC)))
                                    .border(
                                        width = if (selected) 2.2.dp else 1.dp,
                                        color = if (selected) accent else SonoraColors.Hairline,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            ) {
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        null,
                                        tint = Color.White,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = backgroundNameFor(idx),
                                color = if (selected) Color.White else SonoraColors.TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Text("UI Style", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val icons = listOf(
                        Icons.Rounded.GraphicEq,
                        Icons.Rounded.BlurOn,
                        Icons.Rounded.AutoAwesome,
                        Icons.Rounded.Contrast
                    )
                    UiStyleMode.entries.forEachIndexed { idx, style ->
                        val selected = theme.uiStyle == style
                        GlassCard(
                            modifier = Modifier
                                .weight(1f)
                                .height(76.dp),
                            theme = theme.copy(uiStyle = style),
                            highlighted = selected,
                            onClick = { onUpdateTheme { it.copy(uiStyle = style) } }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(icons[idx], null, tint = if (selected) accent else Color.White, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.height(4.dp))
                                Text(style.label, color = Color.White, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
            }

            1 -> {
                // BANNERS TAB
                Text("Home Banner Style", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                val banners = listOf(
                    "Studio Rings" to "Centered headphones & dual glow rings",
                    "Wave Spectrum" to "Live reactive audio equalizer bars",
                    "Neon Emblem" to "High-contrast glowing pulse circle",
                    "Minimal Obsidian" to "Clean S monogram with thin rim"
                )
                banners.forEachIndexed { idx, (name, desc) ->
                    val selected = theme.bannerStyleIndex == idx
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        theme = theme,
                        highlighted = selected,
                        onClick = { onUpdateTheme { it.copy(bannerStyleIndex = idx) } }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text(desc, color = SonoraColors.TextSecondary, fontSize = 11.sp)
                            }
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, null, tint = accent, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }

            2 -> {
                // LAYOUT TAB
                Text("Home Screen Layout", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                GlassCard(modifier = Modifier.fillMaxWidth(), theme = theme) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        LayoutToggleRow(
                            title = "Show Hero Banner",
                            subtitle = "Display the featured card at the top of Home",
                            checked = theme.showHeroBanner,
                            accent = accent,
                            onChange = { v -> onUpdateTheme { it.copy(showHeroBanner = v) } }
                        )
                        LayoutToggleRow(
                            title = "Show EQ Status Card",
                            subtitle = "Show active preset and app session status",
                            checked = theme.showEqStatusCard,
                            accent = accent,
                            onChange = { v -> onUpdateTheme { it.copy(showEqStatusCard = v) } }
                        )
                        LayoutToggleRow(
                            title = "Show Mini Media Bar",
                            subtitle = "Show external Spotify / YT Music controls",
                            checked = theme.showMiniPlayer,
                            accent = accent,
                            onChange = { v -> onUpdateTheme { it.copy(showMiniPlayer = v) } }
                        )
                        LayoutToggleRow(
                            title = "Compact Quick Access Grid",
                            subtitle = "Tighter tiles so more fits on one screen",
                            checked = theme.compactQuickGrid,
                            accent = accent,
                            onChange = { v -> onUpdateTheme { it.copy(compactQuickGrid = v) } }
                        )
                    }
                }
            }

            else -> {
                // MORE TAB
                Text("Card Geometry & Glow", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                GlassCard(modifier = Modifier.fillMaxWidth(), theme = theme) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Card Corner Radius", color = Color.White, fontSize = 13.sp)
                            Text("${theme.cardCornerRadiusDp} dp", color = accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Slider(
                            value = theme.cardCornerRadiusDp.toFloat(),
                            onValueChange = { v -> onUpdateTheme { it.copy(cardCornerRadiusDp = v.roundToInt()) } },
                            valueRange = 8f..26f,
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = accent)
                        )

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Ambient Glow Intensity", color = Color.White, fontSize = 13.sp)
                            Text("${(theme.glowIntensity * 100).roundToInt()}%", color = accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Slider(
                            value = theme.glowIntensity,
                            onValueChange = { v -> onUpdateTheme { it.copy(glowIntensity = v.coerceIn(0f, 1f)) } },
                            valueRange = 0f..1f,
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = accent)
                        )
                    }
                }
            }
        }

        // Clickable Apply Changes Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(50))
                .background(accent.copy(alpha = 0.20f))
                .border(1.2.dp, accent, RoundedCornerShape(50))
                .clickable {
                    onSaveTheme()
                    Toast.makeText(context, "Theme saved & applied!", Toast.LENGTH_SHORT).show()
                },
            contentAlignment = Alignment.Center
        ) {
            Text("Apply Changes", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun LayoutToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = SonoraColors.TextSecondary, fontSize = 11.sp)
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = accent.copy(alpha = 0.50f)
            )
        )
    }
}
