package com.sonora.audio.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.audiofx.AudioEffect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ExternalAudioSession(
    val sessionId: Int = 0,
    val packageName: String = "Global Output Mix"
)

object AudioSessionBus {
    private val _activeSession = MutableStateFlow(ExternalAudioSession())
    val activeSession: StateFlow<ExternalAudioSession> = _activeSession.asStateFlow()

    fun openSession(sessionId: Int, packageName: String?) {
        if (sessionId > 0) {
            _activeSession.value = ExternalAudioSession(
                sessionId = sessionId,
                packageName = formatPackageLabel(packageName)
            )
        }
    }

    fun closeSession(sessionId: Int) {
        if (_activeSession.value.sessionId == sessionId) {
            _activeSession.value = ExternalAudioSession(0, "Global Output Mix")
        }
    }

    private fun formatPackageLabel(pkg: String?): String = when {
        pkg.isNullOrBlank() -> "External Audio App"
        pkg.contains("spotify", true) -> "Spotify"
        pkg.contains("youtube.music", true) -> "YouTube Music"
        pkg.contains("youtube", true) -> "YouTube"
        pkg.contains("apple.android.music", true) -> "Apple Music"
        pkg.contains("amazon.mp3", true) -> "Amazon Music"
        pkg.contains("soundcloud", true) -> "SoundCloud"
        pkg.contains("deezer", true) -> "Deezer"
        else -> pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    }
}

class AudioSessionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent == null) return
        val sessionId = intent.getIntExtra(AudioEffect.EXTRA_AUDIO_SESSION, AudioEffect.ERROR)
        val pkg = intent.getStringExtra(AudioEffect.EXTRA_PACKAGE_NAME)
        when (intent.action) {
            AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION -> {
                if (sessionId != AudioEffect.ERROR) {
                    AudioSessionBus.openSession(sessionId, pkg)
                }
            }
            AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION -> {
                if (sessionId != AudioEffect.ERROR) {
                    AudioSessionBus.closeSession(sessionId)
                }
            }
        }
    }
}
