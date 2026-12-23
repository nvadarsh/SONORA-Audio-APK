package com.sonora.audio.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.ui.theme.GlassCard
import com.sonora.audio.ui.theme.SonoraBrandBadge
import com.sonora.audio.ui.theme.SonoraColors

@Composable
fun HomeScreen(
    state: SonoraUiState,
    onNavigate: (String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit
) {
    val accent = state.theme.accentColor
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SonoraBrandBadge(34.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SONORA",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "Ultimate Audio Experience",
                    color = SonoraColors.TextSecondary,
                    fontSize = 11.sp
                )
            }
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = "Pro",
                tint = SonoraColors.CrownGold,
                modifier = Modifier.size(22.dp)
            )
            Spacer(Modifier.width(12.dp))
            IconButton(
                onClick = { onNavigate("settings") },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = Color.White
                )
            }
        }

        // Hero Banner Card
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp),
            theme = state.theme,
            cornerRadius = 22.dp,
            highlighted = true,
            onClick = { onNavigate("equalizer") }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF151822), Color(0xFF0A0C12), accent.copy(alpha = 0.14f))
                        )
                    )
                    .padding(18.dp)
            ) {
                // Stylized Headphone Rings Accent on Right
                Canvas(
                    modifier = Modifier
                        .size(120.dp)
                        .align(Alignment.CenterEnd)
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(accent.copy(alpha = 0.30f), Color.Transparent)
                        ),
                        radius = size.minDimension * 0.55f
                    )
                    drawCircle(
                        color = accent.copy(alpha = 0.45f),
                        radius = size.minDimension * 0.36f,
                        style = Stroke(width = 3f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.25f),
                        radius = size.minDimension * 0.22f,
                        style = Stroke(width = 2f)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.Headphones,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier
                        .size(64.dp)
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp)
                )

                Column(
                    modifier = Modifier.align(Alignment.CenterStart),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Feel the Music\nLike Never Before",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 23.sp
                    )
                    Text(
                        text = "Tune • Enhance • Enjoy",
                        color = SonoraColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(50))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Explore →",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // EQ Status Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            theme = state.theme,
            cornerRadius = 18.dp,
            onClick = { onNavigate("equalizer") }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.12f))
                        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "EQ Status",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (state.masterEnabled) SonoraColors.ActiveGreen else Color.Gray)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (state.masterEnabled)
                                "Active • ${state.activePresetName} (${state.activeSessionPackage})"
                            else "Bypassed",
                            color = SonoraColors.TextSecondary,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = SonoraColors.TextSecondary
                )
            }
        }

        // Quick Access Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Access",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "See All →",
                color = SonoraColors.TextSecondary,
                fontSize = 12.sp,
                modifier = Modifier.clickable { onNavigate("presets") }
            )
        }

        // 4x2 Quick Access Grid
        val tiles = listOf(
            Triple("Equalizer", Icons.Rounded.Equalizer, "equalizer"),
            Triple("Effects", Icons.Rounded.Tune, "equalizer"),
            Triple("Visualizer", Icons.Rounded.GraphicEq, "visualizer"),
            Triple("Presets", Icons.Rounded.AutoAwesome, "presets"),
            Triple("TWS Studio", Icons.Rounded.Headphones, "tws"),
            Triple("Customization", Icons.Rounded.Palette, "themes"),
            Triple("Audio Lab", Icons.Rounded.Science, "settings"),
            Triple("More", Icons.Rounded.MoreHoriz, "settings")
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            tiles.chunked(4).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { (title, icon, route) ->
                        QuickTile(
                            label = title,
                            icon = icon,
                            theme = state.theme,
                            onClick = { onNavigate(route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // External Media Mini-Bar (Remote Control for Spotify / YT Music / YouTube)
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            theme = state.theme,
            cornerRadius = 18.dp,
            onClick = { onNavigate("now_playing") }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1D2230)),
                    contentAlignment = Alignment.Center
                ) {
                    val art = state.externalMedia.albumArt
                    if (art != null) {
                        Image(
                            bitmap = art.asImageBitmap(),
                            contentDescription = "Cover",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = accent
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.externalMedia.title,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${state.externalMedia.artist} • ${state.externalMedia.sourceApp}",
                        color = SonoraColors.TextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onTogglePlayPause, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = if (state.externalMedia.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = Color.White
                    )
                }
                IconButton(onClick = onSkipNext, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = Color.White
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun QuickTile(
    label: String,
    icon: ImageVector,
    theme: com.sonora.audio.model.ThemeConfig,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.height(78.dp),
        theme = theme,
        cornerRadius = 16.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                color = SonoraColors.TextPrimary,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
