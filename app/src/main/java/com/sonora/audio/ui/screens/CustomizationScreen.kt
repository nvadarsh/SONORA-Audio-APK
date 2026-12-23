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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Palette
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonora.audio.model.DefaultCatalog
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.model.UiStyleMode
import com.sonora.audio.ui.theme.GlassCard
import com.sonora.audio.ui.theme.PillTab
import com.sonora.audio.ui.theme.SonoraColors

@Composable
fun CustomizationScreen(
    state: SonoraUiState,
    onUpdateTheme: (Long?, Int?, UiStyleMode?, Int?) -> Unit
) {
    val accent = state.theme.accentColor
    var selectedSection by remember { mutableIntStateOf(0) }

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
            Icon(Icons.Rounded.Palette, null, tint = Color.White, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text("Customization", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Icon(Icons.Rounded.Search, null, tint = Color.White)
        }

        // Top Pills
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

        // Live Banner Preview Card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp),
            theme = state.theme,
            cornerRadius = 20.dp,
            highlighted = true
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF141824), accent.copy(alpha = 0.22f))
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(modifier = Modifier.align(Alignment.CenterStart)) {
                    Text("SONORA", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
                    Text("Your Sound. Your Style.", color = SonoraColors.TextSecondary, fontSize = 12.sp)
                }
                Icon(
                    Icons.Rounded.Headphones,
                    null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(64.dp).align(Alignment.CenterEnd)
                )
            }
        }

        // Theme Colors Swatches
        Text("Theme Colors", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DefaultCatalog.accentSwatches.forEach { hex ->
                val selected = state.theme.accentHex == hex
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) Color.White else SonoraColors.Hairline,
                            shape = CircleShape
                        )
                        .clickable { onUpdateTheme(hex, null, null, null) }
                )
            }
        }

        // Background Style Selector
        Text("Background", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val bgGradients = listOf(
                listOf(Color(0xFF1A1E2B), Color(0xFF06070A)),
                listOf(Color(0xFF152542), Color(0xFF060912)),
                listOf(Color(0xFF27183B), Color(0xFF09060E)),
                listOf(Color(0xFF102B2E), Color(0xFF050B0D))
            )
            bgGradients.forEachIndexed { idx, colors ->
                val selected = state.theme.backgroundIndex == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(colors))
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) accent else SonoraColors.Hairline,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onUpdateTheme(null, idx, null, null) }
                )
            }
        }

        // UI Style Selector (Default / Glass / Neon / AMOLED)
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
                val selected = state.theme.uiStyle == style
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(74.dp),
                    theme = state.theme,
                    cornerRadius = 14.dp,
                    highlighted = selected,
                    onClick = { onUpdateTheme(null, null, style, null) }
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(icons[idx], null, tint = if (selected) accent else Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.height(4.dp))
                        Text(style.label, color = Color.White, fontSize = 11.sp)
                    }
                }
            }
        }

        // Apply Changes Glow Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(50))
                .background(accent.copy(alpha = 0.18f))
                .border(1.2.dp, accent, RoundedCornerShape(50)),
            contentAlignment = Alignment.Center
        ) {
            Text("Theme Applied Live", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
    }
}
