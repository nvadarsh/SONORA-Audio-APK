package com.sonora.audio.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sonora.audio.model.ThemeConfig
import com.sonora.audio.model.UiStyleMode

object SonoraColors {
    val Obsidian = Color(0xFF050507)
    val DeepSlate = Color(0xFF0B0D12)
    val CardSurface = Color(0xFF11131A)
    val CardSurfaceLight = Color(0xFF171A24)
    val Hairline = Color(0x28FFFFFF)
    val HairlineActive = Color(0x88E2E8F0)
    val TextPrimary = Color(0xFFF4F6FA)
    val TextSecondary = Color(0xFF94A3B8)
    val ActiveGreen = Color(0xFF4ADE80)
    val CrownGold = Color(0xFFF5B731)
}

fun backgroundPaletteFor(index: Int): Triple<Color, Color, Color> = when (index) {
    1 -> Triple(Color(0xFF12284E), Color(0xFF09142A), Color(0xFF040812)) // Midnight Blue
    2 -> Triple(Color(0xFF331552), Color(0xFF170929), Color(0xFF08040E)) // Violet Haze
    3 -> Triple(Color(0xFF0C3A36), Color(0xFF061E1D), Color(0xFF030B0B)) // Emerald Mist
    else -> Triple(Color(0xFF1A1E29), Color(0xFF090B10), Color(0xFF040507)) // Obsidian
}

fun backgroundNameFor(index: Int): String = when (index) {
    1 -> "Midnight"
    2 -> "Violet"
    3 -> "Emerald"
    else -> "Obsidian"
}

@Composable
fun SonoraTheme(
    themeConfig: ThemeConfig,
    content: @Composable () -> Unit
) {
    val accent = themeConfig.accentColor
    val bgColor = if (themeConfig.uiStyle == UiStyleMode.AMOLED) Color.Black else SonoraColors.Obsidian
    val colors = darkColorScheme(
        primary = accent,
        onPrimary = Color(0xFF050507),
        background = bgColor,
        surface = if (themeConfig.uiStyle == UiStyleMode.AMOLED) Color(0xFF050507) else SonoraColors.CardSurface,
        onBackground = SonoraColors.TextPrimary,
        onSurface = SonoraColors.TextPrimary,
        surfaceVariant = SonoraColors.CardSurfaceLight,
        onSurfaceVariant = SonoraColors.TextSecondary
    )
    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}

@Composable
fun SonoraBackdrop(
    theme: ThemeConfig,
    content: @Composable BoxScope.() -> Unit
) {
    val (topColor, midColor, botColor) = backgroundPaletteFor(theme.backgroundIndex)
    val isAmoled = theme.uiStyle == UiStyleMode.AMOLED
    val glow = theme.glowIntensity.coerceIn(0f, 1f)
    val accent = theme.accentColor

    Box(modifier = Modifier.fillMaxSize()) {
        if (isAmoled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(topColor, midColor, botColor)
                        )
                    )
            )
            // Ambient radial glows so background styles and Glass transparency clearly pop
            Canvas(modifier = Modifier.fillMaxSize()) {
                val orbColor = if (theme.backgroundIndex == 0) accent else topColor
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            orbColor.copy(alpha = (0.34f * glow).coerceAtLeast(0.08f)),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.14f),
                        radius = size.width * 0.82f
                    ),
                    radius = size.width * 0.82f,
                    center = Offset(size.width * 0.85f, size.height * 0.14f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = (0.18f * glow)),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.12f, size.height * 0.62f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.12f, size.height * 0.62f)
                )
            }
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    theme: ThemeConfig = ThemeConfig(),
    cornerRadius: Dp? = null,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val accent = theme.accentColor
    val glow = theme.glowIntensity.coerceIn(0f, 1f)
    val resolvedRadius = cornerRadius ?: theme.cardCornerRadiusDp.coerceIn(8, 28).dp
    val shape = RoundedCornerShape(resolvedRadius)

    val bgBrush = when (theme.uiStyle) {
        UiStyleMode.GLASS -> Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.16f + 0.06f * glow),
                Color(0xFF141824).copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.06f)
            )
        )
        UiStyleMode.NEON -> Brush.linearGradient(
            listOf(
                accent.copy(alpha = 0.16f * glow + 0.06f),
                Color(0xFF0A0C14).copy(alpha = 0.90f),
                Color(0xFF06070B).copy(alpha = 0.95f)
            )
        )
        UiStyleMode.AMOLED -> Brush.linearGradient(
            listOf(
                Color(0xFF030305),
                Color(0xFF000000)
            )
        )
        UiStyleMode.DEFAULT -> Brush.linearGradient(
            listOf(
                SonoraColors.CardSurfaceLight.copy(alpha = 0.88f),
                SonoraColors.CardSurface.copy(alpha = 0.88f)
            )
        )
    }

    val borderWidth = when {
        theme.uiStyle == UiStyleMode.NEON && highlighted -> 1.8.dp
        theme.uiStyle == UiStyleMode.NEON -> 1.3.dp
        highlighted -> 1.4.dp
        else -> 1.dp
    }

    val borderColor = when {
        theme.uiStyle == UiStyleMode.NEON && highlighted -> accent
        theme.uiStyle == UiStyleMode.NEON -> accent.copy(alpha = 0.45f + 0.30f * glow)
        theme.uiStyle == UiStyleMode.GLASS && highlighted -> Color.White.copy(alpha = 0.82f)
        theme.uiStyle == UiStyleMode.GLASS -> Color.White.copy(alpha = 0.32f)
        theme.uiStyle == UiStyleMode.AMOLED && highlighted -> accent.copy(alpha = 0.85f)
        theme.uiStyle == UiStyleMode.AMOLED -> Color(0xFF282C38)
        highlighted -> accent.copy(alpha = 0.82f)
        else -> SonoraColors.Hairline
    }

    val baseMod = modifier
        .clip(shape)
        .background(bgBrush)
        .border(BorderStroke(borderWidth, borderColor), shape)
        .let { if (onClick != null) it.clickable { onClick() } else it }

    Box(modifier = baseMod, content = content)
}

@Composable
fun SonoraBrandBadge(size: Dp = 32.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF232836), Color(0xFF0D0F15))
                )
            )
            .border(1.dp, Color(0x55FFFFFF), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "S",
            color = Color.White,
            fontSize = (size.value * 0.55f).sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun PillTab(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Surface(
        modifier = modifier
            .clip(shape)
            .clickable { onClick() },
        shape = shape,
        color = if (selected) accent.copy(alpha = 0.20f) else Color(0xFF11131A).copy(alpha = 0.82f),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) accent.copy(alpha = 0.90f) else SonoraColors.Hairline
        )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (selected) Color.White else SonoraColors.TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}
