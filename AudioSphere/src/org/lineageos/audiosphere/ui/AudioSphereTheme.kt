/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lineageos.audiosphere.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

/** Palette used by the AudioSphere sound effects screen in both system themes. */
data class AudioSpherePalette(
    val isDark: Boolean,
    val background: Color,
    val glowPrimary: Color,
    val glowAccent: Color,
    val glowWarm: Color,
    val surface: Color,
    val glass: Color,
    val glassElevated: Color,
    val glassTop: Color,
    val glassBottom: Color,
    val glassElevatedTop: Color,
    val glassElevatedBottom: Color,
    val primary: Color,
    val accent: Color,
    val warm: Color,
    val text: Color,
    val secondary: Color,
    val outline: Color,
    val highlight: Color,
    val shadow: Color,
    val glassPanelTop: Color,
    val glassPanelBottom: Color,
    val glassPanelRim: Color,
)

val DarkAudioSpherePalette = AudioSpherePalette(
    isDark = true,
    background = Color(0xFF020305),
    glowPrimary = Color(0x5C00F2FF),
    glowAccent = Color(0x52BC13FE),
    glowWarm = Color(0x30FFB86B),
    surface = Color(0xFF0A0C14),
    glass = Color(0xD90A0C14),
    glassElevated = Color(0xEB121520),
    glassTop = Color(0xE6111520),
    glassBottom = Color(0xCC0A0C14),
    glassElevatedTop = Color(0xF21A1F2D),
    glassElevatedBottom = Color(0xE0121520),
    primary = Color(0xFF00F2FF),
    accent = Color(0xFFBC13FE),
    warm = Color(0xFFFFB86B),
    text = Color(0xFFF6F8FC),
    secondary = Color(0xFF98A5BA),
    outline = Color(0xFF232A38),
    highlight = Color(0x33FFFFFF),
    shadow = Color(0x66000000),
    glassPanelTop = Color(0x47FFFFFF),
    glassPanelBottom = Color(0x12FFFFFF),
    glassPanelRim = Color(0x5CFFFFFF),
)

val LightAudioSpherePalette = AudioSpherePalette(
    isDark = false,
    background = Color(0xFFEDF2FC),
    glowPrimary = Color(0x73A7DDFF),
    glowAccent = Color(0x66C9B5FF),
    glowWarm = Color(0x3BFFE3C2),
    surface = Color(0xFFFFFFFF),
    glass = Color(0xE0FFFFFF),
    glassElevated = Color(0xF5FFFFFF),
    glassTop = Color(0xEBFFFFFF),
    glassBottom = Color(0xD9FFFFFF),
    glassElevatedTop = Color(0xFAFFFFFF),
    glassElevatedBottom = Color(0xEBF8FAFF),
    primary = Color(0xFF007C8F),
    accent = Color(0xFF7C3AED),
    warm = Color(0xFFC2410C),
    text = Color(0xFF0B1220),
    secondary = Color(0xFF5D6B80),
    outline = Color(0xFFC9D5E8),
    highlight = Color(0xE6FFFFFF),
    shadow = Color(0x260F1E3C),
    glassPanelTop = Color(0xE6FFFFFF),
    glassPanelBottom = Color(0x59FFFFFF),
    glassPanelRim = Color(0xF2FFFFFF),
)

val LocalAudioSpherePalette = staticCompositionLocalOf { DarkAudioSpherePalette }

@Composable
fun rememberAudioSpherePalette(): AudioSpherePalette =
    if (isSystemInDarkTheme()) DarkAudioSpherePalette else LightAudioSpherePalette

