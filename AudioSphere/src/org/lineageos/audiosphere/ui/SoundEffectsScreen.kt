/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lineageos.audiosphere.ui

import android.content.Context
import android.net.Uri
import android.os.Vibrator
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SpeakerPhone
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject
import org.lineageos.audiosphere.R
import org.lineageos.audiosphere.audio.AudioSphereApps
import org.lineageos.audiosphere.audio.AudioSphereController
import org.lineageos.audiosphere.audio.AudioSphereMode
import org.lineageos.audiosphere.audio.AudioSpherePreset
import org.lineageos.audiosphere.audio.AudioSphereScene
import org.lineageos.audiosphere.audio.AudioSphereState
import org.lineageos.audiosphere.ui.LocalAudioSpherePalette
import org.lineageos.audiosphere.ui.OnResume
import org.lineageos.audiosphere.ui.AudioSpherePalette
import org.lineageos.audiosphere.ui.SettingsScroll
import org.lineageos.audiosphere.ui.appLabel
import org.lineageos.audiosphere.ui.glass
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.launch

private val BAND_LABELS = listOf("31", "62", "125", "250", "500", "1K", "2K", "4K", "8K", "16K")

private enum class EqView { CURVE, SLIDERS }

private fun modeGradient(mode: AudioSphereMode, ax: AudioSpherePalette): List<Color> = when (mode) {
    AudioSphereMode.SMART -> listOf(ax.primary, ax.accent)
    AudioSphereMode.IMMERSIVE -> listOf(ax.primary, ax.accent)
    AudioSphereMode.FIDELITY -> listOf(ax.accent, ax.primary)
    AudioSphereMode.GAME -> listOf(ax.accent, ax.warm)
    AudioSphereMode.CUSTOM -> listOf(ax.warm, ax.accent, ax.primary)
}

private fun cyanGradient(): Brush = Brush.linearGradient(
    colors = listOf(Color(0xFF087A9B), Color(0xFF16BBDC)),
)

private fun sceneName(profile: Int): Int = when (profile) {
    AudioSphereApps.PROFILE_MOVIE, AudioSphereApps.PROFILE_MOVIE_PORTRAIT -> R.string.sound_effects_scene_video
    AudioSphereApps.PROFILE_MUSIC -> R.string.sound_effects_scene_music
    AudioSphereApps.PROFILE_GAME1, AudioSphereApps.PROFILE_GAME2 -> R.string.sound_effects_scene_gaming
    AudioSphereApps.PROFILE_VOICE -> R.string.sound_effects_scene_voice
    AudioSphereApps.PROFILE_SHORT_VIDEO -> R.string.sound_effects_scene_short_video
    else -> R.string.sound_effects_scene_standard
}

private fun formatDb(db: Int): String = when {
    db > 0 -> "+$db dB"
    db < 0 -> "$db dB"
    else -> "0 dB"
}

private fun compactDb(db: Int): String = when {
    db > 0 -> "+$db"
    db < 0 -> "$db"
    else -> "0"
}

@Composable
private fun dBColor(db: Int): Color {
    val ax = LocalAudioSpherePalette.current
    return when {
        db > 0 -> ax.primary
        db < 0 -> ax.warm
        else -> ax.text
    }
}

private fun sliderValue(y: Float, height: Int, range: Int): Int {
    if (height <= 0) return 0
    val fraction = (0.5f - y / height).coerceIn(-0.5f, 0.5f)
    return (fraction * 2f * range).roundToInt().coerceIn(-range, range)
}

private fun performHaptic(vibrator: Vibrator) {
    try {
        if (vibrator.hasVibrator()) vibrator.vibrate(12L)
    } catch (_: Exception) {
        // Haptics are best-effort only.
    }
}

// ============================================================================
// Screen
// ============================================================================
@Composable
fun SoundEffectsScreen(contentPadding: PaddingValues, onBack: () -> Unit) {
    val context = LocalContext.current
    val controller = remember { AudioSphereController.getInstance(context) }
    val state by controller.state.collectAsState()
    val spatialAvailable = remember { controller.isSpeakerSpatialAvailable() }
    val vibrator = remember { context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator }
    val haptic = { performHaptic(vibrator) }

    var eqView by remember { mutableStateOf(EqView.CURVE) }
    var selectedBand by remember { mutableIntStateOf(5) }
    var selectedTab by remember { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    var soundOffset by remember { mutableIntStateOf(0) }
    var eqOffset by remember { mutableIntStateOf(0) }
    var enhanceOffset by remember { mutableIntStateOf(0) }

    val spatialBlocks = state.spatial && !state.headphones
    val adjustable = state.available && state.enabled && !spatialBlocks

    OnResume {
        controller.refresh()
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            val ok = writePreset(context, uri, encodePreset(state.gains))
            Toast.makeText(
                context,
                if (ok) R.string.sound_effects_eq_exported else R.string.sound_effects_eq_export_failed,
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val gains = readPreset(context, uri)
            if (gains == null) {
                Toast.makeText(
                    context,
                    R.string.sound_effects_eq_invalid_file,
                    Toast.LENGTH_SHORT,
                ).show()
            } else {
                gains.forEachIndexed { band, db -> controller.setBand(band, db) }
                Toast.makeText(
                    context,
                    R.string.sound_effects_eq_imported,
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    SettingsScroll(contentPadding, scrollState) {
        AudioSphereBanner(onBack = onBack)

        ScreenHeader(
            state = state,
            onEnabledChange = { controller.setEnabled(it) },
        )

        SignatureCard(
            state = state,
            spatialBlocks = spatialBlocks,
        )

        AudioSphereTabs(
            selected = selectedTab,
            onSelect = { tab ->
                selectedTab = tab
                haptic()
                val target = when (tab) {
                    0 -> soundOffset
                    1 -> eqOffset
                    else -> enhanceOffset
                }
                scope.launch { scrollState.animateScrollTo(target.coerceAtLeast(0)) }
            },
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned {
                    soundOffset = it.positionInParent().y.roundToInt()
                },
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GlassSection(title = stringResource(R.string.sound_effects_scene_title)) {
                SceneChips(
                    scene = state.scene,
                    enabled = adjustable,
                    onSelect = { controller.setScene(it) },
                )
            }
            GlassSection(title = stringResource(R.string.sound_effects_section_mode)) {
                ModeRow(
                    mode = state.mode,
                    enabled = adjustable,
                    onSelect = { controller.setMode(it) },
                )
            }
        }

        EqualizerPanel(
            state = state,
            enabled = adjustable,
            deviceLabel = deviceLabel(state),
            view = eqView,
            onViewChange = { eqView = it },
            selectedBand = selectedBand,
            onSelectBand = { selectedBand = it },
            onBandChange = { band, db -> controller.setBand(band, db) },
            onPreset = { controller.setPreset(it) },
            onResetAll = { controller.resetCustom() },
            onExport = { exportLauncher.launch("AudioSphere_EQ.json") },
            onImport = { importLauncher.launch(arrayOf("*/*")) },
            haptic = haptic,
            modifier = Modifier.onGloballyPositioned {
                eqOffset = it.positionInParent().y.roundToInt()
            },
        )

        EnhancementsCard(
            state = state,
            adjustable = adjustable,
            spatialAvailable = spatialAvailable,
            onSpeakerBoost = { controller.setSpeakerBoost(it) },
            onSpatial = { controller.setSpeakerSpatialEnabled(it) },
            onVolumeLeveler = { controller.setDolbyVolumeLeveler(it) },
            modifier = Modifier.onGloballyPositioned {
                enhanceOffset = it.positionInParent().y.roundToInt()
            },
        )

        Spacer(Modifier.height(8.dp))
    }
}

// ============================================================================
// Screen header
// ============================================================================
@Composable
private fun deviceLabel(state: AudioSphereState): String = stringResource(
    when {
        state.bluetooth -> R.string.sound_effects_bluetooth
        state.headphones -> R.string.sound_effects_headphones
        else -> R.string.sound_effects_speaker
    },
)

@Composable
private fun ScreenHeader(
    state: AudioSphereState,
    onEnabledChange: (Boolean) -> Unit,
) {
    val ax = LocalAudioSpherePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(ax.primary),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.sound_effects_stage_label).uppercase(),
                color = ax.primary,
                fontSize = 11.sp,
                letterSpacing = 2.2.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.sound_effects_title),
                modifier = Modifier.weight(1f),
                color = ax.text,
                fontSize = 24.sp,
                lineHeight = 28.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            DevicePill(state)
            AxSwitch(
                checked = state.enabled,
                enabled = state.available,
                onCheckedChange = onEnabledChange,
            )
        }
    }
}

@Composable
private fun DevicePill(state: AudioSphereState) {
    val ax = LocalAudioSpherePalette.current
    Row(
        modifier = Modifier
            .glass(ax, CircleShape, elevated = true)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = when {
                state.bluetooth -> Icons.Rounded.BluetoothAudio
                state.headphones -> Icons.Rounded.Headphones
                else -> Icons.Rounded.SpeakerPhone
            },
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = ax.primary,
        )
        Text(
            text = deviceLabel(state),
            color = ax.text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
        )
    }
}

