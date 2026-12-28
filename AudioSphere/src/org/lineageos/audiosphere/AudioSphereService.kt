/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lineageos.audiosphere

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import org.lineageos.audiosphere.audio.AudioSphereController

/** Keeps the AudioSphere audio effect controller alive after boot. */
class AudioSphereService : Service() {
    override fun onCreate() {
        super.onCreate()
        AudioSphereController.getInstance(this).start()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        AudioSphereController.getInstance(this).start()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        fun start(context: Context) {
            context.startService(Intent(context, AudioSphereService::class.java))
        }
    }
}
