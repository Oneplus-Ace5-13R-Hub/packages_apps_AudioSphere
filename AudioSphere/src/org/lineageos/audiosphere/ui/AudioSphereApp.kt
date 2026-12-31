/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lineageos.audiosphere.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun AudioSphereApp(onFinish: () -> Unit) {
    BackHandler(onBack = onFinish)
    CompositionLocalProvider(LocalAudioSpherePalette provides rememberAudioSpherePalette()) {
        AudioSphereScaffold { padding ->
            SoundEffectsScreen(contentPadding = padding, onBack = onFinish)
        }
    }
}