// ============================================================================
// Sound signature card
// ============================================================================
@Composable
private fun SignatureCard(
    state: AudioSphereState,
    spatialBlocks: Boolean,
) {
    val ax = LocalAudioSpherePalette.current
    val (headline, detail) = statusInfo(state, spatialBlocks)
    val active = state.available && state.enabled && state.blockedBy == null && !spatialBlocks

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glass(ax, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = headline,
                color = ax.text,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = detail,
                color = ax.secondary,
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        SignaturePanel(
            active = active,
            mode = state.mode,
            gains = state.gains,
        )
    }
}

// ============================================================================
// Top tab selector (jumps to each section of the page)
// ============================================================================
@Composable
private fun AudioSphereTabs(
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val ax = LocalAudioSpherePalette.current
    val shape = RoundedCornerShape(20.dp)
    val tabs = listOf(
        stringResource(R.string.sound_effects_tab_sound) to Icons.Rounded.GraphicEq,
        stringResource(R.string.sound_effects_eq_title) to Icons.Rounded.Tune,
        stringResource(R.string.sound_effects_section_extra) to Icons.Rounded.Refresh,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass(ax, shape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        tabs.forEachIndexed { index, (label, icon) ->
            val active = selected == index
            val itemShape = RoundedCornerShape(16.dp)
            val background = if (active) {
                Modifier
                    .shadow(
                        elevation = 8.dp,
                        shape = itemShape,
                        clip = false,
                        ambientColor = ax.primary.copy(alpha = 0.55f),
                        spotColor = ax.primary.copy(alpha = 0.55f),
                    )
                    .background(cyanGradient())
                    .drawBehind {
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.30f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.12f),
                                ),
                            ),
                        )
                    }
            } else {
                Modifier
            }
            val border = if (active) {
                Modifier.border(
                    1.dp,
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.65f),
                            ax.primary.copy(alpha = 0.70f),
                            ax.accent.copy(alpha = 0.45f),
                        ),
                    ),
                    itemShape,
                )
            } else {
                Modifier
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(itemShape)
                    .then(background)
                    .then(border)
                    .clickable { onSelect(index) }
                    .padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                    tint = if (active) Color.White else ax.primary.copy(alpha = 0.85f),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    color = if (active) Color.White else ax.text.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun GlassSection(
    title: String,
    content: @Composable () -> Unit,
) {
    val ax = LocalAudioSpherePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glass(ax, RoundedCornerShape(22.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = title.uppercase(),
            color = ax.text.copy(alpha = 0.86f),
            fontSize = 10.sp,
            letterSpacing = 1.8.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 2.dp),
        )
        content()
    }
}

@Composable
private fun statusInfo(state: AudioSphereState, spatialBlocks: Boolean): Pair<String, String> {
    val context = LocalContext.current
    val app = state.app
    val blocked = state.blockedBy
    val blockedLabel = if (blocked != null) appLabel(context, blocked).ifEmpty { blocked } else ""

    val headline = when {
        !state.available -> stringResource(R.string.sound_effects_unavailable)
        !state.enabled -> stringResource(R.string.sound_effects_off)
        spatialBlocks -> stringResource(R.string.sound_effects_off_spatial)
        blocked != null -> stringResource(R.string.sound_effects_blocked, blockedLabel)
        state.mode == AudioSphereMode.CUSTOM -> stringResource(state.mode.title)
        state.scene != AudioSphereScene.AUTO -> stringResource(state.scene.title)
        state.mode == AudioSphereMode.SMART && app != null -> stringResource(
            R.string.sound_effects_now,
            stringResource(sceneName(state.profile)),
            appLabel(context, app).ifEmpty { app },
        )
        else -> stringResource(state.mode.title)
    }

    val detail = when {
        !state.available -> stringResource(R.string.sound_effects_switch_summary)
        !state.enabled -> stringResource(R.string.sound_effects_off_summary)
        spatialBlocks -> stringResource(R.string.sound_effects_off_summary)
        blocked != null -> stringResource(R.string.sound_effects_off_summary)
        state.mode == AudioSphereMode.CUSTOM -> stringResource(R.string.sound_effects_mode_custom_summary)
        else -> stringResource(state.mode.summary)
    }

    return headline to detail
}

// ============================================================================
// Listening mode row
// ============================================================================
@Composable
private fun ModeRow(mode: AudioSphereMode, enabled: Boolean, onSelect: (AudioSphereMode) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        AudioSphereMode.entries.forEach { item ->
            ModeCard(
                modifier = Modifier.weight(1f),
                mode = item,
                selected = item == mode,
                enabled = enabled,
                onSelect = onSelect,
            )
        }
    }
}