/** Full-screen backdrop: soft colored glows over the theme base colour. */
/** Full-screen backdrop: soft colored glows and heavily blurred frosted-glass shapes. */
@Composable
fun AudioSphereBackground(modifier: Modifier = Modifier) {
    val palette = LocalAudioSpherePalette.current
    Box(modifier = modifier.background(palette.background)) {
        // Blurred color field and frosted-glass bodies.
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .blur(radius = 28.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded),
        ) {
            val w = size.width
            val h = size.height
            val primaryCenter = Offset(w * 0.12f, h * 0.08f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.glowPrimary, Color.Transparent),
                    center = primaryCenter,
                    radius = w * 0.95f,
                ),
                radius = w * 0.95f,
                center = primaryCenter,
            )
            val accentCenter = Offset(w * 0.96f, h * 0.40f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.glowAccent, Color.Transparent),
                    center = accentCenter,
                    radius = w * 0.88f,
                ),
                radius = w * 0.88f,
                center = accentCenter,
            )
            val warmCenter = Offset(w * 0.32f, h * 0.94f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.glowWarm, Color.Transparent),
                    center = warmCenter,
                    radius = w * 0.90f,
                ),
                radius = w * 0.90f,
                center = warmCenter,
            )

            // Frosted-glass orb floating behind the top content.
            val orbCenter = Offset(w * 0.90f, h * 0.13f)
            val orbRadius = w * 0.48f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.glassPanelTop,
                        palette.glassPanelBottom,
                        Color.Transparent,
                    ),
                    center = orbCenter,
                    radius = orbRadius,
                ),
                radius = orbRadius,
                center = orbCenter,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.highlight.copy(alpha = if (palette.isDark) 0.18f else 0.55f),
                        Color.Transparent,
                    ),
                    center = Offset(orbCenter.x - orbRadius * 0.34f, orbCenter.y - orbRadius * 0.36f),
                    radius = orbRadius * 0.46f,
                ),
                radius = orbRadius * 0.46f,
                center = Offset(orbCenter.x - orbRadius * 0.34f, orbCenter.y - orbRadius * 0.36f),
            )

            // Angled frosted-glass panel on the left, with a soft drop shadow.
            val panelCenter = Offset(w * 0.12f, h * 0.36f)
            rotate(degrees = -18f, pivot = panelCenter) {
                val panelTopLeft = Offset(w * -0.20f, h * 0.29f)
                val panelSize = Size(w * 0.80f, h * 0.17f)
                val panelCorner = CornerRadius(w * 0.22f, w * 0.22f)
                val panelShadowTopLeft = Offset(panelTopLeft.x, panelTopLeft.y + 10.dp.toPx())
                drawRoundRect(
                    color = palette.shadow.copy(alpha = if (palette.isDark) 0.35f else 0.20f),
                    topLeft = panelShadowTopLeft,
                    size = panelSize,
                    cornerRadius = panelCorner,
                )
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(palette.glassPanelTop, palette.glassPanelBottom),
                        start = panelTopLeft,
                        end = Offset(panelTopLeft.x + panelSize.width, panelTopLeft.y + panelSize.height),
                    ),
                    topLeft = panelTopLeft,
                    size = panelSize,
                    cornerRadius = panelCorner,
                )
            }

            // Lower-right glass dome.
            val domeCenter = Offset(w * 0.94f, h * 0.78f)
            val domeRadius = w * 0.34f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.glassPanelTop.copy(alpha = palette.glassPanelTop.alpha * 0.75f),
                        palette.glassPanelBottom,
                        Color.Transparent,
                    ),
                    center = domeCenter,
                    radius = domeRadius,
                ),
                radius = domeRadius,
                center = domeCenter,
            )

            // Small lower-left frosted bubble.
            val bubbleCenter = Offset(w * 0.10f, h * 0.62f)
            val bubbleRadius = w * 0.17f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.glassPanelTop.copy(alpha = palette.glassPanelTop.alpha * 0.8f),
                        palette.glassPanelBottom,
                        Color.Transparent,
                    ),
                    center = Offset(bubbleCenter.x - bubbleRadius * 0.3f, bubbleCenter.y - bubbleRadius * 0.3f),
                    radius = bubbleRadius,
                ),
                radius = bubbleRadius,
                center = bubbleCenter,
            )

            // Soft diagonal light streaks for the glass sheen.
            rotate(degrees = -24f, pivot = Offset(w * 0.5f, h * 0.55f)) {
                val streakTopLeft = Offset(w * 0.15f, h * 0.51f)
                val streakSize = Size(w * 1.4f, h * 0.075f)
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            palette.glassPanelTop.copy(
                                alpha = if (palette.isDark) 0.22f else 0.42f,
                            ),
                            Color.Transparent,
                        ),
                    ),
                    topLeft = streakTopLeft,
                    size = streakSize,
                    cornerRadius = CornerRadius(h * 0.038f, h * 0.038f),
                )
                val thinTopLeft = Offset(w * 0.05f, h * 0.62f)
                val thinSize = Size(w * 1.2f, h * 0.025f)
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            palette.highlight.copy(
                                alpha = if (palette.isDark) 0.16f else 0.55f,
                            ),
                            Color.Transparent,
                        ),
                    ),
                    topLeft = thinTopLeft,
                    size = thinSize,
                    cornerRadius = CornerRadius(h * 0.013f, h * 0.013f),
                )
            }
        }

        // Crisp crystal rims over the blurred field.
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            val orbCenter = Offset(w * 0.90f, h * 0.13f)
            val orbRadius = w * 0.48f
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(palette.glassPanelRim, Color.Transparent),
                    start = Offset(orbCenter.x - orbRadius, orbCenter.y - orbRadius),
                    end = Offset(orbCenter.x + orbRadius, orbCenter.y + orbRadius),
                ),
                radius = orbRadius,
                center = orbCenter,
                style = Stroke(width = 1.2.dp.toPx()),
            )

            val panelCenter = Offset(w * 0.12f, h * 0.36f)
            rotate(degrees = -18f, pivot = panelCenter) {
                val panelTopLeft = Offset(w * -0.20f, h * 0.29f)
                val panelSize = Size(w * 0.80f, h * 0.17f)
                val panelCorner = CornerRadius(w * 0.22f, w * 0.22f)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.glassPanelRim, Color.Transparent),
                        startY = panelTopLeft.y,
                        endY = panelTopLeft.y + panelSize.height * 0.65f,
                    ),
                    topLeft = panelTopLeft,
                    size = panelSize,
                    cornerRadius = panelCorner,
                    style = Stroke(width = 1.2.dp.toPx()),
                )
                val sheenY = panelTopLeft.y + 8.dp.toPx()
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, palette.highlight, Color.Transparent),
                        startX = panelTopLeft.x + panelSize.width * 0.12f,
                        endX = panelTopLeft.x + panelSize.width * 0.88f,
                    ),
                    start = Offset(panelTopLeft.x + panelSize.width * 0.12f, sheenY),
                    end = Offset(panelTopLeft.x + panelSize.width * 0.88f, sheenY),
                    strokeWidth = 1.2.dp.toPx(),
                )
            }

            val domeCenter = Offset(w * 0.94f, h * 0.78f)
            val domeRadius = w * 0.34f
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, palette.glassPanelRim),
                    start = Offset(domeCenter.x - domeRadius, domeCenter.y - domeRadius),
                    end = Offset(domeCenter.x + domeRadius, domeCenter.y + domeRadius),
                ),
                radius = domeRadius,
                center = domeCenter,
                style = Stroke(width = 1.dp.toPx()),
            )

            val bubbleCenter = Offset(w * 0.10f, h * 0.62f)
            val bubbleRadius = w * 0.17f
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(palette.glassPanelRim, Color.Transparent),
                    start = Offset(bubbleCenter.x - bubbleRadius, bubbleCenter.y - bubbleRadius),
                    end = Offset(bubbleCenter.x + bubbleRadius, bubbleCenter.y + bubbleRadius),
                ),
                radius = bubbleRadius,
                center = bubbleCenter,
                style = Stroke(width = 1.dp.toPx()),
            )
        }
    }
}

/** Translucent frosted-glass surface with a subtle sheen border and soft shadow. */
fun Modifier.glass(palette: AudioSpherePalette, shape: Shape, elevated: Boolean = false): Modifier {
    val top = if (elevated) palette.glassElevatedTop else palette.glassTop
    val bottom = if (elevated) palette.glassElevatedBottom else palette.glassBottom
    val shadow = if (palette.isDark) {
        Modifier
    } else {
        Modifier.shadow(
            elevation = 10.dp,
            shape = shape,
            ambientColor = palette.shadow,
            spotColor = palette.shadow,
        )
    }
    return shadow
        .clip(shape)
        .background(Brush.verticalGradient(listOf(top, bottom)))
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(listOf(palette.highlight, palette.outline)),
            shape = shape,
        )
}
