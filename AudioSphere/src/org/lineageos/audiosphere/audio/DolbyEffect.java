/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.audiosphere.audio;

import android.media.audiofx.AudioEffect;
import android.util.Log;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.UUID;

/**
 * Wrapper para el efecto Dolby DAP (Digital Audio Processor) compatible con
 * la implementación Sony Dolby (vendor/sony/dolby).
 *
 * Permite activar/desactivar el Dolby Volume Leveler (nivelador de volumen
 * de Dolby) enviando el parámetro DsParam.VOLUME_LEVELER_ENABLE (id 103)
 * a través del protocolo CPDP de Dolby.
 *
 * Este wrapper es compatible con libswdap de Sony Dolby.
 */
public class DolbyEffect {

    private static final String TAG = "DolbyEffect";

    // UUID del efecto Dolby DAP (idéntico al usado por Sony Dolby / LunarisDolby)
    // UUID: 9d4921da-8225-4f29-aefa-39537a04bcaa
    private static final UUID EFFECT_TYPE_DAP =
            UUID.fromString("9d4921da-8225-4f29-aefa-39537a04bcaa");

    // Parámetros del protocolo CPDP de Dolby
    private static final int EFFECT_PARAM_CPDP_VALUES = 5;
    private static final int EFFECT_PARAM_SET_PROFILE_PARAMETER = 0x1000000;

    // ID del parámetro VOLUME_LEVELER_ENABLE en Dolby (DsParam)
    private static final int PARAM_VOLUME_LEVELER_ENABLE = 103;

    // Perfiles Dolby (coinciden con AudioSphereApps)
    private static final int PROFILE_COMMON = 0;
    private static final int PROFILE_MUSIC = 1;
    private static final int PROFILE_MOVIE = 2;
    private static final int PROFILE_GAME1 = 3;
    private static final int PROFILE_GAME2 = 4;
    private static final int PROFILE_VOICE = 5;

    private AudioEffect effect;
    private boolean available;

    public DolbyEffect(int priority) {
        effect = null;
        available = false;
        try {
            effect = new AudioEffect(EFFECT_TYPE_DAP, EFFECT_TYPE_DAP, priority, 0);
            available = effect.hasControl();
            if (available) {
                Log.d(TAG, "Dolby DAP effect acquired successfully");
            } else {
                Log.w(TAG, "Dolby DAP effect acquired but no control");
                effect.release();
                effect = null;
            }
        } catch (IllegalArgumentException | UnsupportedOperationException e) {
            Log.w(TAG, "Dolby DAP effect not available: " + e.getMessage());
            effect = null;
            available = false;
        }
    }

    public boolean isAvailable() {
        return available && effect != null;
    }

    /**
     * Activa o desactiva el Dolby Volume Leveler para un perfil específico.
     *
     * @param enabled true para activar el nivelador de volumen, false para desactivar
     * @param profile el perfil de Dolby al que aplicar (usar constantes PROFILE_*)
     * @return true si el comando se envió correctamente
     */
    public boolean setVolumeLeveler(boolean enabled, int profile) {
        if (!isAvailable()) {
            Log.w(TAG, "setVolumeLeveler: effect not available");
            return false;
        }

        try {
            // Construir el buffer según el protocolo CPDP de Dolby:
            // [EFFECT_PARAM_SET_PROFILE_PARAMETER][length+1][profile][param.id][values...]
            int length = 1; // un solo valor (enable/disable)
            byte[] buf = new byte[(length + 4) * 4];

            int idx = 0;
            idx = putIntLE(buf, idx, EFFECT_PARAM_SET_PROFILE_PARAMETER);
            idx = putIntLE(buf, idx, length + 1);
            idx = putIntLE(buf, idx, profile);
            idx = putIntLE(buf, idx, PARAM_VOLUME_LEVELER_ENABLE);
            idx = putIntLE(buf, idx, enabled ? 1 : 0);

            int result = effect.setParameter(EFFECT_PARAM_CPDP_VALUES, buf);
            if (result == 0) {
                Log.d(TAG, "Volume leveler " + (enabled ? "enabled" : "disabled") + " for profile " + profile);
                return true;
            } else {
                Log.w(TAG, "Failed to set volume leveler, result: " + result);
                return false;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting volume leveler", e);
            return false;
        }
    }

    /**
     * Activa/desactiva el Volume Leveler para el perfil común (default).
     */
    public boolean setVolumeLeveler(boolean enabled) {
        return setVolumeLeveler(enabled, PROFILE_COMMON);
    }

    /**
     * Obtiene el estado actual del Volume Leveler para un perfil.
     *
     * @param profile el perfil de Dolby a consultar
     * @return true si está habilitado, false si no, o null si hay error
     */
    public Boolean getVolumeLeveler(int profile) {
        if (!isAvailable()) {
            return null;
        }

        try {
            // Para obtener el parámetro, enviamos una consulta
            byte[] queryBuf = new byte[4 * 4];
            int idx = 0;
            idx = putIntLE(queryBuf, idx, EFFECT_PARAM_SET_PROFILE_PARAMETER);
            idx = putIntLE(queryBuf, idx, 2); // length + 1
            idx = putIntLE(queryBuf, idx, profile);
            idx = putIntLE(queryBuf, idx, PARAM_VOLUME_LEVELER_ENABLE);

            byte[] resultBuf = new byte[4];
            int result = effect.getParameter(EFFECT_PARAM_CPDP_VALUES, queryBuf, resultBuf);
            if (result == 0) {
                int value = ByteBuffer.wrap(resultBuf).order(ByteOrder.LITTLE_ENDIAN).getInt();
                return value == 1;
            } else {
                Log.w(TAG, "Failed to get volume leveler, result: " + result);
                return null;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting volume leveler", e);
            return null;
        }
    }

    public void release() {
        if (effect != null) {
            try {
                effect.release();
            } catch (Exception e) {
                Log.w(TAG, "Error releasing Dolby effect", e);
            }
            effect = null;
            available = false;
        }
    }

    private static int putIntLE(byte[] dst, int index, int value) {
        dst[index++] = (byte) (value & 0xFF);
        dst[index++] = (byte) ((value >>> 8) & 0xFF);
        dst[index++] = (byte) ((value >>> 16) & 0xFF);
        dst[index] = (byte) ((value >>> 24) & 0xFF);
        return index;
    }

    // Constantes de perfil para uso externo
    public static final int PROFILE_COMMON_CONST = PROFILE_COMMON;
    public static final int PROFILE_MUSIC_CONST = PROFILE_MUSIC;
    public static final int PROFILE_MOVIE_CONST = PROFILE_MOVIE;
    public static final int PROFILE_GAME1_CONST = PROFILE_GAME1;
    public static final int PROFILE_GAME2_CONST = PROFILE_GAME2;
    public static final int PROFILE_VOICE_CONST = PROFILE_VOICE;
}