@Composable
private fun ModeCard(
    modifier: Modifier,
    mode: AudioSphereMode,
    selected: Boolean,
    enabled: Boolean,
    onSelect: (AudioSphereMode) -> Unit,
) {
    val ax = LocalAudioSpherePalette.current
    val shape = RoundedCornerShape(14.dp)
    val tileShape = RoundedCornerShape(9.dp)
    val colors = modeGradient(mode, ax)
    val cardBackground = if (selected) {
        Brush.verticalGradient(
            listOf(
                ax.primary.copy(alpha = 0.24f),
                ax.glassElevatedTop,
                ax.glassElevatedBottom,
            ),
        )
    } else {
        Brush.verticalGradient(
            listOf(
                ax.glassElevatedTop.copy(alpha = 0.86f),
                ax.glass,
            ),
        )
    }
    val cardBorder = if (selected) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.55f),
                ax.primary,
                ax.accent.copy(alpha = 0.75f),
            ),
        )
    } else {
        Brush.linearGradient(
            listOf(
                ax.glassPanelRim.copy(alpha = 0.45f),
                ax.outline,
                ax.accent.copy(alpha = 0.28f),
            ),
        )
    }
    val titleColor by animateColorAsState(
        targetValue = if (selected) ax.primary else ax.text,
        animationSpec = tween(220),
        label = "mode-card-title",
    )
    val tileBrush = Brush.linearGradient(
        colors = listOf(
            colors.first().copy(alpha = if (selected) 0.32f else 0.16f),
            colors.last().copy(alpha = if (selected) 0.24f else 0.12f),
        ),
    )
    val tileBorder = Brush.linearGradient(
        colors = listOf(
            colors.first().copy(alpha = if (selected) 0.90f else 0.40f),
            colors.last().copy(alpha = if (selected) 0.72f else 0.30f),
        ),
    )
    val glow = if (selected) {
        Modifier.shadow(
            elevation = 16.dp,
            shape = shape,
            clip = false,
            ambientColor = ax.primary.copy(alpha = 0.55f),
            spotColor = ax.primary.copy(alpha = 0.55f),
        )
    } else {
        Modifier.shadow(
            elevation = 6.dp,
            shape = shape,
            clip = false,
            ambientColor = ax.shadow.copy(alpha = 0.45f),
            spotColor = ax.shadow.copy(alpha = 0.45f),
        )
    }
    Column(
        modifier = modifier
            .height(122.dp)
            .then(glow)
            .clip(shape)
            .background(cardBackground)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (selected) 0.22f else 0.12f),
                            Color.Transparent,
                            Color.Black.copy(alpha = if (ax.isDark) 0.14f else 0.03f),
                        ),
                    ),
                )
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            ax.highlight.copy(alpha = ax.highlight.alpha * 0.5f),
                            Color.Transparent,
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width * 0.75f, size.height * 0.45f),
                    ),
                )
            }
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                brush = cardBorder,
                shape = shape,
            )
            .clickable(enabled = enabled) { onSelect(mode) }
            .alpha(if (enabled) 1f else 0.5f)
            .padding(horizontal = 6.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(tileShape)
                .background(tileBrush)
                .border(1.dp, tileBorder, tileShape),
            contentAlignment = Alignment.Center,
        ) {
            ModeGlyph(
                mode = mode,
                colors = colors,
                modifier = Modifier.size(17.dp),
            )
        }
        Text(
            text = stringResource(mode.title),
            color = titleColor,
            fontSize = 10.sp,
            lineHeight = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = stringResource(mode.summary),
            color = ax.secondary,
            fontSize = 8.5.sp,
            lineHeight = 10.sp,
            maxLines = 5,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ModeGlyph(mode: AudioSphereMode, colors: List<Color>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = size.minDimension / 24f
        val fullBrush = Brush.linearGradient(
            colors = colors,
            start = Offset.Zero,
            end = Offset(size.width, size.height),
        )
        val softBrush = Brush.linearGradient(
            colors = colors.map { it.copy(alpha = it.alpha * 0.24f) },
            start = Offset.Zero,
            end = Offset(size.width, size.height),
        )
        when (mode) {
            AudioSphereMode.SMART -> {
                drawArc(
                    color = colors.first().copy(alpha = 0.45f),
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(2.2f * s, 3.4f * s),
                    size = Size(19.6f * s, 19.6f * s),
                    style = Stroke(width = 1.4f * s, cap = StrokeCap.Round),
                )
                val star = Path().apply {
                    moveTo(11f * s, 2f * s)
                    cubicTo(11.9f * s, 6.5f * s, 13.5f * s, 8.1f * s, 18f * s, 9f * s)
                    cubicTo(13.5f * s, 9.9f * s, 11.9f * s, 11.5f * s, 11f * s, 16f * s)
                    cubicTo(10.1f * s, 11.5f * s, 8.5f * s, 9.9f * s, 4f * s, 9f * s)
                    cubicTo(8.5f * s, 8.1f * s, 10.1f * s, 6.5f * s, 11f * s, 2f * s)
                    close()
                }
                drawPath(star, fullBrush)
                val smallStar = Path().apply {
                    moveTo(18.4f * s, 13.4f * s)
                    cubicTo(18.8f * s, 16f * s, 19.6f * s, 16.8f * s, 22.2f * s, 17.2f * s)
                    cubicTo(19.6f * s, 17.6f * s, 18.8f * s, 18.4f * s, 18.4f * s, 21f * s)
                    cubicTo(18f * s, 18.4f * s, 17.2f * s, 17.6f * s, 14.6f * s, 17.2f * s)
                    cubicTo(17.2f * s, 16.8f * s, 18f * s, 16f * s, 18.4f * s, 13.4f * s)
                    close()
                }
                drawPath(smallStar, fullBrush)
                drawCircle(
                    color = colors.last(),
                    radius = 1.1f * s,
                    center = Offset(5.2f * s, 17.8f * s),
                )
            }
            AudioSphereMode.IMMERSIVE -> {
                drawCircle(
                    color = colors.first().copy(alpha = 0.16f),
                    radius = 5.2f * s,
                    center = Offset(12f * s, 12f * s),
                )
                drawCircle(
                    brush = fullBrush,
                    radius = 2.5f * s,
                    center = Offset(12f * s, 12f * s),
                )
                for (i in 0..2) {
                    val radius = (4.9f + i * 2.8f) * s
                    val alpha = 0.95f - i * 0.22f
                    val stroke = Stroke(width = 1.9f * s, cap = StrokeCap.Round)
                    val topLeft = Offset(12f * s - radius, 12f * s - radius)
                    val arcSize = Size(radius * 2f, radius * 2f)
                    drawArc(
                        color = colors.first().copy(alpha = alpha),
                        startAngle = 130f,
                        sweepAngle = 100f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke,
                    )
                    drawArc(
                        color = colors.last().copy(alpha = alpha),
                        startAngle = -50f,
                        sweepAngle = 100f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = stroke,
                    )
                }
                drawArc(
                    color = colors.last().copy(alpha = 0.55f),
                    startAngle = 250f,
                    sweepAngle = 40f,
                    useCenter = false,
                    topLeft = Offset(5.4f * s, 5.4f * s),
                    size = Size(13.2f * s, 13.2f * s),
                    style = Stroke(width = 1.3f * s, cap = StrokeCap.Round),
                )
                drawArc(
                    color = colors.first().copy(alpha = 0.55f),
                    startAngle = 70f,
                    sweepAngle = 40f,
                    useCenter = false,
                    topLeft = Offset(5.4f * s, 5.4f * s),
                    size = Size(13.2f * s, 13.2f * s),
                    style = Stroke(width = 1.3f * s, cap = StrokeCap.Round),
                )
            }
            AudioSphereMode.FIDELITY -> {
                drawRoundRect(
                    brush = softBrush,
                    topLeft = Offset(3.2f * s, 3.6f * s),
                    size = Size(17.6f * s, 16.8f * s),
                    cornerRadius = CornerRadius(4.2f * s, 4.2f * s),
                )
                drawRoundRect(
                    brush = fullBrush,
                    topLeft = Offset(3.2f * s, 3.6f * s),
                    size = Size(17.6f * s, 16.8f * s),
                    cornerRadius = CornerRadius(4.2f * s, 4.2f * s),
                    style = Stroke(width = 1.8f * s),
                )
                val bars = floatArrayOf(7.8f, 12f, 16.2f)
                val tops = floatArrayOf(8.2f, 6.4f, 8.8f)
                bars.forEachIndexed { i, xUnit ->
                    drawLine(
                        brush = fullBrush,
                        start = Offset(xUnit * s, tops[i] * s),
                        end = Offset(xUnit * s, 15.8f * s),
                        strokeWidth = 1.9f * s,
                        cap = StrokeCap.Round,
                    )
                }
            }
            AudioSphereMode.GAME -> {
                val pad = Path().apply {
                    moveTo(7.2f * s, 7.2f * s)
                    lineTo(16.8f * s, 7.2f * s)
                    cubicTo(19.1f * s, 7.2f * s, 20.6f * s, 8.7f * s, 21.1f * s, 11f * s)
                    lineTo(21.9f * s, 15.3f * s)
                    cubicTo(22.3f * s, 17.5f * s, 20.8f * s, 19.3f * s, 18.7f * s, 19.3f * s)
                    cubicTo(17.5f * s, 19.3f * s, 16.7f * s, 18.5f * s, 16.1f * s, 17.4f * s)
                    lineTo(15.4f * s, 16f * s)
                    lineTo(8.6f * s, 16f * s)
                    lineTo(7.9f * s, 17.4f * s)
                    cubicTo(7.3f * s, 18.5f * s, 6.5f * s, 19.3f * s, 5.3f * s, 19.3f * s)
                    cubicTo(3.2f * s, 19.3f * s, 1.7f * s, 17.5f * s, 2.1f * s, 15.3f * s)
                    lineTo(2.9f * s, 11f * s)
                    cubicTo(3.4f * s, 8.7f * s, 4.9f * s, 7.2f * s, 7.2f * s, 7.2f * s)
                    close()
                }
                drawPath(pad, softBrush)
                drawPath(
                    pad,
                    fullBrush,
                    style = Stroke(width = 1.8f * s, join = StrokeJoin.Round),
                )
                val dpad = Path().apply {
                    moveTo(6.9f * s, 10.3f * s)
                    lineTo(6.9f * s, 13.5f * s)
                    moveTo(5.3f * s, 11.9f * s)
                    lineTo(8.5f * s, 11.9f * s)
                }
                drawPath(
                    dpad,
                    fullBrush,
                    style = Stroke(
                        width = 1.65f * s,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
                drawCircle(
                    color = colors.first(),
                    radius = 1.05f * s,
                    center = Offset(16.1f * s, 11.1f * s),
                )
                drawCircle(
                    color = colors.last(),
                    radius = 1.05f * s,
                    center = Offset(18f * s, 12.9f * s),
                )
            }
            AudioSphereMode.CUSTOM -> {
                val ys = floatArrayOf(7.4f, 12f, 16.6f)
                val knobs = floatArrayOf(15.5f, 8.6f, 14.2f)
                ys.forEachIndexed { i, yUnit ->
                    val y = yUnit * s
                    val knobX = knobs[i] * s
                    drawLine(
                        color = colors[i % colors.size].copy(alpha = 0.30f),
                        start = Offset(4.6f * s, y),
                        end = Offset(19.4f * s, y),
                        strokeWidth = 2.1f * s,
                        cap = StrokeCap.Round,
                    )
                    drawLine(
                        brush = fullBrush,
                        start = Offset(4.6f * s, y),
                        end = Offset(knobX, y),
                        strokeWidth = 2.1f * s,
                        cap = StrokeCap.Round,
                    )
                    drawCircle(
                        color = colors[i % colors.size],
                        radius = 2.5f * s,
                        center = Offset(knobX, y),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.88f),
                        radius = 0.85f * s,
                        center = Offset(knobX, y),
                    )
                }
            }
        }
    }
}

// ============================================================================
// Sound profile chips
// ============================================================================
@Composable
private fun SceneChips(
    scene: AudioSphereScene,
    enabled: Boolean,
    onSelect: (AudioSphereScene) -> Unit,
) {
    val ax = LocalAudioSpherePalette.current
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val gap = 8.dp
        val chipWidth = ((maxWidth - gap * 3) / 4).coerceAtLeast(60.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            AudioSphereScene.entries.forEach { item ->
                val selected = item == scene
                val shape = CircleShape
                val background = if (selected) {
                    cyanGradient()
                } else {
                    Brush.verticalGradient(
                        listOf(ax.glassElevatedTop, ax.glassElevatedBottom),
                    )
                }
                val chipShadow = if (selected) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = shape,
                        clip = false,
                        ambientColor = ax.primary.copy(alpha = 0.55f),
                        spotColor = ax.primary.copy(alpha = 0.55f),
                    )
                } else {
                    Modifier.shadow(
                        elevation = 4.dp,
                        shape = shape,
                        clip = false,
                        ambientColor = ax.shadow.copy(alpha = 0.4f),
                        spotColor = ax.shadow.copy(alpha = 0.4f),
                    )
                }
                val chipBorder = if (selected) {
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.65f),
                            ax.primary.copy(alpha = 0.90f),
                            ax.accent.copy(alpha = 0.55f),
                        ),
                    )
                } else {
                    Brush.linearGradient(
                        listOf(
                            ax.glassPanelRim.copy(alpha = 0.40f),
                            ax.outline,
                            ax.accent.copy(alpha = 0.20f),
                        ),
                    )
                }
                Box(
                    modifier = Modifier
                        .width(chipWidth)
                        .height(38.dp)
                        .then(chipShadow)
                        .clip(shape)
                        .background(background)
                        .drawBehind {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(
                                            alpha = if (selected) 0.30f else 0.12f,
                                        ),
                                        Color.Transparent,
                                        Color.Black.copy(
                                            alpha = if (ax.isDark) 0.12f else 0.03f,
                                        ),
                                    ),
                                ),
                            )
                        }
                        .border(1.dp, chipBorder, shape)
                        .clickable(enabled = enabled) { onSelect(item) }
                        .alpha(if (enabled) 1f else 0.5f)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(item.title),
                        color = if (selected) Color.White else ax.text.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

