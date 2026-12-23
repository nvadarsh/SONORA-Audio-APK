package com.sonora.audio.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.model.ThemeConfig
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
    val theme = state.theme
    val accent = theme.accentColor
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(if (theme.compactQuickGrid) 11.dp else 14.dp)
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
            Spacer(Modifier.width(10.dp))
            IconButton(
                onClick = { onNavigate("settings") },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = Color.White
                )
            }
        }

        // Hero Banner Card (respects layout toggle + 4 live Banner Styles)
        if (theme.showHeroBanner) {
            SonoraHeroBanner(
                theme = theme,
                fftBars = state.fftBars,
                onClick = { onNavigate("equalizer") }
            )
        }

        // EQ Status Card
        if (theme.showEqStatusCard) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                theme = theme,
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
                            .background(accent.copy(alpha = 0.14f))
                            .border(1.dp, accent.copy(alpha = 0.38f), RoundedCornerShape(14.dp)),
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
                            val sourceLabel = state.activeSessionPackage
                                .replace("YouTube Music", "YT Music")
                                .replace("Global Output Mix", "Global Mix")
                            Text(
                                text = if (state.masterEnabled)
                                    "Active • ${state.activePresetName} ($sourceLabel)"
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
            Triple("Customize", Icons.Rounded.Palette, "themes"),
            Triple("Audio Lab", Icons.Rounded.Science, "settings"),
            Triple("More", Icons.Rounded.MoreHoriz, "settings")
        )

        val tileHeight = if (theme.compactQuickGrid) 66.dp else 78.dp
        Column(verticalArrangement = Arrangement.spacedBy(if (theme.compactQuickGrid) 8.dp else 10.dp)) {
            tiles.chunked(4).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(if (theme.compactQuickGrid) 8.dp else 10.dp)
                ) {
                    rowItems.forEach { (title, icon, route) ->
                        QuickTile(
                            label = title,
                            icon = icon,
                            theme = theme,
                            height = tileHeight,
                            onClick = { onNavigate(route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // External Media Mini-Bar (Remote Control for Spotify / YT Music / YouTube)
        if (theme.showMiniPlayer) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                theme = theme,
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
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun SonoraHeroBanner(
    theme: ThemeConfig,
    fftBars: List<Float> = emptyList(),
    onClick: (() -> Unit)? = null,
    title: String = "Feel the Music\nLike Never Before",
    subtitle: String = "Tune • Enhance • Enjoy",
    ctaLabel: String = "Explore →"
) {
    val accent = theme.accentColor
    val bgBrush = when (theme.bannerStyleIndex) {
        1 -> Brush.horizontalGradient(
            listOf(Color(0xFF0A1426), Color(0xFF070C18), accent.copy(alpha = 0.28f))
        )
        2 -> Brush.linearGradient(
            listOf(accent.copy(alpha = 0.30f), Color(0xFF0C0F18), Color(0xFF050609))
        )
        3 -> Brush.horizontalGradient(
            listOf(Color(0xFF08090D), Color(0xFF08090D))
        )
        else -> Brush.horizontalGradient(
            listOf(Color(0xFF141822), Color(0xFF090B11), accent.copy(alpha = 0.20f))
        )
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 160.dp),
        theme = theme,
        highlighted = true,
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
                .padding(horizontal = 18.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 24.sp
                    )
                    Text(
                        text = subtitle,
                        color = SonoraColors.TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(1.dp, accent.copy(alpha = 0.70f), RoundedCornerShape(50))
                            .padding(horizontal = 16.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ctaLabel,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Right Visual Graphic — strictly centered inside its own square Box
                Box(
                    modifier = Modifier.size(104.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (theme.bannerStyleIndex) {
                        1 -> {
                            // Wave EQ Bars
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val bars = 12
                                val step = size.width / bars
                                for (i in 0 until bars) {
                                    val amp = fftBars.getOrElse(i * 4) { 0.35f + (i % 4) * 0.14f }
                                        .coerceIn(0.18f, 0.92f)
                                    val h = amp * size.height * 0.72f
                                    val x = i * step + step * 0.5f
                                    drawLine(
                                        brush = Brush.verticalGradient(listOf(Color.White, accent)),
                                        start = Offset(x, size.height * 0.85f),
                                        end = Offset(x, size.height * 0.85f - h),
                                        strokeWidth = step * 0.48f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                        2 -> {
                            // Neon Glow Emblem
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(accent.copy(alpha = 0.50f), Color.Transparent)
                                    ),
                                    radius = size.minDimension * 0.54f
                                )
                                drawCircle(
                                    color = accent,
                                    radius = size.minDimension * 0.36f,
                                    style = Stroke(width = 4f)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                        3 -> {
                            // Minimal Badge
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, accent.copy(alpha = 0.55f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "S",
                                    color = Color.White,
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                        else -> {
                            // Classic Centered Headphone Rings
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val rMax = size.minDimension * 0.50f
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(accent.copy(alpha = 0.30f), Color.Transparent)
                                    ),
                                    radius = rMax
                                )
                                drawCircle(
                                    color = accent.copy(alpha = 0.48f),
                                    radius = size.minDimension * 0.42f,
                                    style = Stroke(width = 2.5f)
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.25f),
                                    radius = size.minDimension * 0.30f,
                                    style = Stroke(width = 1.8f)
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Headphones,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.92f),
                                modifier = Modifier.size(42.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile(
    label: String,
    icon: ImageVector,
    theme: ThemeConfig,
    height: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.height(height),
        theme = theme,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(if (height < 72.dp) 28.dp else 32.dp)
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
            Spacer(Modifier.height(5.dp))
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
