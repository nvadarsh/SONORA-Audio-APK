package com.sonora.audio.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Icon
import com.sonora.audio.R
import com.sonora.audio.model.ThemeConfig
import com.sonora.audio.model.UiStyleMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object SonoraColors {
    val Obsidian = Color(0xFF050507)
    val DeepSlate = Color(0xFF0B0D12)
    val CardSurface = Color(0xFF101219)
    val CardSurfaceLight = Color(0xFF191D28)
    val Hairline = Color(0x28FFFFFF)
    val HairlineBright = Color(0x55FFFFFF)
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

/**
 * Pure Canvas silk-wave atmospheric backdrop (razor sharp at every DPI, zero raster blur).
 */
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
            Canvas(modifier = Modifier.fillMaxSize()) {
                val orbColor = if (theme.backgroundIndex == 0) accent else topColor
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            orbColor.copy(alpha = (0.36f * glow).coerceAtLeast(0.08f)),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.86f, size.height * 0.14f),
                        radius = size.width * 0.84f
                    ),
                    radius = size.width * 0.84f,
                    center = Offset(size.width * 0.86f, size.height * 0.14f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.18f * glow),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.10f, size.height * 0.64f),
                        radius = size.width * 0.72f
                    ),
                    radius = size.width * 0.72f,
                    center = Offset(size.width * 0.10f, size.height * 0.64f)
                )

                // Subtle diagonal vector silk ribbons (razor crisp!)
                val ribbonColor = when (theme.backgroundIndex) {
                    1 -> Color(0xFF60A5FA)
                    2 -> Color(0xFFC084FC)
                    3 -> Color(0xFF2DD4BF)
                    else -> Color(0xFFCBD5E1)
                }
                val ribbons = listOf(
                    Triple(0.22f, 0.08f, 0.06f * glow),
                    Triple(0.26f, 0.11f, 0.09f * glow),
                    Triple(0.76f, -0.09f, 0.07f * glow),
                    Triple(0.81f, -0.06f, 0.04f * glow)
                )
                ribbons.forEachIndexed { idx, (yFrac, ampFrac, alpha) ->
                    val path = Path()
                    val steps = 32
                    for (s in 0..steps) {
                        val t = s.toFloat() / steps
                        val x = t * size.width
                        val y = size.height * yFrac +
                            sin(t * PI.toFloat() * 1.6f + idx * 0.85f) * (size.height * ampFrac) +
                            cos(t * PI.toFloat() * 0.9f) * (size.height * 0.03f)
                        if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    drawPath(
                        path = path,
                        color = ribbonColor.copy(alpha = alpha.coerceIn(0.01f, 0.16f)),
                        style = Stroke(width = if (idx % 2 == 0) 2.2f else 5.5f, cap = StrokeCap.Round)
                    )
                }
            }
        }
        content()
    }
}

/**
 * Beveled 3D glass card with specular top-edge rim highlight and distinct UI Style rendering.
 */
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
                Color.White.copy(alpha = 0.19f + 0.06f * glow),
                Color(0xFF141824).copy(alpha = 0.36f),
                Color.White.copy(alpha = 0.06f)
            )
        )
        UiStyleMode.NEON -> Brush.linearGradient(
            listOf(
                accent.copy(alpha = 0.18f * glow + 0.06f),
                Color(0xFF0A0D16).copy(alpha = 0.90f),
                Color(0xFF05070B).copy(alpha = 0.96f)
            )
        )
        UiStyleMode.AMOLED -> Brush.verticalGradient(
            listOf(Color(0xFF050507), Color(0xFF000000))
        )
        UiStyleMode.DEFAULT -> Brush.verticalGradient(
            listOf(
                Color(0xFF1D2230).copy(alpha = 0.90f),
                Color(0xFF11141C).copy(alpha = 0.92f),
                Color(0xFF0C0E14).copy(alpha = 0.94f)
            )
        )
    }

    val borderWidth = when {
        theme.uiStyle == UiStyleMode.NEON && highlighted -> 1.8.dp
        theme.uiStyle == UiStyleMode.NEON -> 1.3.dp
        highlighted -> 1.4.dp
        else -> 1.dp
    }

    val borderBrush = when {
        theme.uiStyle == UiStyleMode.NEON && highlighted -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.9f), accent, accent.copy(alpha = 0.65f))
        )
        theme.uiStyle == UiStyleMode.NEON -> Brush.linearGradient(
            listOf(accent.copy(alpha = 0.72f), accent.copy(alpha = 0.25f + 0.25f * glow))
        )
        theme.uiStyle == UiStyleMode.GLASS && highlighted -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.90f), accent.copy(alpha = 0.60f), Color.White.copy(alpha = 0.24f))
        )
        theme.uiStyle == UiStyleMode.GLASS -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.12f))
        )
        theme.uiStyle == UiStyleMode.AMOLED && highlighted -> Brush.linearGradient(
            listOf(accent.copy(alpha = 0.90f), accent.copy(alpha = 0.45f))
        )
        theme.uiStyle == UiStyleMode.AMOLED -> Brush.verticalGradient(
            listOf(Color(0xFF343A4A), Color(0xFF1A1D26))
        )
        highlighted -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.70f), accent.copy(alpha = 0.85f), accent.copy(alpha = 0.35f))
        )
        else -> Brush.verticalGradient(
            listOf(Color(0x48FFFFFF), Color(0x16FFFFFF), Color(0x0E000000))
        )
    }

    val baseMod = modifier
        .clip(shape)
        .background(bgBrush)
        .border(BorderStroke(borderWidth, borderBrush), shape)
        .drawBehind {
            if (theme.uiStyle != UiStyleMode.AMOLED) {
                // Crisp beveled top inner gloss sheen
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.10f), Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.28f
                    ),
                    cornerRadius = CornerRadius(resolvedRadius.toPx(), resolvedRadius.toPx())
                )
            }
        }
        .let { if (onClick != null) it.clickable { onClick() } else it }

    Box(modifier = baseMod, content = content)
}

