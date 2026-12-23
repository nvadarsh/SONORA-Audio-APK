package com.sonora.audio

import android.app.Application
import android.content.IntentFilter
import android.media.audiofx.AudioEffect
import androidx.core.content.ContextCompat
import com.sonora.audio.audio.AudioSessionReceiver

class SonoraApp : Application() {
    private val sessionReceiver = AudioSessionReceiver()

    override fun onCreate() {
        super.onCreate()
        runCatching {
            val filter = IntentFilter().apply {
                addAction(AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION)
                addAction(AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION)
            }
            ContextCompat.registerReceiver(
                this,
                sessionReceiver,
                filter,
                ContextCompat.RECEIVER_EXPORTED
            )
        }
    }
}
