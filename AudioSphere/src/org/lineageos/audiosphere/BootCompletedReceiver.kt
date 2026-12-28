/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lineageos.audiosphere

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import org.lineageos.audiosphere.audio.AudioSphereController

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_LOCKED_BOOT_COMPLETED,
            Intent.ACTION_BOOT_COMPLETED -> {
                try {
                    AudioSphereService.start(context)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to start AudioSphere service", e)
                }
                try {
                    AudioSphereController.getInstance(context).start()
                } catch (e: Exception) {
                    Log.e(TAG, "Failed to start AudioSphere controller", e)
                }
            }
        }
    }

    companion object {
        private const val TAG = "AudioSphereBoot"
    }
}
