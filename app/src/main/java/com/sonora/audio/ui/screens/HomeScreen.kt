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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonora.audio.R
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.model.ThemeConfig
import com.sonora.audio.ui.theme.BeveledIconMedallion
import com.sonora.audio.ui.theme.GlassCard
import com.sonora.audio.ui.theme.SonoraBrandBadge
import com.sonora.audio.ui.theme.SonoraColors

@Composable
fun HomeScreen(
    state: SonoraUiState,
    onNavigate: (String) -> Unit,
    onBannerStyleChange: (Int) -> Unit,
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
        verticalArrangement = Arrangement.spacedBy(if (theme.compactQuickGrid) 10.dp else 13.dp)
    ) {
        // Top Header with 3D Vector Logo & Gold Crown
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SonoraBrandBadge(38.dp)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SONORA",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp
                )
                Text(
                    text = "Ultimate Audio Experience",
                    color = SonoraColors.TextSecondary,
                    fontSize = 11.sp
                )
            }
            Image(
                painter = painterResource(id = R.drawable.ic_crown_gold),
                contentDescription = "Pro",
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(10.dp))
            BeveledIconMedallion(
                icon = Icons.Rounded.Settings,
                size = 36.dp,
                iconSize = 18.dp,
                accent = accent,
                onClick = { onNavigate("settings") }
            )
        }

        // Hero Banner Card + Carousel Indicator Dots
        if (theme.showHeroBanner) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SonoraHeroBanner(
                    theme = theme,
                    fftBars = state.fftBars,
                    onClick = { onNavigate("equalizer") }
                )
                // Interactive Banner Carousel Dots (switches between all 4 banner styles live)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    (0..3).forEach { idx ->
                        val active = theme.bannerStyleIndex == idx
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(6.dp)
                                .width(if (active) 20.dp else 6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (active) accent else Color.White.copy(alpha = 0.24f)
                                )
                                .clickable { onBannerStyleChange(idx) }
                        )
                    }
                }
            }
        }

        // EQ Status Card with Beveled Waveform Medallion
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
                    BeveledIconMedallion(
                        icon = Icons.Rounded.GraphicEq,
                        size = 48.dp,
                        iconSize = 24.dp,
                        accent = accent,
                        highlighted = state.masterEnabled
                    )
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

        // 4x2 Beveled 3D Quick Access Grid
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

        val tileHeight = if (theme.compactQuickGrid) 72.dp else 84.dp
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
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1A1F2C))
                            .border(1.dp, SonoraColors.HairlineBright, RoundedCornerShape(12.dp)),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = state.externalMedia.title,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            val shortSource = state.externalMedia.sourceApp
                                .replace("YouTube Music", "YT Music")
                                .replace("Global Engine Ready", "Ready")
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(accent.copy(alpha = 0.16f))
                                    .border(0.7.dp, accent.copy(alpha = 0.48f), RoundedCornerShape(50))
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = shortSource,
                                    color = accent,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                        Text(
                            text = state.externalMedia.artist,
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
            listOf(Color(0xFF08090D), Color(0xFF0D1017))
        )
        else -> Brush.horizontalGradient(
            listOf(Color(0xFF141822), Color(0xFF0A0C12), accent.copy(alpha = 0.22f))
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
        ) {
            // Subtle sweeping diagonal metallic light streak across banner floor
            Canvas(modifier = Modifier.matchParentSize()) {
                val streak = Path().apply {
                    moveTo(size.width * 0.22f, size.height)
                    cubicTo(
                        size.width * 0.56f, size.height * 0.96f,
                        size.width * 0.72f, size.height * 0.55f,
                        size.width, size.height * 0.62f
                    )
                }
                drawPath(
                    path = streak,
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.14f), accent.copy(alpha = 0.34f))
                    ),
                    style = Stroke(width = 6f, cap = StrokeCap.Round)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp),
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
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.20f), Color.White.copy(alpha = 0.08f))
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.78f), accent)),
                                shape = RoundedCornerShape(50)
                            )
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

                // Right Vector Artwork — crisp pure Compose Canvas at any DPI
                Box(
                    modifier = Modifier.size(114.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (theme.bannerStyleIndex) {
                        1 -> {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val bars = 12
                                val step = size.width / bars
                                for (i in 0 until bars) {
                                    val amp = fftBars.getOrElse(i * 4) { 0.35f + (i % 4) * 0.14f }
                                        .coerceIn(0.18f, 0.92f)
                                    val h = amp * size.height * 0.62f
                                    val x = i * step + step * 0.5f
                                    drawLine(
                                        brush = Brush.verticalGradient(listOf(Color.White, accent)),
                                        start = Offset(x, size.height * 0.72f),
                                        end = Offset(x, size.height * 0.72f - h),
                                        strokeWidth = step * 0.48f,
                                        cap = StrokeCap.Round
                                    )
                                    // Floor reflection
                                    drawLine(
                                        brush = Brush.verticalGradient(listOf(accent.copy(alpha = 0.35f), Color.Transparent)),
                                        start = Offset(x, size.height * 0.76f),
                                        end = Offset(x, size.height * 0.76f + h * 0.32f),
                                        strokeWidth = step * 0.48f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                        2 -> {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(accent.copy(alpha = 0.52f), Color.Transparent)
                                    ),
                                    radius = size.minDimension * 0.54f
                                )
                                drawCircle(
                                    brush = Brush.linearGradient(listOf(Color.White, accent)),
                                    radius = size.minDimension * 0.38f,
                                    style = Stroke(width = 4.5f)
                                )
                                drawCircle(
                                    color = accent.copy(alpha = 0.35f),
                                    radius = size.minDimension * 0.28f,
                                    style = Stroke(width = 2f)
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
                            SonoraBrandBadge(size = 82.dp)
                        }
                        else -> {
                            // Pure Vector 3D Studio Headphones over ambient backlight rings
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(accent.copy(alpha = 0.36f), Color.Transparent)
                                    ),
                                    radius = size.minDimension * 0.54f
                                )
                                drawCircle(
                                    color = accent.copy(alpha = 0.32f),
                                    radius = size.minDimension * 0.45f,
                                    style = Stroke(width = 1.6f)
                                )
                                drawStudioHeadphonesVector(accent = accent)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawStudioHeadphonesVector(accent: Color) {
    val w = size.width
    val h = size.height

    // Outer Headband Arch (dark leather + chrome rim highlight)
    val bandLeft = w * 0.18f
    val bandTop = h * 0.10f
    val bandSize = Size(w * 0.64f, h * 0.64f)
    drawArc(
        color = Color(0xFF0A0D14),
        startAngle = 190f,
        sweepAngle = 160f,
        useCenter = false,
        topLeft = Offset(bandLeft, bandTop),
        size = bandSize,
        style = Stroke(width = w * 0.10f, cap = StrokeCap.Round)
    )
    drawArc(
        brush = Brush.horizontalGradient(
            listOf(Color(0xFF64748B), Color(0xFFFFFFFF), Color(0xFF94A3B8), Color(0xFF334155))
        ),
        startAngle = 192f,
        sweepAngle = 156f,
        useCenter = false,
        topLeft = Offset(bandLeft, bandTop),
        size = bandSize,
        style = Stroke(width = w * 0.032f, cap = StrokeCap.Round)
    )

    // Back Earcup Cushion (left, slightly recessed for 3D perspective)
    rotate(degrees = 14f, pivot = Offset(w * 0.27f, h * 0.62f)) {
        drawOval(
            brush = Brush.radialGradient(
                listOf(Color(0xFF303646), Color(0xFF0D1017)),
                center = Offset(w * 0.25f, h * 0.56f),
                radius = w * 0.28f
            ),
            topLeft = Offset(w * 0.10f, h * 0.42f),
            size = Size(w * 0.30f, h * 0.40f)
        )
        drawOval(
            color = Color(0xFF475569).copy(alpha = 0.55f),
            topLeft = Offset(w * 0.10f, h * 0.42f),
            size = Size(w * 0.30f, h * 0.40f),
            style = Stroke(width = 2.2f)
        )
    }

    // Metallic Swivel Yoke Arms
    drawLine(
        brush = Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFF475569))),
        start = Offset(w * 0.77f, h * 0.36f),
        end = Offset(w * 0.72f, h * 0.56f),
        strokeWidth = w * 0.035f,
        cap = StrokeCap.Round
    )
    drawLine(
        brush = Brush.verticalGradient(listOf(Color(0xFFCBD5E1), Color(0xFF334155))),
        start = Offset(w * 0.23f, h * 0.38f),
        end = Offset(w * 0.25f, h * 0.54f),
        strokeWidth = w * 0.030f,
        cap = StrokeCap.Round
    )

    // Front Hero Earcup (right, glossy chrome rim + matte black sculpted shell)
    rotate(degrees = -14f, pivot = Offset(w * 0.62f, h * 0.63f)) {
        // Thick plush earpad rim
        drawOval(
            brush = Brush.linearGradient(
                listOf(Color(0xFF1F2432), Color(0xFF07080D))
            ),
            topLeft = Offset(w * 0.36f, h * 0.40f),
            size = Size(w * 0.44f, h * 0.46f)
        )
        // Outer metallic chrome bezel ring
        drawOval(
            brush = Brush.linearGradient(
                listOf(Color(0xFFFFFFFF), Color(0xFF94A3B8), Color(0xFF1E293B), Color(0xFFE2E8F0))
            ),
            topLeft = Offset(w * 0.44f, h * 0.42f),
            size = Size(w * 0.40f, h * 0.42f)
        )
        // Glossy obsidian earcup faceplate
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF3A4256), Color(0xFF11141E), Color(0xFF06070B)),
                center = Offset(w * 0.58f, h * 0.54f),
                radius = w * 0.26f
            ),
            topLeft = Offset(w * 0.47f, h * 0.45f),
            size = Size(w * 0.34f, h * 0.36f)
        )
        // Subtle accent rim glow inside faceplate
        drawOval(
            color = accent.copy(alpha = 0.62f),
            topLeft = Offset(w * 0.52f, h * 0.50f),
            size = Size(w * 0.24f, h * 0.26f),
            style = Stroke(width = 2.0f)
        )
        // Top-left specular curved reflection sheen
        drawArc(
            color = Color.White.copy(alpha = 0.48f),
            startAngle = 200f,
            sweepAngle = 92f,
            useCenter = false,
            topLeft = Offset(w * 0.49f, h * 0.47f),
            size = Size(w * 0.30f, h * 0.32f),
            style = Stroke(width = 3.2f, cap = StrokeCap.Round)
        )
    }

    // Subtle soft floor contact shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.55f),
        topLeft = Offset(w * 0.22f, h * 0.87f),
        size = Size(w * 0.58f, h * 0.08f)
    )
}

@Composable
private fun QuickTile(
    label: String,
    icon: ImageVector,
    theme: ThemeConfig,
    height: Dp,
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
            BeveledIconMedallion(
                icon = icon,
                size = if (height < 76.dp) 34.dp else 38.dp,
                iconSize = if (height < 76.dp) 17.dp else 19.dp,
                accent = theme.accentColor
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = label,
                color = SonoraColors.TextPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
