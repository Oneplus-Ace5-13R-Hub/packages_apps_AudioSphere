/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lineageos.audiosphere.audio

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.hardware.display.DisplayManager
import android.media.AudioAttributes
import android.media.AudioDeviceAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.media.Spatializer
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Display
import android.view.Surface
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.lineageos.audiosphere.R
import org.lineageos.audiosphere.audio.DolbyEffect

enum class AudioSphereMode(val category: Int, val title: Int, val summary: Int) {
    SMART(0, R.string.sound_effects_mode_smart, R.string.sound_effects_mode_smart_summary),
    IMMERSIVE(4, R.string.sound_effects_mode_immersive, R.string.sound_effects_mode_immersive_summary),
    FIDELITY(5, R.string.sound_effects_mode_fidelity, R.string.sound_effects_mode_fidelity_summary),
    GAME(3, R.string.sound_effects_mode_game, R.string.sound_effects_mode_game_summary),
    CUSTOM(6, R.string.sound_effects_mode_custom, R.string.sound_effects_mode_custom_summary);

    companion object {
        fun of(category: Int) = entries.firstOrNull { it.category == category } ?: SMART
    }
}

enum class AudioSphereScene(val id: Int, val title: Int) {
    AUTO(-1, R.string.sound_effects_scene_auto),
    STANDARD(AudioSphereApps.PROFILE_COMMON, R.string.sound_effects_scene_standard),
    VIDEO(AudioSphereApps.PROFILE_MOVIE, R.string.sound_effects_scene_video),
    MUSIC(AudioSphereApps.PROFILE_MUSIC, R.string.sound_effects_scene_music),
    GAMING(AudioSphereApps.PROFILE_GAME1, R.string.sound_effects_scene_gaming),
    VOICE(AudioSphereApps.PROFILE_VOICE, R.string.sound_effects_scene_voice),
    SHORT_VIDEO(AudioSphereApps.PROFILE_SHORT_VIDEO, R.string.sound_effects_scene_short_video);

    companion object {
        fun of(id: Int) = entries.firstOrNull { it.id == id } ?: AUTO
    }
}

enum class AudioSpherePreset(val type: Int, val title: Int, val gains: IntArray) {
    POP(1, R.string.sound_effects_preset_pop, intArrayOf(3, 4, 2, 0, 1, 1, 1, 0, 0, -1)),
    ROCK(2, R.string.sound_effects_preset_rock, intArrayOf(4, 5, 3, -1, 0, 2, 2, 1, 0, -1)),
    ELECTRONIC(3, R.string.sound_effects_preset_electronic, intArrayOf(5, 5, 4, 1, 0, 1, 1, 1, 0, -1)),
    CLASSICAL(4, R.string.sound_effects_preset_classical, intArrayOf(1, 1, 0, -1, 0, 1, 1, 1, 0, 0)),
    VOCAL(5, R.string.sound_effects_preset_vocal, intArrayOf(-2, -1, 0, 2, 3, 3, 2, 1, 0, -1)),
    BASS(6, R.string.sound_effects_preset_bass, intArrayOf(10, 9, 7, 4, 1, 0, -1, -2, -2, -2)),
    TREBLE(7, R.string.sound_effects_preset_treble, intArrayOf(0, 0, 0, 0, 1, 1, 2, 2, 2, 1)),
    CUSTOM(0, R.string.sound_effects_preset_custom, IntArray(10));

    companion object {
        fun of(type: Int) = entries.firstOrNull { it.type == type } ?: CUSTOM
    }
}

data class AudioSphereState(
    val available: Boolean,
    val enabled: Boolean,
    val mode: AudioSphereMode,
    val headphones: Boolean,
    val bluetooth: Boolean,
    val preset: AudioSpherePreset,
    val gains: IntArray,
    val profile: Int,
    val app: String?,
    val blockedBy: String?,
    val scene: AudioSphereScene,
    val speakerBoost: Boolean,
    val spatial: Boolean,
    val dolbyVolumeLeveler: Boolean,
)

