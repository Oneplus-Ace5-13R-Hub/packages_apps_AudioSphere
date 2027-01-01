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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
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
    background = Color(0xFF04060C),
    glowPrimary = Color(0x4D00D9F2),
    glowAccent = Color(0x3D9B4DFF),
    glowWarm = Color(0x267B4DFF),
    surface = Color(0xFF080D18),
    glass = Color(0xE609101C),
    glassElevated = Color(0xEB0D1524),
    glassTop = Color(0xE60E1626),
    glassBottom = Color(0xCC070C18),
    glassElevatedTop = Color(0xF2121C2E),
    glassElevatedBottom = Color(0xE00A1120),
    primary = Color(0xFF1FE4FF),
    accent = Color(0xFFB44DFF),
    warm = Color(0xFFFFB86B),
    text = Color(0xFFF5F8FF),
    secondary = Color(0xFF93A2BA),
    outline = Color(0xFF1D2B42),
    highlight = Color(0x2EFFFFFF),
    shadow = Color(0x66000000),
    glassPanelTop = Color(0x33FFFFFF),
    glassPanelBottom = Color(0x0DFFFFFF),
    glassPanelRim = Color(0x40FFFFFF),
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

/** Palette follows the system light or dark theme. */
@Composable
fun rememberAudioSpherePalette(): AudioSpherePalette =
    if (isSystemInDarkTheme()) DarkAudioSpherePalette else LightAudioSpherePalette

/** Full-screen backdrop: deep navy base with soft cyan and violet aurora glows. */
@Composable
fun AudioSphereBackground(modifier: Modifier = Modifier) {
    val palette = LocalAudioSpherePalette.current
    Box(modifier = modifier.background(palette.background)) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            fun glow(color: Color, centerX: Float, centerY: Float, radiusScale: Float) {
                val center = Offset(w * centerX, h * centerY)
                val radius = w * radiusScale
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(color, Color.Transparent),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
            }

            // Cyan bloom behind the banner and header.
            glow(palette.glowPrimary, 0.18f, 0.02f, 0.95f)
            glow(palette.glowPrimary, 0.92f, 0.30f, 0.80f)
            // Violet bloom on the lower half where the cards float.
            glow(palette.glowAccent, 0.06f, 0.62f, 0.85f)
            glow(palette.glowAccent, 0.96f, 0.86f, 0.90f)
            glow(palette.glowWarm, 0.50f, 1.02f, 0.95f)
        }
    }
}

/** Translucent frosted-glass surface with a neon rim, specular sheen and 3D lift. */
fun Modifier.glass(palette: AudioSpherePalette, shape: Shape, elevated: Boolean = false): Modifier {
    val top = if (elevated) palette.glassElevatedTop else palette.glassTop
    val bottom = if (elevated) palette.glassElevatedBottom else palette.glassBottom
    val shadowColor = if (palette.isDark) {
        Color.Black.copy(alpha = if (elevated) 0.55f else 0.42f)
    } else {
        palette.shadow
    }
    val rim = if (palette.isDark) {
        listOf(
            palette.glassPanelRim,
            palette.primary.copy(alpha = if (elevated) 0.55f else 0.70f),
            palette.outline,
            palette.accent.copy(alpha = 0.50f),
        )
    } else {
        listOf(
            Color.White.copy(alpha = 0.98f),
            palette.primary.copy(alpha = 0.50f),
            palette.outline,
            palette.accent.copy(alpha = 0.30f),
        )
    }
    return Modifier
        // Elevation is kept in both themes so the panels feel lifted instead of flat.
        .shadow(
            elevation = if (elevated) 18.dp else 12.dp,
            shape = shape,
            clip = false,
            ambientColor = shadowColor,
            spotColor = shadowColor,
        )
        .clip(shape)
        .background(Brush.verticalGradient(listOf(top, bottom)))
        .drawBehind {
            // Top glass reflection, diagonal glare and a soft inner bottom glow.
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        palette.glassPanelTop,
                        Color.Transparent,
                        palette.glassPanelBottom,
                    ),
                    startY = 0f,
                    endY = size.height,
                ),
            )
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        palette.highlight.copy(alpha = palette.highlight.alpha * 0.55f),
                        Color.Transparent,
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width * 0.72f, size.height * 0.48f),
                ),
            )
            // Inner bevel along the top edge for a 3D glass rim.
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        palette.glassPanelRim,
                        palette.highlight.copy(alpha = palette.highlight.alpha * 0.7f),
                        palette.glassPanelRim,
                        Color.Transparent,
                    ),
                ),
                start = Offset(size.width * 0.08f, 1f),
                end = Offset(size.width * 0.92f, 1f),
                strokeWidth = 1f,
            )
        }
        .border(
            width = if (elevated) 1.2.dp else 1.dp,
            brush = Brush.linearGradient(rim),
            shape = shape,
        )
}
