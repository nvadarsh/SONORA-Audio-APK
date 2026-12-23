package com.sonora.audio.ui.screens

import android.content.Intent
import android.provider.Settings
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonora.audio.model.SonoraUiState
import com.sonora.audio.ui.theme.BeveledIconMedallion
import com.sonora.audio.ui.theme.GlassCard
import com.sonora.audio.ui.theme.MetallicHorizontalSlider
import com.sonora.audio.ui.theme.SonoraColors

@Composable
fun NowPlayingScreen(
    state: SonoraUiState,
    onBack: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleBassBoost: (Boolean) -> Unit,
    onOpenEq: () -> Unit
) {
    val context = LocalContext.current
    val accent = state.theme.accentColor
    val media = state.externalMedia

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.ArrowBackIosNew, "Back", tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "EXTERNAL AUDIO BRIDGE",
                    color = SonoraColors.TextSecondary,
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp
                )
                Text(
                    text = media.sourceApp,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Icon(Icons.Rounded.Cast, null, tint = Color.White, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Icon(Icons.Rounded.MoreVert, null, tint = Color.White, modifier = Modifier.size(20.dp))
        }

        // Artwork Card (shows live album art or crisp vector Moonlit Horizon scene)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.06f)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(listOf(Color(0x55FFFFFF), Color(0x14FFFFFF))),
                    shape = RoundedCornerShape(24.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (media.albumArt != null) {
                Image(
                    bitmap = media.albumArt.asImageBitmap(),
                    contentDescription = "Artwork",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Pure Canvas Moonlit Horizon artwork placeholder (zero PNG blur)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color(0xFF0A101D), Color(0xFF151E32), Color(0xFF06080E))
                        )
                    )
                    // Luminous moon glow halo
                    val moonCenter = Offset(w * 0.52f, h * 0.36f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFFE2ECFA).copy(alpha = 0.40f), Color(0xFF60A5FA).copy(alpha = 0.14f), Color.Transparent),
                            center = moonCenter,
                            radius = w * 0.44f
                        ),
                        radius = w * 0.44f,
                        center = moonCenter
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFFFFFFFF), Color(0xFFCBD5E1), Color(0xFF94A3B8)),
                            center = Offset(w * 0.47f, h * 0.31f),
                            radius = w * 0.24f
                        ),
                        radius = w * 0.18f,
                        center = moonCenter
                    )
                    // Layered mountain silhouettes
                    val farRidge = Path().apply {
                        moveTo(0f, h * 0.72f)
                        lineTo(w * 0.24f, h * 0.58f)
                        lineTo(w * 0.48f, h * 0.67f)
                        lineTo(w * 0.78f, h * 0.52f)
                        lineTo(w, h * 0.66f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(farRidge, Color(0xFF0D1322))
                    val nearRidge = Path().apply {
                        moveTo(0f, h * 0.80f)
                        lineTo(w * 0.32f, h * 0.70f)
                        lineTo(w * 0.62f, h * 0.79f)
                        lineTo(w * 0.88f, h * 0.68f)
                        lineTo(w, h * 0.76f)
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(nearRidge, Color(0xFF05070C))
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 18.dp)
                ) {
                    Text(
                        text = if (media.hasNotificationAccess) "Listening for External Apps" else "Enable Notification Access",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                    if (!media.hasNotificationAccess) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Grant Media Bridge Access →",
                            color = accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable {
                                context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                            }
                        )
                    }
                }
            }
        }

        // Title & Artist Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = media.title,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = media.artist,
                    color = SonoraColors.TextSecondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Rounded.FavoriteBorder, null, tint = Color.White)
        }

        // 3D Metallic Progress Bar
        val dur = media.durationMs.coerceAtLeast(1000L)
        val pos = media.positionMs.coerceIn(0L, dur)
        Column {
            MetallicHorizontalSlider(
                value = pos.toFloat(),
                onValueChange = { onSeek(it.toLong()) },
                valueRange = 0f..dur.toFloat(),
                accent = accent,
                knobRadius = 8.5.dp,
                trackHeight = 5.5.dp
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatMs(pos), color = SonoraColors.TextSecondary, fontSize = 11.sp)
                Text(formatMs(dur), color = SonoraColors.TextSecondary, fontSize = 11.sp)
            }
        }

        // External Transport Controls with 3D Beveled Play/Pause Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Shuffle, null, tint = SonoraColors.TextSecondary, modifier = Modifier.size(20.dp))
            BeveledIconMedallion(
                icon = Icons.Rounded.SkipPrevious,
                size = 44.dp,
                iconSize = 22.dp,
                accent = accent,
                onClick = onPrev
            )
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF343B4D), Color(0xFF141822), Color(0xFF0A0C12))
                        )
                    )
                    .border(
                        width = 1.6.dp,
                        brush = Brush.linearGradient(listOf(Color.White, accent, Color(0xFF475569))),
                        shape = CircleShape
                    )
                    .clickable { onPlayPause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = Color.White,
                    modifier = Modifier.size(34.dp)
                )
            }
            BeveledIconMedallion(
                icon = Icons.Rounded.SkipNext,
                size = 44.dp,
                iconSize = 22.dp,
                accent = accent,
                onClick = onNext
            )
            Icon(Icons.Rounded.Repeat, null, tint = SonoraColors.TextSecondary, modifier = Modifier.size(20.dp))
        }

        // Quick DSP Shortcut Pill
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF151924))
                    .border(1.dp, SonoraColors.HairlineBright, RoundedCornerShape(50))
                    .clickable { onOpenEq() }
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.GraphicEq, null, tint = accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Open Global Equalizer", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            }
        }

        // Inline Audio Effects Toggle Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            theme = state.theme
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BeveledIconMedallion(
                    icon = Icons.Rounded.GraphicEq,
                    size = 38.dp,
                    iconSize = 19.dp,
                    accent = accent,
                    highlighted = state.bassBoostEnabled
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Audio Effects", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Bass Boost • ${state.activePresetName}", color = SonoraColors.TextSecondary, fontSize = 11.sp)
                }
                Switch(
                    checked = state.bassBoostEnabled,
                    onCheckedChange = onToggleBassBoost,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = accent.copy(alpha = 0.50f)
                    )
                )
            }
        }

        // Bottom Live Spectrum Strip
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
        ) {
            val count = 36
            val step = size.width / count
            for (i in 0 until count) {
                val v = state.fftBars.getOrElse(i) { 0.15f }
                val h = (v * size.height).coerceAtLeast(4f)
                val x = i * step + step * 0.5f
                drawLine(
                    brush = Brush.verticalGradient(listOf(Color.White, accent)),
                    start = Offset(x, size.height),
                    end = Offset(x, size.height - h),
                    strokeWidth = step * 0.45f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%02d:%02d".format(min, sec)
}