// ============================================================================
// Equalizer panel
// ============================================================================
@Composable
private fun EqualizerPanel(
    state: AudioSphereState,
    enabled: Boolean,
    deviceLabel: String,
    view: EqView,
    onViewChange: (EqView) -> Unit,
    selectedBand: Int,
    onSelectBand: (Int) -> Unit,
    onBandChange: (Int, Int) -> Unit,
    onPreset: (AudioSpherePreset) -> Unit,
    onResetAll: () -> Unit,
    onExport: () -> Unit,
    onImport: () -> Unit,
    haptic: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ax = LocalAudioSpherePalette.current
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .glass(ax, shape)
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ax.glassElevated)
                        .border(1.dp, ax.outline, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = ax.primary,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Text(
                        text = stringResource(R.string.sound_effects_eq_title).uppercase(),
                        color = ax.text,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = deviceLabel,
                        color = ax.secondary,
                        fontSize = 11.sp,
                    )
                }
                ActionButton(
                    icon = Icons.Rounded.FileDownload,
                    description = stringResource(R.string.sound_effects_eq_export),
                    enabled = enabled,
                    onClick = { haptic(); onExport() },
                )
                ActionButton(
                    icon = Icons.Rounded.FileUpload,
                    description = stringResource(R.string.sound_effects_eq_import),
                    enabled = enabled,
                    onClick = { haptic(); onImport() },
                )
                ActionButton(
                    icon = Icons.Rounded.Refresh,
                    description = stringResource(R.string.sound_effects_eq_reset),
                    enabled = enabled,
                    onClick = { haptic(); onResetAll() },
                )
            }

            EqSegmentedControl(
                view = view,
                enabled = enabled,
                onChange = { next ->
                    if (next != view) {
                        haptic()
                        onViewChange(next)
                    }
                },
            )

            PresetChips(
                preset = state.preset,
                enabled = enabled,
                onSelect = { next ->
                    if (next != state.preset) {
                        haptic()
                        onPreset(next)
                    }
                },
            )
        }

        AnimatedContent(
            targetState = view,
            transitionSpec = {
                (fadeIn(tween(200)) togetherWith fadeOut(tween(140))).using(
                    SizeTransform(clip = false),
                )
            },
            label = "eq-view",
        ) { targetView ->
            if (targetView == EqView.CURVE) {
                CurveEditor(
                    gains = state.gains,
                    enabled = enabled,
                    selectedBand = selectedBand,
                    onSelectBand = onSelectBand,
                    onBandChange = onBandChange,
                    haptic = haptic,
                    modifier = Modifier.padding(horizontal = 14.dp),
                )
            } else {
                SliderBank(
                    gains = state.gains,
                    enabled = enabled,
                    selectedBand = selectedBand,
                    onSelectBand = onSelectBand,
                    onBandChange = onBandChange,
                    haptic = haptic,
                    modifier = Modifier.padding(horizontal = 10.dp),
                )
            }
        }

        BandTuner(
            gains = state.gains,
            enabled = enabled,
            selectedBand = selectedBand,
            onSelectBand = onSelectBand,
            onBandChange = onBandChange,
            onResetAll = onResetAll,
            haptic = haptic,
            modifier = Modifier.padding(horizontal = 14.dp),
        )
    }
}

@Composable
private fun ActionButton(
    icon: ImageVector,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val ax = LocalAudioSpherePalette.current
    Box(
        modifier = Modifier
            .size(36.dp)
            .glass(ax, CircleShape, elevated = true)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            modifier = Modifier.size(18.dp),
            tint = if (enabled) ax.primary else ax.secondary,
        )
    }
}

@Composable
private fun EqSegmentedControl(
    view: EqView,
    enabled: Boolean,
    onChange: (EqView) -> Unit,
) {
    val ax = LocalAudioSpherePalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .glass(ax, CircleShape, elevated = true)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SegmentedItem(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.sound_effects_eq_view_curve),
                icon = Icons.Rounded.SurroundSound,
                selected = view == EqView.CURVE,
                enabled = enabled,
                onClick = { onChange(EqView.CURVE) },
            )
            SegmentedItem(
                modifier = Modifier.weight(1f),
                label = stringResource(R.string.sound_effects_eq_view_sliders),
                icon = Icons.Rounded.Tune,
                selected = view == EqView.SLIDERS,
                enabled = enabled,
                onClick = { onChange(EqView.SLIDERS) },
            )
        }
    }
}

@Composable
private fun SegmentedItem(
    modifier: Modifier,
    label: String,
    icon: ImageVector,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val ax = LocalAudioSpherePalette.current
    val itemContent by animateColorAsState(
        targetValue = if (selected) Color.White else ax.text.copy(alpha = 0.86f),
        animationSpec = tween(200),
        label = "segment-content",
    )
    val itemIcon by animateColorAsState(
        targetValue = if (selected) Color.White else ax.secondary,
        animationSpec = tween(200),
        label = "segment-icon",
    )
    val background = if (selected) {
        Modifier
            .background(cyanGradient())
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.30f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.12f),
                        ),
                    ),
                )
            }
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.65f),
                        ax.primary.copy(alpha = 0.75f),
                        ax.accent.copy(alpha = 0.45f),
                    ),
                ),
                CircleShape,
            )
    } else {
        Modifier
    }
    val shadow = if (selected) {
        Modifier.shadow(
            elevation = 7.dp,
            shape = CircleShape,
            clip = false,
            ambientColor = ax.primary.copy(alpha = 0.55f),
            spotColor = ax.primary.copy(alpha = 0.55f),
        )
    } else {
        Modifier
    }
    Row(
        modifier = modifier
            .height(36.dp)
            .then(shadow)
            .clip(CircleShape)
            .then(background)
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = itemIcon,
        )
        Spacer(Modifier.width(7.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = itemContent,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun PresetChips(
    preset: AudioSpherePreset,
    enabled: Boolean,
    onSelect: (AudioSpherePreset) -> Unit,
) {
    val ax = LocalAudioSpherePalette.current
    val display = buildList {
        add(AudioSpherePreset.BASS)
        add(AudioSpherePreset.TREBLE)
        add(AudioSpherePreset.CUSTOM)
        AudioSpherePreset.entries.forEach { item ->
            if (item != AudioSpherePreset.BASS &&
                item != AudioSpherePreset.TREBLE &&
                item != AudioSpherePreset.CUSTOM
            ) {
                add(item)
            }
        }
    }
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val gap = 8.dp
        val chipWidth = ((maxWidth - gap * 2) / 3).coerceAtLeast(84.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(gap),
        ) {
            display.forEach { item ->
                val selected = item == preset
                val chipBackground = if (selected) {
                    cyanGradient()
                } else {
                    Brush.verticalGradient(
                        listOf(ax.glassElevatedTop, ax.glassElevatedBottom),
                    )
                }
                val chipShadow = if (selected) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = CircleShape,
                        clip = false,
                        ambientColor = ax.primary.copy(alpha = 0.55f),
                        spotColor = ax.primary.copy(alpha = 0.55f),
                    )
                } else {
                    Modifier.shadow(
                        elevation = 4.dp,
                        shape = CircleShape,
                        clip = false,
                        ambientColor = ax.shadow.copy(alpha = 0.4f),
                        spotColor = ax.shadow.copy(alpha = 0.4f),
                    )
                }
                val chipBorder = if (selected) {
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.65f),
                            ax.primary.copy(alpha = 0.90f),
                            ax.accent.copy(alpha = 0.55f),
                        ),
                    )
                } else {
                    Brush.linearGradient(
                        listOf(
                            ax.glassPanelRim.copy(alpha = 0.40f),
                            ax.outline,
                            ax.accent.copy(alpha = 0.20f),
                        ),
                    )
                }
                Box(
                    modifier = Modifier
                        .width(chipWidth)
                        .height(36.dp)
                        .then(chipShadow)
                        .clip(CircleShape)
                        .background(chipBackground)
                        .drawBehind {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(
                                            alpha = if (selected) 0.30f else 0.12f,
                                        ),
                                        Color.Transparent,
                                        Color.Black.copy(
                                            alpha = if (ax.isDark) 0.12f else 0.03f,
                                        ),
                                    ),
                                ),
                            )
                        }
                        .border(1.dp, chipBorder, CircleShape)
                        .clickable(enabled = enabled) { onSelect(item) }
                        .alpha(if (enabled) 1f else 0.5f)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(item.title),
                        fontSize = 11.sp,
                        color = if (selected) Color.White else ax.text.copy(alpha = 0.9f),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