class AudioSphereController private constructor(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("audiosphere", Context.MODE_PRIVATE)
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val displayManager = context.getSystemService(DisplayManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private val apps by lazy { AudioSphereApps.load(context) }
    private val speaker = AudioDeviceAttributes(
        AudioDeviceAttributes.ROLE_OUTPUT,
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER,
        "",
    )

    val available: Boolean = AudioSphereEffect.isAvailable()

    private var effect: AudioSphereEffect? = null
    private var dolbyEffect: DolbyEffect? = null
    private var started = false
    private var playing: List<String> = emptyList()
    private var pending: List<String> = emptyList()
    private var hint = AudioSphereApps.PROFILE_COMMON
    private var pendingHint = AudioSphereApps.PROFILE_COMMON
    private var players = 0
    private var rotation = Surface.ROTATION_0
    private var rotationSent = -1
    private var reverseSent = false
    private var btType = -1
    private var btTypeSent = -1
    private var outputType = AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
    private val spatialSent = HashMap<Int, Int>()

    init {
        migrateLegacyPrefs()
    }

    private val _state = MutableStateFlow(
        AudioSphereState(
            available = available,
            enabled = prefs.getBoolean(KEY_ENABLED, true),
            mode = AudioSphereMode.of(prefs.getInt(KEY_MODE, AudioSphereMode.CUSTOM.category)),
            headphones = false,
            bluetooth = false,
            preset = preset(),
            gains = gains(),
            profile = AudioSphereApps.PROFILE_COMMON,
            app = null,
            blockedBy = null,
            scene = AudioSphereScene.of(prefs.getInt(KEY_SCENE, AudioSphereScene.AUTO.id)),
            speakerBoost = prefs.getBoolean(KEY_BOOST, false),
            spatial = isSpeakerSpatialEnabled(),
            dolbyVolumeLeveler = prefs.getBoolean(KEY_DOLBY_VOLUME_LEVELER, false),
        )
    )
    val state: StateFlow<AudioSphereState> = _state.asStateFlow()

    fun start() {
        if (started || !available) return
        started = true
        rotation = currentRotation()
        updateOutput(null)
        recreate()
        audioManager.registerAudioPlaybackCallback(playbackCallback, handler)
        audioManager.addOnDevicesForAttributesChangedListener(MEDIA, context.mainExecutor, devicesListener)
        audioManager.setAudioServerStateCallback(context.mainExecutor, serverCallback)
        displayManager.registerDisplayListener(displayListener, handler)
        context.registerReceiver(
            volumeReceiver,
            IntentFilter(AudioManager.VOLUME_CHANGED_ACTION),
            Context.RECEIVER_NOT_EXPORTED,
        )
        onPlayback(audioManager.activePlaybackConfigurations, now = true)
        detect(userTriggered = true)
    }

    fun refresh() {
        if (!started) return
        updateOutput(null)
        _state.value = _state.value.copy(spatial = isSpeakerSpatialEnabled())
        push()
    }

    fun setEnabled(enabled: Boolean) {
        // Speaker spatial audio is part of AudioSphere, so switching the master
        // toggle in either direction leaves it off and the system in control.
        if (_state.value.spatial && !_state.value.headphones) {
            applySpatial(false)
        }
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
        _state.value = _state.value.copy(enabled = enabled, spatial = isSpeakerSpatialEnabled())
        push()
    }

    fun setMode(mode: AudioSphereMode) {
        prefs.edit().putInt(KEY_MODE, mode.category).apply()
        _state.value = _state.value.copy(mode = mode)
        detect(userTriggered = true)
    }

    fun setScene(scene: AudioSphereScene) {
        prefs.edit().putInt(KEY_SCENE, scene.id).apply()
        _state.value = _state.value.copy(scene = scene)
        detect(userTriggered = true)
    }

    fun setSpeakerBoost(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BOOST, enabled).apply()
        _state.value = _state.value.copy(speakerBoost = enabled)
        push()
    }

    fun setDolbyVolumeLeveler(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DOLBY_VOLUME_LEVELER, enabled).apply()
        _state.value = _state.value.copy(dolbyVolumeLeveler = enabled)
        if (dolbyEffect == null) {
            dolbyEffect = DolbyEffect(PRIORITY)
        }
        push()
    }

    fun setPreset(preset: AudioSpherePreset) {
        val s = _state.value
        prefs.edit()
            .putInt(KEY_PRESET, preset.type)
            .putInt(KEY_MODE, AudioSphereMode.CUSTOM.category)
            .apply()
        _state.value = s.copy(
            preset = preset,
            gains = gains(),
            mode = AudioSphereMode.CUSTOM,
        )
        detect(userTriggered = true)
    }

    fun setBand(band: Int, db: Int) {
        val s = _state.value
        val value = db.coerceIn(-EQ_RANGE_DB, EQ_RANGE_DB)
        if (s.preset == AudioSpherePreset.CUSTOM &&
            s.mode == AudioSphereMode.CUSTOM &&
            s.gains[band] == value
        ) return
        val gains = s.gains.copyOf().also { it[band] = value }
        saveCustom(gains)
        _state.value = s.copy(
            preset = AudioSpherePreset.CUSTOM,
            gains = gains,
            mode = AudioSphereMode.CUSTOM,
        )
        detect(userTriggered = true)
    }

    fun resetCustom() {
        val s = _state.value
        val gains = IntArray(BANDS)
        saveCustom(gains)
        _state.value = s.copy(
            preset = AudioSpherePreset.CUSTOM,
            gains = gains,
            mode = AudioSphereMode.CUSTOM,
        )
        detect(userTriggered = true)
    }

    fun isSpeakerSpatialAvailable(): Boolean = try {
        audioManager.spatializer.isAvailableForDevice(speaker)
    } catch (e: RuntimeException) {
        false
    }

    fun isSpeakerSpatialEnabled(): Boolean = try {
        audioManager.spatializer.compatibleAudioDevices.contains(speaker)
    } catch (e: RuntimeException) {
        false
    }

    fun setSpeakerSpatialEnabled(enabled: Boolean) {
        if (enabled && !_state.value.enabled) return
        applySpatial(enabled)
        _state.value = _state.value.copy(spatial = isSpeakerSpatialEnabled())
        push()
    }

    private fun applySpatial(enabled: Boolean) {
        val spatializer = audioManager.spatializer
        try {
            if (enabled) {
                spatializer.addCompatibleAudioDevice(speaker)
            } else {
                spatializer.removeCompatibleAudioDevice(speaker)
            }
        } catch (e: RuntimeException) {
            Log.w(TAG, "Failed to switch spatial audio on the speaker", e)
        }
    }

    private fun migrateLegacyPrefs() {
        if (prefs.contains(KEY_PRESET) || prefs.contains(KEY_EQ)) return
        val presetType = when {
            prefs.contains(LEGACY_KEY_PRESET_SPK) ->
                prefs.getInt(LEGACY_KEY_PRESET_SPK, AudioSpherePreset.CUSTOM.type)
            prefs.contains(LEGACY_KEY_PRESET_HP) ->
                prefs.getInt(LEGACY_KEY_PRESET_HP, AudioSpherePreset.CUSTOM.type)
            else -> null
        }
        val eq = prefs.getString(LEGACY_KEY_EQ_SPK, null)
            ?: prefs.getString(LEGACY_KEY_EQ_HP, null)
        if (presetType == null && eq == null) return
        val editor = prefs.edit()
        if (presetType != null) editor.putInt(KEY_PRESET, presetType)
        if (eq != null) editor.putString(KEY_EQ, eq)
        editor.apply()
    }

    private fun preset() =
        AudioSpherePreset.of(prefs.getInt(KEY_PRESET, AudioSpherePreset.CUSTOM.type))

    private fun custom(): IntArray =
        prefs.getString(KEY_EQ, null)
            ?.split(',')
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.takeIf { it.size == BANDS }
            ?.toIntArray()
            ?: IntArray(BANDS)

    private fun gains(): IntArray {
        val preset = preset()
        return if (preset == AudioSpherePreset.CUSTOM) custom() else preset.gains.copyOf()
    }

    private fun saveCustom(gains: IntArray) {
        prefs.edit()
            .putString(KEY_EQ, gains.joinToString(","))
            .putInt(KEY_PRESET, AudioSpherePreset.CUSTOM.type)
            .putInt(KEY_MODE, AudioSphereMode.CUSTOM.category)
            .apply()
    }

    private fun recreate() {
        effect?.release()
        effect = null
        dolbyEffect?.release()
        dolbyEffect = null
        reverseSent = false
        rotationSent = -1
        btTypeSent = -1
        effect = try {
            AudioSphereEffect(PRIORITY)
        } catch (e: RuntimeException) {
            Log.e(TAG, "Failed to create AudioSphere", e)
            handler.postDelayed({
                if (effect == null) {
                    recreate()
                    push()
                }
            }, RETRY_MS)
            null
        }
        if (effect != null) sendVolumeCurve()
    }

    private fun effect(): AudioSphereEffect? {
        effect?.let { if (hasControl(it)) return it }
        recreate()
        return effect?.takeIf { hasControl(it) }
    }

    private fun hasControl(effect: AudioSphereEffect) = try {
        effect.hasControl()
    } catch (e: IllegalStateException) {
        false
    }

    private fun volumeIndex(): Int {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val index = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        if (max <= 0) return 0
        if (max > 100) return index / 10
        return (index * CURVE_STEPS / max.toFloat()).roundToInt().coerceIn(0, CURVE_STEPS)
    }

    private fun sendVolumeCurve() {
        val e = effect ?: return
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (max <= 0) return
        val type = outputType
        try {
            val index = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            val db = audioManager.getStreamVolumeDb(AudioManager.STREAM_MUSIC, index, type)
            if (db.isFinite()) e.setAttenuateDb(db)
            e.setAllAttenuateDb(*FloatArray(CURVE_STEPS) { step ->
                val stepIndex = ((step + 1) * max / CURVE_STEPS.toFloat()).roundToInt().coerceIn(1, max)
                audioManager.getStreamVolumeDb(AudioManager.STREAM_MUSIC, stepIndex, type)
            })
        } catch (ex: RuntimeException) {
            Log.w(TAG, "Failed to send the volume curve", ex)
        }
    }

    private fun q22(gains: IntArray) = IntArray(gains.size) { gains[it] * Q22 }

    private fun internalProfile(profile: Int) = when (profile) {
        AudioSphereApps.PROFILE_MOVIE -> 2
        AudioSphereApps.PROFILE_MUSIC -> 1
        AudioSphereApps.PROFILE_GAME1 -> 3
        AudioSphereApps.PROFILE_GAME2 -> 4
        AudioSphereApps.PROFILE_VOICE -> 5
        AudioSphereApps.PROFILE_SHORT_VIDEO -> 7
        AudioSphereApps.PROFILE_MOVIE_PORTRAIT -> 8
        else -> 6
    }

    private fun detect(userTriggered: Boolean) {
        val s = _state.value
        val list = playing
        if (list.isEmpty() && !userTriggered) {
            if (s.blockedBy != null) {
                _state.value = s.copy(blockedBy = null)
                push()
            }
            return
        }
        var (profile, app) = if (s.scene != AudioSphereScene.AUTO) {
            lockedScene(s.scene, list, s.headphones)
        } else when (s.mode) {
            AudioSphereMode.SMART -> smart(list)
            AudioSphereMode.IMMERSIVE -> apps.immersive(list, s.headphones, isLandscape())
            AudioSphereMode.FIDELITY -> AudioSphereApps.PROFILE_MUSIC to null
            AudioSphereMode.GAME -> apps.game(list)
            AudioSphereMode.CUSTOM -> AudioSphereApps.PROFILE_COMMON to null
        }
        if (!userTriggered && list.size > 1 && s.scene == AudioSphereScene.AUTO && s.mode == AudioSphereMode.SMART) {
            profile = s.profile
            app = s.app
        }
        _state.value = s.copy(profile = profile, app = app, blockedBy = apps.blocking(list))
        push()
    }

    private fun lockedScene(
        scene: AudioSphereScene,
        list: List<String>,
        headphones: Boolean,
    ): Pair<Int, String?> = when (scene) {
        AudioSphereScene.AUTO -> AudioSphereApps.PROFILE_COMMON to null
        AudioSphereScene.STANDARD -> AudioSphereApps.PROFILE_COMMON to null
        AudioSphereScene.VIDEO -> {
            val profile = if (headphones || isLandscape()) {
                AudioSphereApps.PROFILE_MOVIE
            } else {
                AudioSphereApps.PROFILE_MOVIE_PORTRAIT
            }
            profile to null
        }
        AudioSphereScene.MUSIC -> AudioSphereApps.PROFILE_MUSIC to null
        AudioSphereScene.GAMING -> apps.game(list)
        AudioSphereScene.VOICE -> AudioSphereApps.PROFILE_VOICE to null
        AudioSphereScene.SHORT_VIDEO -> AudioSphereApps.PROFILE_SHORT_VIDEO to null
    }

    private fun smart(list: List<String>): Pair<Int, String?> {
        val (profile, app) = apps.smart(list)
        return if (profile == AudioSphereApps.PROFILE_COMMON) hint to app else profile to app
    }

    private fun hintFor(configs: List<AudioPlaybackConfiguration>): Int {
        val profiles = configs.map {
            val a = it.audioAttributes
            when {
                a.contentType == AudioAttributes.CONTENT_TYPE_MUSIC -> AudioSphereApps.PROFILE_MUSIC
                a.contentType == AudioAttributes.CONTENT_TYPE_SPEECH -> AudioSphereApps.PROFILE_VOICE
                a.contentType == AudioAttributes.CONTENT_TYPE_MOVIE -> AudioSphereApps.PROFILE_MOVIE
                a.usage == AudioAttributes.USAGE_GAME -> AudioSphereApps.PROFILE_GAME1
                else -> AudioSphereApps.PROFILE_COMMON
            }
        }
        return HINT_ORDER.firstOrNull { it in profiles } ?: AudioSphereApps.PROFILE_COMMON
    }

    private fun isActive(s: AudioSphereState): Boolean {
        val spatialBlocks = s.spatial && !s.headphones
        return s.enabled && !spatialBlocks && s.blockedBy == null
    }

    private fun push() {
        val s = _state.value
        val on = isActive(s)
        val e = effect()
        if (e == null) {
            try {
                dolbyEffect?.setVolumeLeveler(false, 0)
            } catch (_: RuntimeException) {
            }
            return
        }
        try {
            e.setEnabled(on)
            e.setSoundXEnhance(on && s.speakerBoost)
            if (dolbyEffect == null && s.dolbyVolumeLeveler) {
                dolbyEffect = DolbyEffect(PRIORITY)
            }
            // Map AudioSphere profile to Dolby profile
            val dolbyProfile = when (s.profile) {
                AudioSphereApps.PROFILE_MUSIC -> DolbyEffect.PROFILE_MUSIC_CONST
                AudioSphereApps.PROFILE_MOVIE -> DolbyEffect.PROFILE_MOVIE_CONST
                AudioSphereApps.PROFILE_MOVIE_PORTRAIT -> DolbyEffect.PROFILE_MOVIE_CONST
                AudioSphereApps.PROFILE_GAME1 -> DolbyEffect.PROFILE_GAME1_CONST
                AudioSphereApps.PROFILE_GAME2 -> DolbyEffect.PROFILE_GAME2_CONST
                AudioSphereApps.PROFILE_VOICE -> DolbyEffect.PROFILE_VOICE_CONST
                AudioSphereApps.PROFILE_SHORT_VIDEO -> DolbyEffect.PROFILE_GAME2_CONST
                else -> DolbyEffect.PROFILE_COMMON_CONST
            }
            dolbyEffect?.setVolumeLeveler(on && s.dolbyVolumeLeveler, dolbyProfile)
            if (on) {
                e.setVolumeIndex(volumeIndex())
                e.setProfile(internalProfile(s.profile))
                sendEq(e, s)
            } else {
                e.setEqEnabled(false)
            }
            sendRotation(e)
            sendBtType(e)
        } catch (ex: RuntimeException) {
            Log.w(TAG, "Failed to apply AudioSphere", ex)
        }
        pushSpatializer()
    }

    private fun pushEq() {
        val s = _state.value
        if (s.mode != AudioSphereMode.CUSTOM || !isActive(s)) return
        val e = effect() ?: return
        try {
            sendEq(e, s)
        } catch (ex: RuntimeException) {
            Log.w(TAG, "Failed to send the equalizer", ex)
        }
    }

    private fun sendEq(e: AudioSphereEffect, s: AudioSphereState) {
        if (s.mode == AudioSphereMode.CUSTOM) {
            e.setEqGains(volumeIndex(), q22(s.gains))
            e.setEqEnabled(true)
        } else {
            e.setEqEnabled(false)
        }
    }

    private fun sendRotation(e: AudioSphereEffect) {
        if (!reverseSent) {
            e.setReverseChannel(true)
            reverseSent = true
        }
        if (rotation != rotationSent) {
            e.setRotation(rotation)
            rotationSent = rotation
        }
    }

    private fun sendBtType(e: AudioSphereEffect) {
        if (btType < 0 || btType == btTypeSent) return
        e.setBtType(btType)
        btTypeSent = btType
    }

    private fun pushSpatializer() {
        val spatializer = audioManager.spatializer
        if (!_state.value.enabled || !spatializer.isAvailable || !spatializer.isEnabled) {
            spatialSent.clear()
            return
        }
        val profile = smart(playing).first.let {
            if (it == AudioSphereApps.PROFILE_SHORT_VIDEO) AudioSphereApps.PROFILE_GAME2 else it
        }
        putSpatial(spatializer, KEY_PROFILE, profile.coerceIn(0, 5))
        putSpatial(spatializer, KEY_VOLUME_INDEX, volumeIndex())
        putSpatial(spatializer, KEY_ROTATION, rotation)
        putSpatial(spatializer, KEY_REVERSE_CHANNEL, 1)
        if (btType >= 0) putSpatial(spatializer, KEY_BT_TYPE, btType)
    }

    private fun putSpatial(spatializer: Spatializer, key: Int, value: Int) {
        if (spatialSent[key] == value) return
        try {
            spatializer.setEffectParameter(
                key,
                ByteBuffer.allocate(4).order(ByteOrder.LITTLE_ENDIAN).putInt(value).array(),
            )
            spatialSent[key] = value
        } catch (e: RuntimeException) {
            Log.w(TAG, "Failed to send $key to the spatializer", e)
        }
    }

    private fun updateOutput(devices: List<AudioDeviceAttributes>?) {
        val list = devices ?: try {
            audioManager.getDevicesForAttributes(MEDIA)
        } catch (e: RuntimeException) {
            emptyList()
        }
        val device = list.firstOrNull()
        val type = device?.type ?: AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
        val bluetooth = type in BLUETOOTH_TYPES
        val headphones = type in HEADPHONE_TYPES
        val typeChanged = type != outputType
        outputType = type
        btType = when {
            !bluetooth -> -1
            device?.name?.contains(BUDS_PRO) == true -> 0
            else -> 1
        }
        val s = _state.value
        if (headphones != s.headphones || bluetooth != s.bluetooth) {
            _state.value = s.copy(
                headphones = headphones,
                bluetooth = bluetooth,
            )
        }
        if (typeChanged && effect != null) sendVolumeCurve()
    }

    private fun packagesFor(config: AudioPlaybackConfiguration): List<String> {
        val uid = config.clientUid
        if (uid < 0) return emptyList()
        val packages = context.packageManager.getPackagesForUid(uid) ?: return emptyList()
        if (packages.size == 1) return listOf(packages[0])
        val pid = config.clientPid
        val process = context.getSystemService(ActivityManager::class.java)
            ?.runningAppProcesses
            ?.firstOrNull { it.pid == pid }
            ?.processName
        return listOfNotNull(process)
    }

    private fun onPlayback(configs: List<AudioPlaybackConfiguration>, now: Boolean) {
        val active = configs.filter {
            val a = it.audioAttributes
            it.isActive && a.volumeControlStream == AudioManager.STREAM_MUSIC &&
                (a.usage == AudioAttributes.USAGE_UNKNOWN ||
                    a.usage == AudioAttributes.USAGE_MEDIA ||
                    a.usage == AudioAttributes.USAGE_GAME)
        }
        val list = active.flatMap { packagesFor(it) }.distinct().filterNot { apps.isFast(it) }
        val newHint = hintFor(active)
        val dropped = active.size < players
        players = active.size
        if (list == pending && newHint == pendingHint) return
        pending = list
        pendingHint = newHint
        handler.removeCallbacks(detectRunnable)
        if (now) {
            playing = list
            hint = newHint
        } else {
            handler.postDelayed(detectRunnable, if (dropped) DROP_DELAY_MS else 0L)
        }
    }

    private val detectRunnable = Runnable {
        if (pending != playing || pendingHint != hint) {
            playing = pending
            hint = pendingHint
            detect(userTriggered = false)
        }
    }

    private fun currentRotation() =
        displayManager.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0

    private fun isLandscape() = rotation == Surface.ROTATION_90 || rotation == Surface.ROTATION_270

    private val playbackCallback = object : AudioManager.AudioPlaybackCallback() {
        override fun onPlaybackConfigChanged(configs: List<AudioPlaybackConfiguration>) {
            onPlayback(configs, now = false)
        }
    }

    private val devicesListener =
        AudioManager.OnDevicesForAttributesChangedListener { _, devices ->
            updateOutput(devices)
            if (audioManager.isMusicActive) detect(userTriggered = false) else push()
        }

    private val serverCallback = object : AudioManager.AudioServerStateCallback() {
        override fun onAudioServerUp() {
            spatialSent.clear()
            recreate()
            detect(userTriggered = true)
        }
    }

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) {}

        override fun onDisplayRemoved(displayId: Int) {}

        override fun onDisplayChanged(displayId: Int) {
            if (displayId != Display.DEFAULT_DISPLAY) return
            val current = currentRotation()
            if (current == rotation) return
            rotation = current
            if (isActive(_state.value)) {
                effect()?.let {
                    try {
                        sendRotation(it)
                    } catch (e: RuntimeException) {
                        Log.w(TAG, "Failed to send the rotation", e)
                    }
                }
            }
            detect(userTriggered = false)
            pushSpatializer()
        }
    }

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.getIntExtra(AudioManager.EXTRA_VOLUME_STREAM_TYPE, -1) !=
                AudioManager.STREAM_MUSIC
            ) return
            if (intent.getIntExtra(AudioManager.EXTRA_VOLUME_STREAM_VALUE, -1) ==
                intent.getIntExtra(AudioManager.EXTRA_PREV_VOLUME_STREAM_VALUE, -1)
            ) return
            val s = _state.value
            if (!isActive(s)) return
            val e = effect() ?: return
            try {
                e.setVolumeIndex(volumeIndex())
                if (s.mode == AudioSphereMode.CUSTOM) e.setEqGains(volumeIndex(), q22(s.gains))
            } catch (ex: RuntimeException) {
                Log.w(TAG, "Failed to send the volume", ex)
            }
            pushSpatializer()
        }
    }

    companion object {
        private const val TAG = "AudioSphereController"

        const val EQ_RANGE_DB = 12
        const val BANDS = 10

        private const val PRIORITY = 100
        private const val RETRY_MS = 3000L
        private const val DROP_DELAY_MS = 1000L
        private const val CURVE_STEPS = 16
        private const val Q22 = 4194304
        private const val BUDS_PRO = "OnePlus Buds Pro"

        private val HINT_ORDER = listOf(
            AudioSphereApps.PROFILE_MUSIC,
            AudioSphereApps.PROFILE_VOICE,
            AudioSphereApps.PROFILE_MOVIE,
            AudioSphereApps.PROFILE_GAME1,
        )

        private const val KEY_ENABLED = "audiosphere_enabled"
        private const val KEY_MODE = "audiosphere_mode"
        private const val KEY_PRESET = "audiosphere_preset_unified"
        private const val KEY_EQ = "audiosphere_eq_unified"
        private const val LEGACY_KEY_PRESET_HP = "audiosphere_preset_hp"
        private const val LEGACY_KEY_PRESET_SPK = "audiosphere_preset_spk"
        private const val LEGACY_KEY_EQ_HP = "audiosphere_eq_hp"
        private const val LEGACY_KEY_EQ_SPK = "audiosphere_eq_spk"
        private const val KEY_SCENE = "audiosphere_scene"
        private const val KEY_BOOST = "audiosphere_speaker_boost"
        private const val KEY_DOLBY_VOLUME_LEVELER = "audiosphere_dolby_volume_leveler"

        private const val KEY_PROFILE = 268501179
        private const val KEY_VOLUME_INDEX = 268501182
        private const val KEY_ROTATION = 268501183
        private const val KEY_BT_TYPE = 268501185
        private const val KEY_REVERSE_CHANNEL = 268501188

        private val MEDIA = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build()

        private val BLUETOOTH_TYPES = setOf(
            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
            AudioDeviceInfo.TYPE_BLE_HEADSET,
            AudioDeviceInfo.TYPE_BLE_SPEAKER,
            AudioDeviceInfo.TYPE_BLE_BROADCAST,
        )

        private val HEADPHONE_TYPES = BLUETOOTH_TYPES + setOf(
            AudioDeviceInfo.TYPE_WIRED_HEADSET,
            AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
            AudioDeviceInfo.TYPE_USB_HEADSET,
        )

        @Volatile
        private var instance: AudioSphereController? = null

        @JvmStatic
        fun getInstance(context: Context): AudioSphereController =
            instance ?: synchronized(this) {
                instance ?: AudioSphereController(context.applicationContext).also { instance = it }
            }
    }
}
