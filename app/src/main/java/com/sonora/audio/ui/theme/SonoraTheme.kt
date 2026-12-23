package com.sonora.audio.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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

@Composable
fun SonoraTheme(
    themeConfig: ThemeConfig,
    content: @Composable () -> Unit
) {
    val accent = themeConfig.accentColor
    val colors = darkColorScheme(
        primary = accent,
        onPrimary = Color(0xFF050507),
        background = SonoraColors.Obsidian,
        surface = SonoraColors.CardSurface,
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
    val topGlow = when (theme.backgroundIndex) {
        1 -> Color(0xFF131B2E)
        2 -> Color(0xFF1B1429)
        3 -> Color(0xFF0D1F22)
        else -> Color(0xFF12151E)
    }
    val base = if (theme.uiStyle == UiStyleMode.AMOLED) Color.Black else SonoraColors.Obsidian
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(topGlow.copy(alpha = 0.55f), base, base)
                )
            ),
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    theme: ThemeConfig = ThemeConfig(),
    cornerRadius: Dp = 18.dp,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val accent = theme.accentColor
    val bgAlpha = when (theme.uiStyle) {
        UiStyleMode.GLASS -> 0.52f
        UiStyleMode.AMOLED -> 0.92f
        UiStyleMode.NEON -> 0.78f
        UiStyleMode.DEFAULT -> 0.84f
    }
    val borderColor = when {
        highlighted -> accent.copy(alpha = 0.78f)
        theme.uiStyle == UiStyleMode.NEON -> accent.copy(alpha = 0.42f)
        else -> SonoraColors.Hairline
    }
    val shape = RoundedCornerShape(cornerRadius)
    val baseMod = modifier
        .clip(shape)
        .background(
            Brush.linearGradient(
                listOf(
                    SonoraColors.CardSurfaceLight.copy(alpha = bgAlpha),
                    SonoraColors.CardSurface.copy(alpha = bgAlpha)
                )
            )
        )
        .border(BorderStroke(1.dp, borderColor), shape)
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
        color = if (selected) accent.copy(alpha = 0.16f) else Color(0xFF11131A),
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) accent.copy(alpha = 0.85f) else SonoraColors.Hairline
        )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (selected) Color.White else SonoraColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}