// ============================================================================
// Interactive frequency curve
// ============================================================================
@Composable
private fun CurveEditor(
    gains: IntArray,
    enabled: Boolean,
    selectedBand: Int,
    onSelectBand: (Int) -> Unit,
    onBandChange: (Int, Int) -> Unit,
    haptic: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ax = LocalAudioSpherePalette.current
    val range = AudioSphereController.EQ_RANGE_DB
    val bandCount = gains.size
    val density = LocalDensity.current
    val padH = with(density) { 18.dp.toPx() }
    val padY = with(density) { 20.dp.toPx() }
    val hitRadius = with(density) { 34.dp.toPx() }

    val latestGains by rememberUpdatedState(gains)
    val latestOnChange by rememberUpdatedState(onBandChange)
    val latestOnSelect by rememberUpdatedState(onSelectBand)
    val latestHaptic by rememberUpdatedState(haptic)

    var draggedIndex by remember { mutableIntStateOf(-1) }
    var localGains by remember { mutableStateOf(gains.toList()) }
    val selected = selectedBand.coerceIn(0, (bandCount - 1).coerceAtLeast(0))
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .glass(ax, shape, elevated = true)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .pointerInput(enabled, bandCount) {
                    if (!enabled || bandCount < 2) return@pointerInput
                    detectDragGestures(
                        onDragStart = { offset ->
                            val plotW = (size.width - padH * 2f).coerceAtLeast(1f)
                            val plotH = (size.height - padY * 2f).coerceAtLeast(1f)
                            val centerY = padY + plotH / 2f
                            val halfH = plotH / 2f
                            val stepX = plotW / (bandCount - 1).toFloat()
                            val current = latestGains
                            localGains = current.toList()

                            var closest = -1
                            var best = hitRadius * hitRadius
                            for (index in 0 until bandCount) {
                                val x = padH + index * stepX
                                val normalized = (current.getOrElse(index) { 0 } / range.toFloat())
                                    .coerceIn(-1f, 1f)
                                val y = centerY - normalized * halfH
                                val dx = offset.x - x
                                val dy = offset.y - y
                                val dist = dx * dx + dy * dy
                                if (dist <= best) {
                                    best = dist
                                    closest = index
                                }
                            }
                            if (closest >= 0) {
                                draggedIndex = closest
                                latestOnSelect(closest)
                                latestHaptic()
                            }
                        },
                        onDrag = { change, _ ->
                            val index = draggedIndex
                            if (index >= 0 && index < bandCount) {
                                val plotH = (size.height - padY * 2f).coerceAtLeast(1f)
                                val centerY = padY + plotH / 2f
                                val halfH = plotH / 2f
                                val normalized = ((centerY - change.position.y) / halfH)
                                    .coerceIn(-1f, 1f)
                                val snapped = (normalized * range).roundToInt().coerceIn(-range, range)
                                if (localGains.getOrNull(index) != snapped) {
                                    localGains = localGains.toMutableList().also { it[index] = snapped }
                                    latestOnChange(index, snapped)
                                }
                                change.consume()
                            }
                        },
                        onDragEnd = { draggedIndex = -1 },
                        onDragCancel = { draggedIndex = -1 },
                    )
                },
        ) {
            val points = if (draggedIndex >= 0) localGains else gains.toList()
            val plotW = (size.width - padH * 2f).coerceAtLeast(1f)
            val plotH = (size.height - padY * 2f).coerceAtLeast(1f)
            val centerY = padY + plotH / 2f
            val halfH = plotH / 2f
            val stepX = plotW / (bandCount - 1).coerceAtLeast(1).toFloat()

            for (frac in listOf(-1f, -0.5f, 0.5f, 1f)) {
                val y = centerY - frac * halfH
                drawLine(
                    color = ax.secondary.copy(alpha = 0.07f),
                    start = Offset(padH, y),
                    end = Offset(padH + plotW, y),
                    strokeWidth = 1f,
                )
            }
            drawLine(
                color = ax.secondary.copy(alpha = 0.28f),
                start = Offset(padH, centerY),
                end = Offset(padH + plotW, centerY),
                strokeWidth = 1f,
            )
            for (index in 0 until bandCount) {
                val x = padH + index * stepX
                drawLine(
                    color = ax.secondary.copy(alpha = 0.06f),
                    start = Offset(x, padY),
                    end = Offset(x, padY + plotH),
                    strokeWidth = 1f,
                )
            }

            if (bandCount >= 2) {
                fun px(index: Int): Float = padH + index * stepX
                fun py(index: Int): Float {
                    val normalized = (points.getOrElse(index) { 0 } / range.toFloat())
                        .coerceIn(-1f, 1f)
                    return centerY - normalized * halfH
                }

                val curve = Path()
                curve.moveTo(px(0), py(0))
                for (index in 1 until bandCount) {
                    val prevX = px(index - 1)
                    val prevY = py(index - 1)
                    val curX = px(index)
                    val curY = py(index)
                    val handle = (curX - prevX) * 0.42f
                    curve.cubicTo(prevX + handle, prevY, curX - handle, curY, curX, curY)
                }

                val fill = Path().apply {
                    addPath(curve)
                    lineTo(px(bandCount - 1), padY + plotH)
                    lineTo(px(0), padY + plotH)
                    close()
                }
                drawPath(
                    path = fill,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            ax.primary.copy(alpha = 0.22f),
                            ax.accent.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                        startY = padY,
                        endY = padY + plotH,
                    ),
                )
                drawPath(
                    path = curve,
                    brush = Brush.horizontalGradient(listOf(ax.primary, ax.accent, ax.primary)),
                    style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )

                for (index in 0 until bandCount) {
                    val x = px(index)
                    val y = py(index)
                    val isSelected = index == selected || index == draggedIndex
                    if (isSelected) {
                        drawCircle(
                            color = ax.primary.copy(alpha = 0.20f),
                            radius = 13f,
                            center = Offset(x, y),
                        )
                        drawCircle(color = ax.background, radius = 6.5f, center = Offset(x, y))
                        drawCircle(
                            color = ax.primary,
                            radius = 5f,
                            center = Offset(x, y),
                            style = Stroke(width = 2f),
                        )
                        drawCircle(color = ax.primary, radius = 1.8f, center = Offset(x, y))
                    } else {
                        drawCircle(color = ax.background, radius = 4.5f, center = Offset(x, y))
                        drawCircle(
                            color = ax.secondary.copy(alpha = 0.9f),
                            radius = 2.6f,
                            center = Offset(x, y),
                        )
                    }
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp),
        ) {
            val step = if (bandCount > 1) {
                (maxWidth - 36.dp) / (bandCount - 1).toFloat()
            } else {
                0.dp
            }
            gains.indices.forEach { index ->
                Text(
                    text = BAND_LABELS.getOrElse(index) { "" },
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = if (index == selected) ax.primary else ax.secondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier
                        .offset(x = 18.dp + step * index.toFloat() - 14.dp)
                        .width(28.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(ax.background.copy(alpha = 0.35f))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${stringResource(R.string.sound_effects_eq_band, selected + 1)}: " +
                    "${BAND_LABELS.getOrElse(selected) { "" }} Hz",
                fontSize = 11.sp,
                color = ax.secondary,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = formatDb(gains.getOrElse(selected) { 0 }),
                fontSize = 12.sp,
                color = dBColor(gains.getOrElse(selected) { 0 }),
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

// ============================================================================
// Vertical slider bank
// ============================================================================
@Composable
private fun SliderBank(
    gains: IntArray,
    enabled: Boolean,
    selectedBand: Int,
    onSelectBand: (Int) -> Unit,
    onBandChange: (Int, Int) -> Unit,
    haptic: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ax = LocalAudioSpherePalette.current
    val range = AudioSphereController.EQ_RANGE_DB
    val latestOnChange by rememberUpdatedState(onBandChange)
    val latestOnSelect by rememberUpdatedState(onSelectBand)
    val latestHaptic by rememberUpdatedState(haptic)
    val selected = selectedBand.coerceIn(0, (gains.size - 1).coerceAtLeast(0))
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .glass(ax, shape, elevated = true)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.sound_effects_eq_sliders_hint),
            fontSize = 10.sp,
            color = ax.secondary,
            modifier = Modifier.padding(horizontal = 8.dp),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            gains.forEachIndexed { band, db ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = compactDb(db),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = dBColor(db),
                        maxLines = 1,
                        softWrap = false,
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .pointerInput(enabled, band) {
                                if (!enabled) return@pointerInput
                                detectTapGestures { offset ->
                                    val value = sliderValue(offset.y, size.height, range)
                                    latestOnSelect(band)
                                    latestHaptic()
                                    latestOnChange(band, value)
                                }
                            }
                            .pointerInput(enabled, band) {
                                if (!enabled) return@pointerInput
                                detectVerticalDragGestures(
                                    onDragStart = { offset ->
                                        val value = sliderValue(offset.y, size.height, range)
                                        latestOnSelect(band)
                                        latestHaptic()
                                        latestOnChange(band, value)
                                    },
                                    onVerticalDrag = { change, _ ->
                                        val value = sliderValue(
                                            change.position.y,
                                            size.height,
                                            range,
                                        )
                                        latestOnChange(band, value)
                                        change.consume()
                                    },
                                )
                            },
                    ) {
                        val cx = size.width / 2f
                        val trackW = 6.dp.toPx()
                        val radius = 7.dp.toPx()
                        val inset = radius + 4.dp.toPx()
                        val trackTop = inset
                        val trackBottom = size.height - inset
                        val trackH = (trackBottom - trackTop).coerceAtLeast(1f)
                        val centerY = (trackTop + trackBottom) / 2f
                        val normalized = (db.toFloat() / range.toFloat()).coerceIn(-1f, 1f)
                        val knobY = centerY - normalized * (trackH / 2f)
                        val isSelected = band == selected

                        val trackAlpha = if (isSelected) 0.38f else 0.22f
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    ax.accent.copy(alpha = trackAlpha),
                                    ax.primary.copy(alpha = trackAlpha),
                                ),
                                startY = trackTop,
                                endY = trackBottom,
                            ),
                            topLeft = Offset(cx - trackW / 2f, trackTop),
                            size = Size(trackW, trackH),
                            cornerRadius = CornerRadius(trackW / 2f, trackW / 2f),
                        )
                        drawLine(
                            color = ax.highlight,
                            start = Offset(cx - 6.dp.toPx(), centerY),
                            end = Offset(cx + 6.dp.toPx(), centerY),
                            strokeWidth = 1f,
                        )

                        val segmentTop = minOf(centerY, knobY)
                        val segmentBottom = maxOf(centerY, knobY)
                        if (segmentBottom - segmentTop > 0.5f) {
                            val segmentBrush = Brush.verticalGradient(
                                colors = if (isSelected) {
                                    listOf(ax.accent, ax.primary)
                                } else {
                                    listOf(
                                        ax.accent.copy(alpha = 0.55f),
                                        ax.primary.copy(alpha = 0.55f),
                                    )
                                },
                                startY = trackTop,
                                endY = trackBottom,
                            )
                            drawRoundRect(
                                brush = segmentBrush,
                                topLeft = Offset(cx - trackW / 2f, segmentTop),
                                size = Size(trackW, segmentBottom - segmentTop),
                                cornerRadius = CornerRadius(trackW / 2f, trackW / 2f),
                            )
                        }

                        if (isSelected) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        ax.primary.copy(alpha = 0.30f),
                                        ax.accent.copy(alpha = 0.14f),
                                        Color.Transparent,
                                    ),
                                    center = Offset(cx, knobY),
                                    radius = radius + 8.dp.toPx(),
                                ),
                                radius = radius + 8.dp.toPx(),
                                center = Offset(cx, knobY),
                            )
                        }
                        drawCircle(
                            color = ax.background,
                            radius = radius + 2.dp.toPx(),
                            center = Offset(cx, knobY),
                        )
                        val knobBrush = Brush.linearGradient(
                            colors = if (isSelected) {
                                listOf(ax.primary, ax.accent)
                            } else {
                                listOf(
                                    ax.primary.copy(alpha = 0.85f),
                                    ax.accent.copy(alpha = 0.65f),
                                )
                            },
                            start = Offset(cx - radius, knobY - radius),
                            end = Offset(cx + radius, knobY + radius),
                        )
                        drawCircle(
                            brush = knobBrush,
                            radius = radius,
                            center = Offset(cx, knobY),
                        )
                        // Glossy highlight gives the knob a raised 3D glass bead look.
                        drawCircle(
                            color = Color.White.copy(alpha = if (isSelected) 0.55f else 0.35f),
                            radius = radius * 0.28f,
                            center = Offset(cx - radius * 0.28f, knobY - radius * 0.30f),
                        )
                        drawCircle(
                            color = ax.background,
                            radius = radius * 0.32f,
                            center = Offset(cx, knobY),
                        )
                    }
                    Text(
                        text = BAND_LABELS.getOrElse(band) { "" },
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        color = if (band == selected) ax.primary else ax.secondary,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

// ============================================================================
// Band tuner
// ============================================================================
@Composable
private fun BandTuner(
    gains: IntArray,
    enabled: Boolean,
    selectedBand: Int,
    onSelectBand: (Int) -> Unit,
    onBandChange: (Int, Int) -> Unit,
    onResetAll: () -> Unit,
    haptic: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ax = LocalAudioSpherePalette.current
    val range = AudioSphereController.EQ_RANGE_DB
    val index = selectedBand.coerceIn(0, (gains.size - 1).coerceAtLeast(0))
    val db = gains.getOrElse(index) { 0 }
    val shape = RoundedCornerShape(16.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .glass(ax, shape, elevated = true)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = stringResource(R.string.sound_effects_eq_tuner),
                    fontSize = 13.sp,
                    color = ax.text,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(R.string.sound_effects_eq_tuner_desc),
                    fontSize = 10.sp,
                    color = ax.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                RoundIconButton(
                    icon = Icons.Rounded.ChevronLeft,
                    enabled = enabled && index > 0,
                    onClick = { haptic(); onSelectBand(index - 1) },
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    Text(
                        text = "${stringResource(R.string.sound_effects_eq_band, index + 1)}: " +
                            "${BAND_LABELS.getOrElse(index) { "" }} Hz",
                        fontSize = 9.sp,
                        color = ax.secondary,
                        maxLines = 1,
                    )
                    Text(
                        text = formatDb(db),
                        fontSize = 24.sp,
                        lineHeight = 26.sp,
                        color = dBColor(db),
                        fontWeight = FontWeight.Bold,
                    )
                }
                RoundIconButton(
                    icon = Icons.Rounded.ChevronRight,
                    enabled = enabled && index < gains.lastIndex,
                    onClick = { haptic(); onSelectBand(index + 1) },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                TunerButton(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.sound_effects_eq_decrement),
                    enabled = enabled && db > -range,
                    onClick = { haptic(); onBandChange(index, db - 1) },
                )
                TunerButton(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.sound_effects_eq_reset_band),
                    enabled = enabled && db != 0,
                    onClick = { haptic(); onBandChange(index, 0) },
                )
                TunerButton(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.sound_effects_eq_increment),
                    enabled = enabled && db < range,
                    onClick = { haptic(); onBandChange(index, db + 1) },
                )
            }
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .height(100.dp)
                .background(ax.outline.copy(alpha = 0.7f)),
        )

        ResetButton(
            enabled = enabled && gains.any { it != 0 },
            onClick = { haptic(); onResetAll() },
        )
    }
}

