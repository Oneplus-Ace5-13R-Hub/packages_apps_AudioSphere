/*
 * SPDX-FileCopyrightText: 2026 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */
package org.lineageos.audiosphere

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import org.lineageos.audiosphere.audio.AudioxController

/** Keeps the Sphere Audio audio effect controller alive after boot. */
class SphereAudioService : Service() {
    override fun onCreate() {
        super.onCreate()
        AudioxController.getInstance(this).start()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        AudioxController.getInstance(this).start()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        fun start(context: Context) {
            context.startService(Intent(context, SphereAudioService::class.java))
        }
    }
}