/**
 * 3D Beveled metallic circular icon medallion used across Home Quick Access, TWS, Settings & EQ Actions.
 */
@Composable
fun BeveledIconMedallion(
    icon: ImageVector,
    size: Dp = 38.dp,
    iconSize: Dp = 19.dp,
    accent: Color = SonoraColors.TextPrimary,
    highlighted: Boolean = false,
    tint: Color = Color.White,
    onClick: (() -> Unit)? = null
) {
    val mod = Modifier
        .size(size)
        .clip(CircleShape)
        .background(
            Brush.linearGradient(
                colors = if (highlighted) {
                    listOf(Color.White.copy(alpha = 0.42f), accent.copy(alpha = 0.32f), Color(0xFF0E121B))
                } else {
                    listOf(Color(0xFF3A4152), Color(0xFF141822), Color(0xFF090B10))
                },
                start = Offset(0f, 0f),
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = if (highlighted) {
                    listOf(Color.White.copy(alpha = 0.85f), accent.copy(alpha = 0.55f))
                } else {
                    listOf(Color(0x55FFFFFF), Color(0x18FFFFFF))
                }
            ),
            shape = CircleShape
        )
        .let { if (onClick != null) it.clickable { onClick() } else it }

    Box(modifier = mod, contentAlignment = Alignment.Center) {
        // Concave dark inner well
        Box(
            modifier = Modifier
                .size(size - 6.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFF202634), Color(0xFF0C0F16))
                    )
                )
                .drawBehind {
                    // Subtle upper-left specular glint
                    drawArc(
                        color = Color.White.copy(alpha = 0.24f),
                        startAngle = 205f,
                        sweepAngle = 110f,
                        useCenter = false,
                        style = Stroke(width = 2f, cap = StrokeCap.Round)
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            // Soft etched shadow behind icon glyph for 3D embossed depth
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.Black.copy(alpha = 0.65f),
                modifier = Modifier
                    .size(iconSize)
                    .offset(x = 0.8.dp, y = 1.1.dp)
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * Shared 3D brushed-chrome spherical slider knob renderer for Canvas sliders (EQ, Preamp, Visualizer, Seek).
 */
fun DrawScope.drawMetallicKnob(
    center: Offset,
    radius: Float,
    accent: Color,
    glowAlpha: Float = 0.34f,
    tintCenter: Color? = null
) {
    // 1. Soft outer glow halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf((tintCenter ?: accent).copy(alpha = glowAlpha), Color.Transparent),
            center = center,
            radius = radius * 1.85f
        ),
        radius = radius * 1.85f,
        center = center
    )

    // 2. Grounded drop shadow shifted slightly down-right
    drawCircle(
        color = Color.Black.copy(alpha = 0.62f),
        radius = radius * 1.04f,
        center = Offset(center.x + radius * 0.14f, center.y + radius * 0.24f)
    )

    // 3. Outer machined chrome bezel ring
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFFFFFFFF), Color(0xFF94A3B8), Color(0xFF334155), Color(0xFFE2E8F0)),
            start = Offset(center.x - radius, center.y - radius),
            end = Offset(center.x + radius, center.y + radius)
        ),
        radius = radius,
        center = center
    )

    // 4. Inner brushed spherical dome
    val innerR = radius * 0.80f
    drawCircle(
        brush = if (tintCenter != null) {
            Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.92f), tintCenter, Color(0xFF141822)),
                center = Offset(center.x - innerR * 0.28f, center.y - innerR * 0.30f),
                radius = innerR * 1.45f
            )
        } else {
            Brush.radialGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFD6DEE8), Color(0xFF7B879B), Color(0xFF475569)),
                center = Offset(center.x - innerR * 0.28f, center.y - innerR * 0.30f),
                radius = innerR * 1.45f
            )
        },
        radius = innerR,
        center = center
    )

    // 5. Crisp top-left glossy specular highlight bead
    drawCircle(
        color = Color.White.copy(alpha = 0.92f),
        radius = radius * 0.23f,
        center = Offset(center.x - radius * 0.30f, center.y - radius * 0.32f)
    )
}