@Composable
private fun ResetButton(enabled: Boolean, onClick: () -> Unit) {
    val ax = LocalAudioSpherePalette.current
    val background = if (ax.isDark) {
        Brush.linearGradient(
            listOf(
                ax.primary.copy(alpha = 0.30f),
                ax.accent.copy(alpha = 0.18f),
            ),
        )
    } else {
        Brush.linearGradient(
            listOf(ax.primary.copy(alpha = 0.20f), ax.primary.copy(alpha = 0.08f)),
        )
    }
    Row(
        modifier = Modifier
            .width(84.dp)
            .height(36.dp)
            .shadow(
                elevation = if (enabled) 8.dp else 0.dp,
                shape = CircleShape,
                clip = false,
                ambientColor = ax.primary.copy(alpha = 0.50f),
                spotColor = ax.primary.copy(alpha = 0.50f),
            )
            .clip(CircleShape)
            .background(background)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.28f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.10f),
                        ),
                    ),
                )
            }
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (enabled) 0.55f else 0.20f),
                        ax.primary.copy(alpha = if (enabled) 0.80f else 0.30f),
                        ax.accent.copy(alpha = if (enabled) 0.55f else 0.20f),
                    ),
                ),
                CircleShape,
            )
            .clickable(enabled = enabled) { onClick() }
            .alpha(if (enabled) 1f else 0.45f)
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = null,
            modifier = Modifier.size(13.dp),
            tint = ax.primary,
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = stringResource(R.string.sound_effects_eq_reset),
            fontSize = 10.sp,
            color = ax.primary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
