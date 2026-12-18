package com.example.ui.components

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.LiquidGlassConfig

val LocalLiquidGlass = compositionLocalOf { LiquidGlassConfig() }

@Composable
fun LiquidGlassContainer(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    solidFallbackColor: Color = MaterialTheme.colorScheme.surface,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalLiquidGlass.current
    val dark = isSystemInDarkTheme()

    if (!glass.enabled) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(solidFallbackColor),
            content = content
        )
        return
    }

    val level = glass.level.coerceIn(0.1f, 1.0f)
    val baseAlpha = if (dark) 0.24f + (0.28f * level) else 0.42f + (0.36f * level)
    val topSheenAlpha = if (dark) 0.22f * level else 0.72f * level
    val bottomTintAlpha = if (dark) 0.14f * level else 0.28f * level
    val borderTopAlpha = if (dark) 0.45f * level else 0.90f * level
    val borderBottomAlpha = if (dark) 0.16f * level else 0.32f * level

    val glassBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = topSheenAlpha),
            solidFallbackColor.copy(alpha = baseAlpha),
            MaterialTheme.colorScheme.primary.copy(alpha = bottomTintAlpha * 0.35f)
        ),
        start = Offset.Zero,
        end = Offset(600f, 600f)
    )

    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = borderTopAlpha),
            Color.White.copy(alpha = borderBottomAlpha),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f * level)
        )
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(glassBrush)
            .border(width = 1.dp, brush = rimBrush, shape = shape)
            .drawWithContent {
                drawContent()
                // Specular top caustic shimmer line
                drawLine(
                    color = Color.White.copy(alpha = if (dark) 0.28f * level else 0.65f * level),
                    start = Offset(size.width * 0.08f, 1.5f),
                    end = Offset(size.width * 0.92f, 1.5f),
                    strokeWidth = 2f
                )
            },
        content = content
    )
}

@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    blurRadius: Dp = 28.dp
) {
    val glass = LocalLiquidGlass.current
    if (!glass.enabled) return

    val level = glass.level.coerceIn(0.1f, 1.0f)
    val effectiveBlur = (blurRadius.value * level).dp
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val canvasModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        modifier
            .fillMaxSize()
            .blur(effectiveBlur)
    } else {
        modifier.fillMaxSize()
    }

    Canvas(modifier = canvasModifier) {
        val alphaBoost = 0.14f + (0.22f * level)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = alphaBoost), Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.12f),
                radius = size.minDimension * 0.55f
            ),
            radius = size.minDimension * 0.55f,
            center = Offset(size.width * 0.15f, size.height * 0.12f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondary.copy(alpha = alphaBoost * 0.9f), Color.Transparent),
                center = Offset(size.width * 0.88f, size.height * 0.34f),
                radius = size.minDimension * 0.48f
            ),
            radius = size.minDimension * 0.48f,
            center = Offset(size.width * 0.88f, size.height * 0.34f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(tertiary.copy(alpha = alphaBoost * 0.6f), Color.Transparent),
                center = Offset(size.width * 0.45f, size.height * 0.85f),
                radius = size.minDimension * 0.52f
            ),
            radius = size.minDimension * 0.52f,
            center = Offset(size.width * 0.45f, size.height * 0.85f)
        )
    }
}