/**
 * Pure Canvas 3D horizontal slider with recessed dark groove, glowing active track & chrome spherical knob.
 * Zero experimental Material3 APIs — works reliably across every Compose version.
 */
@Composable
fun MetallicHorizontalSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    accent: Color = Color(0xFFE2E8F0),
    modifier: Modifier = Modifier,
    rainbowTrack: Boolean = false,
    knobTint: Color? = null,
    trackHeight: Dp = 7.dp,
    knobRadius: Dp = 10.dp
) {
    val currentOnChange by rememberUpdatedState(onValueChange)
    val rangeSpan = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / rangeSpan).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(valueRange.start, valueRange.endInclusive) {
                detectTapGestures { offset ->
                    val pad = knobRadius.toPx()
                    val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                    val ratio = ((offset.x - pad) / usable).coerceIn(0f, 1f)
                    currentOnChange(valueRange.start + ratio * rangeSpan)
                }
            }
            .pointerInput(valueRange.start, valueRange.endInclusive) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val pad = knobRadius.toPx()
                    val usable = (size.width - pad * 2f).coerceAtLeast(1f)
                    val ratio = ((change.position.x - pad) / usable).coerceIn(0f, 1f)
                    currentOnChange(valueRange.start + ratio * rangeSpan)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cy = size.height / 2f
            val pad = knobRadius.toPx()
            val tH = trackHeight.toPx()
            val usableW = (size.width - pad * 2f).coerceAtLeast(1f)
            val knobX = pad + fraction * usableW

            // Recessed groove outer rim
            drawRoundRect(
                color = Color(0x30FFFFFF),
                topLeft = Offset(pad - 1f, cy - tH / 2f - 1f),
                size = Size(usableW + 2f, tH + 2f),
                cornerRadius = CornerRadius(tH, tH)
            )

            // Recessed groove base
            if (rainbowTrack) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFFFF3B30),
                            Color(0xFFFFCC00),
                            Color(0xFF34C759),
                            Color(0xFF38BDF8),
                            Color(0xFF3B82F6),
                            Color(0xFFA855F7),
                            Color(0xFFFF3B30)
                        ),
                        startX = pad,
                        endX = pad + usableW
                    ),
                    topLeft = Offset(pad, cy - tH / 2f),
                    size = Size(usableW, tH),
                    cornerRadius = CornerRadius(tH, tH)
                )
            } else {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF0A0C12), Color(0xFF202533)),
                        startY = cy - tH / 2f,
                        endY = cy + tH / 2f
                    ),
                    topLeft = Offset(pad, cy - tH / 2f),
                    size = Size(usableW, tH),
                    cornerRadius = CornerRadius(tH, tH)
                )

                // Active luminous fill track
                val activeW = (knobX - pad).coerceAtLeast(0f)
                if (activeW > 1f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(accent.copy(alpha = 0.65f), Color.White.copy(alpha = 0.95f)),
                            startX = pad,
                            endX = knobX
                        ),
                        topLeft = Offset(pad, cy - tH / 2f),
                        size = Size(activeW, tH),
                        cornerRadius = CornerRadius(tH, tH)
                    )
                }
            }

            // 3D Chrome spherical knob
            drawMetallicKnob(
                center = Offset(knobX, cy),
                radius = knobRadius.toPx(),
                accent = knobTint ?: accent,
                glowAlpha = 0.36f,
                tintCenter = knobTint
            )
        }
    }
}

@Composable
fun SonoraBrandBadge(size: Dp = 36.dp) {
    Image(
        painter = painterResource(id = R.drawable.ic_sonora_logo),
        contentDescription = "SONORA Logo",
        modifier = Modifier.size(size)
    )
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
        color = if (selected) accent.copy(alpha = 0.20f) else Color(0xFF12151E).copy(alpha = 0.86f),
        border = BorderStroke(
            width = if (selected) 1.2.dp else 1.dp,
            brush = if (selected) {
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.78f), accent))
            } else {
                Brush.verticalGradient(listOf(Color(0x36FFFFFF), Color(0x14FFFFFF)))
            }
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