private fun RoundIconButton(
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val ax = LocalAudioSpherePalette.current
    Box(
        modifier = Modifier
            .size(34.dp)
            .then(
                if (enabled) Modifier.glass(ax, CircleShape, elevated = true) else Modifier
                    .clip(CircleShape)
                    .background(ax.glass)
                    .border(1.dp, ax.outline, CircleShape),
            )
            .clickable(enabled = enabled) { onClick() }
            .alpha(if (enabled) 1f else 0.4f),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = if (enabled) ax.primary else ax.secondary,
        )
    }
}

@Composable
private fun TunerButton(
    modifier: Modifier,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val ax = LocalAudioSpherePalette.current
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(shape)
            .background(
                if (enabled) {
                    Brush.verticalGradient(listOf(ax.glassElevatedTop, ax.glassElevatedBottom))
                } else {
                    Brush.verticalGradient(
                        listOf(
                            ax.glass.copy(alpha = 0.5f),
                            ax.glass.copy(alpha = 0.35f),
                        ),
                    )
                },
            )
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (enabled) 0.14f else 0.05f),
                            Color.Transparent,
                        ),
                    ),
                )
            }
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        ax.glassPanelRim.copy(alpha = if (enabled) 0.45f else 0.20f),
                        ax.outline,
                        ax.accent.copy(alpha = if (enabled) 0.25f else 0.10f),
                    ),
                ),
                shape,
            )
            .clickable(enabled = enabled) { onClick() }
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            lineHeight = 11.sp,
            color = if (enabled) ax.text else ax.secondary.copy(alpha = 0.55f),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

// ============================================================================
// Enhancements
// ============================================================================
@Composable
private fun EnhancementsCard(
    state: AudioSphereState,
    adjustable: Boolean,
    spatialAvailable: Boolean,
    onSpeakerBoost: (Boolean) -> Unit,
    onSpatial: (Boolean) -> Unit,
    onVolumeLeveler: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ax = LocalAudioSpherePalette.current
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .glass(ax, shape),
    ) {
        Text(
            text = stringResource(R.string.sound_effects_section_extra).uppercase(),
            color = ax.text.copy(alpha = 0.86f),
            fontSize = 10.sp,
            letterSpacing = 1.8.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 18.dp, top = 14.dp, bottom = 2.dp),
        )
        SwitchRow(
            title = stringResource(R.string.sound_effects_boost_title),
            summary = stringResource(R.string.sound_effects_boost_summary),
            iconRes = R.drawable.ic_sound_effects,
            checked = state.speakerBoost,
            enabled = adjustable,
            onCheckedChange = onSpeakerBoost,
        )
        RowDivider()
        if (spatialAvailable) {
            SwitchRow(
                title = stringResource(R.string.sound_effects_spatial_title),
                summary = stringResource(R.string.sound_effects_spatial_summary),
                iconRes = R.drawable.ic_sound_effects,
                checked = state.spatial,
                enabled = state.available,
                onCheckedChange = onSpatial,
            )
            RowDivider()
        }
        SwitchRow(
            title = stringResource(R.string.sound_effects_dolby_volume_title),
            summary = stringResource(R.string.sound_effects_dolby_volume_summary),
            iconRes = R.drawable.ic_sound_effects,
            checked = state.dolbyVolumeLeveler,
            enabled = adjustable,
            onCheckedChange = onVolumeLeveler,
        )
    }
}

@Composable
private fun RowDivider() {
    val ax = LocalAudioSpherePalette.current
    Box(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .height(1.dp)
            .background(ax.outline.copy(alpha = 0.6f)),
    )
}

@Composable
private fun SwitchRow(
    title: String,
    summary: String,
    iconRes: Int,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val ax = LocalAudioSpherePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .alpha(if (enabled) 1f else 0.5f)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ax.primary.copy(alpha = 0.22f),
                            ax.primary.copy(alpha = 0.06f),
                        ),
                    ),
                )
                .border(1.dp, ax.primary.copy(alpha = 0.35f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = ax.primary,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                color = ax.text,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = summary,
                fontSize = 10.sp,
                lineHeight = 13.sp,
                color = ax.secondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        AxSwitch(checked = checked, enabled = enabled)
    }
}

@Composable
private fun AxSwitch(
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: ((Boolean) -> Unit)? = null,
) {
    val ax = LocalAudioSpherePalette.current
    val trackStart by animateColorAsState(
        targetValue = when {
            checked && enabled -> ax.primary
            checked -> ax.primary.copy(alpha = 0.45f)
            else -> ax.outline
        },
        animationSpec = tween(180),
        label = "trackStart",
    )
    val trackEnd by animateColorAsState(
        targetValue = when {
            checked && enabled -> ax.accent
            checked -> ax.accent.copy(alpha = 0.45f)
            else -> ax.outline
        },
        animationSpec = tween(180),
        label = "trackEnd",
    )
    val thumb by animateColorAsState(
        targetValue = if (checked) ax.background else Color(0xFF8A97AB),
        animationSpec = tween(180),
        label = "thumb",
    )
    val thumbX by animateDpAsState(
        targetValue = if (checked) 23.dp else 3.dp,
        animationSpec = tween(180),
        label = "thumbX",
    )
    val clickModifier = if (onCheckedChange != null) {
        Modifier.clickable(enabled = enabled) { onCheckedChange(!checked) }
    } else {
        Modifier
    }
    Box(
        modifier = Modifier
            .width(46.dp)
            .height(26.dp)
            .clip(CircleShape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(trackStart, trackEnd),
                ),
            )
            .border(
                1.dp,
                Brush.horizontalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.45f),
                        if (checked && enabled) ax.accent.copy(alpha = 0.55f) else ax.outline.copy(alpha = 0.65f),
                    ),
                ),
                CircleShape,
            )
            .then(if (enabled) Modifier else Modifier.alpha(0.6f))
            .then(clickModifier),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = thumbX)
                .size(20.dp)
                .shadow(3.dp, CircleShape, clip = false, ambientColor = ax.shadow, spotColor = ax.shadow)
                .clip(CircleShape)
                .background(thumb)
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.55f),
                    CircleShape,
                ),
        )
    }
}

// ============================================================================
// Sound signature: an aura orb shaped by the EQ bands plus four trait meters.
// No looping animation, the visual only reacts when the profile changes.
// ============================================================================
private fun signatureGains(mode: AudioSphereMode, gains: IntArray): IntArray {
    val count = AudioSphereController.BANDS
    return when (mode) {
        AudioSphereMode.CUSTOM ->
            if (gains.size >= count) gains.copyOfRange(0, count) else IntArray(count)
        AudioSphereMode.IMMERSIVE -> intArrayOf(5, 4, 2, 0, -1, 0, 1, 3, 5, 4)
        AudioSphereMode.FIDELITY -> intArrayOf(0, 1, 1, 2, 2, 2, 1, 1, 1, 0)
        AudioSphereMode.GAME -> intArrayOf(5, 5, 3, 1, -1, 0, 2, 3, 4, 3)
        AudioSphereMode.SMART -> intArrayOf(3, 3, 2, 1, 0, 1, 2, 2, 2, 1)
    }
}

private fun traitPercent(gains: IntArray, from: Int, to: Int): Float {
    var sum = 0
    var count = 0
    for (i in from..to) {
        if (i < gains.size) {
            sum += gains[i]
            count++
        }
    }
    if (count == 0) return 0.5f
    val avg = sum.toFloat() / count
    return (0.5f + avg / (2f * AudioSphereController.EQ_RANGE_DB)).coerceIn(0.05f, 1f)
}

