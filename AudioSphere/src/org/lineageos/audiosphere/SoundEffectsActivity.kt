/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lineageos.audiosphere

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.android.axion.compose.theme.AxionTheme
import org.lineageos.audiosphere.audio.AudioSphereController
import org.lineageos.audiosphere.ui.AudioSphereApp

class SoundEffectsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AudioSphereController.getInstance(this).start()
        enableEdgeToEdge()
        setContent {
            AxionTheme {
                AudioSphereApp(onFinish = { finish() })
            }
        }
    }
}