@Composable
private fun SignaturePanel(active: Boolean, mode: AudioSphereMode, gains: IntArray) {
    val ax = LocalAudioSpherePalette.current
    val sig = signatureGains(mode, gains)
    val bass = traitPercent(sig, 0, 2)
    val mids = traitPercent(sig, 3, 6)
    val treble = traitPercent(sig, 7, 9)
    val width = when (mode) {
        AudioSphereMode.IMMERSIVE -> 0.92f
        AudioSphereMode.GAME -> 0.74f
        AudioSphereMode.SMART -> 0.60f
        AudioSphereMode.FIDELITY -> 0.36f
        AudioSphereMode.CUSTOM -> 0.52f
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AuraOrb(
            modifier = Modifier.size(108.dp),
            active = active,
            gains = sig,
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Text(
                text = stringResource(R.string.sound_effects_signature_title).uppercase(),
                color = if (active) ax.primary else ax.secondary,
                fontSize = 10.sp,
                letterSpacing = 1.7.sp,
                fontWeight = FontWeight.Bold,
            )
            SignatureMeter(stringResource(R.string.sound_effects_signature_bass), bass, active)
            SignatureMeter(stringResource(R.string.sound_effects_signature_mids), mids, active)
            SignatureMeter(stringResource(R.string.sound_effects_signature_treble), treble, active)
            SignatureMeter(stringResource(R.string.sound_effects_signature_spatial), width, active)
        }
    }
}

@Composable
private fun SignatureMeter(label: String, target: Float, active: Boolean) {
    val ax = LocalAudioSpherePalette.current
    val animated by animateFloatAsState(
        targetValue = if (active) target else 0f,
        animationSpec = tween(450),
        label = "signature-meter",
    )
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                color = ax.secondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "${(animated * 100).roundToInt()}%",
                color = if (active) ax.text else ax.secondary.copy(alpha = 0.6f),
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape)
                .background(ax.outline.copy(alpha = 0.7f)),
        ) {
            if (animated > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animated.coerceIn(0.04f, 1f))
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(ax.primary, ax.accent))),
                )
            }
        }
    }
}

@Composable
private fun AuraOrb(modifier: Modifier = Modifier, active: Boolean, gains: IntArray) {
    val ax = LocalAudioSpherePalette.current
    val startColor = if (active) ax.primary else ax.secondary
    val endColor = if (active) ax.accent else ax.secondary.copy(alpha = 0.6f)

    Canvas(modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerR = size.minDimension * 0.46f

        if (active) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ax.primary.copy(alpha = 0.18f),
                        ax.accent.copy(alpha = 0.10f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = outerR * 1.25f,
                ),
                radius = outerR * 1.25f,
                center = center,
            )
        }

        // Spherical glass highlight inside the radar area.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (active) 0.20f else 0.08f),
                    ax.primary.copy(alpha = if (active) 0.12f else 0.04f),
                    Color.Transparent,
                ),
                center = Offset(center.x - outerR * 0.30f, center.y - outerR * 0.34f),
                radius = outerR * 1.15f,
            ),
            radius = outerR * 1.15f,
            center = center,
        )

        // Outer ring with glowing satellites, like the reference radar chart.
        drawCircle(
            color = if (active) ax.primary.copy(alpha = 0.30f) else ax.outline,
            radius = outerR,
            center = center,
            style = Stroke(width = 1.1.dp.toPx()),
        )
        // Top-left specular arc for a 3D glass rim.
        drawArc(
            color = Color.White.copy(alpha = if (active) 0.55f else 0.25f),
            startAngle = 198f,
            sweepAngle = 108f,
            useCenter = false,
            topLeft = Offset(center.x - outerR, center.y - outerR),
            size = Size(outerR * 2f, outerR * 2f),
            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round),
        )
        drawArc(
            color = ax.accent.copy(alpha = if (active) 0.45f else 0.15f),
            startAngle = 20f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(center.x - outerR, center.y - outerR),
            size = Size(outerR * 2f, outerR * 2f),
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
        )
        val dotCount = 12
        for (i in 0 until dotCount) {
            val angle = (-Math.PI / 2.0 + 2.0 * Math.PI * i / dotCount).toFloat()
            val dot = Offset(
                center.x + outerR * cos(angle),
                center.y + outerR * sin(angle),
            )
            val accentDot = i % 3 == 0
            drawCircle(
                color = when {
                    !active -> ax.outline
                    accentDot -> ax.accent.copy(alpha = 0.95f)
                    else -> ax.primary.copy(alpha = if (i % 2 == 0) 0.90f else 0.55f)
                },
                radius = (if (accentDot) 2.1.dp else 1.5.dp).toPx(),
                center = dot,
            )
        }

        val count = gains.size.coerceAtLeast(3)
        val baseR = size.minDimension * 0.25f
        val amp = size.minDimension * 0.12f
        val points = List(count) { index ->
            val angle = (-Math.PI / 2.0 + 2.0 * Math.PI * index / count).toFloat()
            val norm = (gains.getOrElse(index) { 0 } / AudioSphereController.EQ_RANGE_DB.toFloat())
                .coerceIn(-1f, 1f)
            val r = baseR + norm * amp
            Offset(center.x + r * cos(angle), center.y + r * sin(angle))
        }

        val path = Path()
        val firstMid = Offset(
            (points[count - 1].x + points[0].x) / 2f,
            (points[count - 1].y + points[0].y) / 2f,
        )
        path.moveTo(firstMid.x, firstMid.y)
        for (i in 0 until count) {
            val p = points[i]
            val next = points[(i + 1) % count]
            val mid = Offset((p.x + next.x) / 2f, (p.y + next.y) / 2f)
            path.quadraticBezierTo(p.x, p.y, mid.x, mid.y)
        }
        path.close()

        if (active) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ax.accent.copy(alpha = 0.22f),
                        ax.primary.copy(alpha = 0.10f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = baseR * 1.5f,
                ),
                radius = baseR * 1.5f,
                center = center,
            )
        }
        drawPath(
            path = path,
            brush = Brush.radialGradient(
                colors = listOf(
                    startColor.copy(alpha = if (active) 0.40f else 0.12f),
                    endColor.copy(alpha = if (active) 0.30f else 0.08f),
                    endColor.copy(alpha = if (active) 0.14f else 0.04f),
                ),
                center = Offset(center.x - baseR * 0.25f, center.y - baseR * 0.3f),
                radius = baseR * 1.7f,
            ),
        )
        drawPath(
            path = path,
            brush = Brush.linearGradient(
                colors = listOf(startColor, endColor),
                start = Offset(center.x - baseR, center.y - baseR),
                end = Offset(center.x + baseR, center.y + baseR),
            ),
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
        points.forEach { p ->
            drawCircle(color = ax.surface, radius = 3.0.dp.toPx(), center = p)
            drawCircle(
                color = if (active) ax.primary else ax.secondary.copy(alpha = 0.7f),
                radius = 1.6.dp.toPx(),
                center = p,
            )
        }
        drawCircle(
            color = startColor.copy(alpha = if (active) 0.9f else 0.4f),
            radius = 2.4.dp.toPx(),
            center = center,
        )
    }
}

// ============================================================================
// Preset export/import (Storage Access Framework)
// ============================================================================
private fun encodePreset(gains: IntArray): String {
    val root = JSONObject()
    root.put("app", "AudioSphere")
    root.put("version", 1)
    root.put("bands", gains.size)
    val array = JSONArray()
    gains.forEach { array.put(it) }
    root.put("gains", array)
    return root.toString(2)
}

private fun decodePreset(text: String): IntArray? {
    return try {
        val root = JSONObject(text)
        val array = root.optJSONArray("gains") ?: return null
        if (array.length() != AudioSphereController.BANDS) return null
        val gains = IntArray(AudioSphereController.BANDS)
        for (index in gains.indices) {
            val raw = array.opt(index)
            if (raw !is Number) return null
            gains[index] = raw.toInt()
                .coerceIn(-AudioSphereController.EQ_RANGE_DB, AudioSphereController.EQ_RANGE_DB)
        }
        gains
    } catch (_: Exception) {
        null
    }
}

private fun writePreset(context: Context, uri: Uri, json: String): Boolean {
    return try {
        context.contentResolver.openOutputStream(uri, "wt")?.use { stream ->
            stream.write(json.toByteArray(Charsets.UTF_8))
        } != null
    } catch (_: Exception) {
        false
    }
}

private fun readPreset(context: Context, uri: Uri): IntArray? {
    return try {
        val text = context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.bufferedReader(Charsets.UTF_8).readText()
        }
        if (text.isNullOrBlank()) null else decodePreset(text)
    } catch (_: Exception) {
        null
    }
}
