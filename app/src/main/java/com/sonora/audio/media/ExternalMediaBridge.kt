package com.sonora.audio.media

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.notification.NotificationListenerService
import com.sonora.audio.model.ExternalMediaState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ExternalMediaRepository {
    private val _mediaState = MutableStateFlow(ExternalMediaState())
    val mediaState: StateFlow<ExternalMediaState> = _mediaState.asStateFlow()

    private val mainHandler = Handler(Looper.getMainLooper())
    private var activeController: MediaController? = null
    private var registeredCallbackController: MediaController? = null

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            activeController?.let { updateFromController(it, true) }
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            activeController?.let { updateFromController(it, true) }
        }

        override fun onSessionDestroyed() {
            detachCallback()
            activeController = null
            _mediaState.value = ExternalMediaState(hasNotificationAccess = true)
        }
    }

    fun isNotificationAccessEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        return enabled.contains(context.packageName)
    }

    fun refreshSessions(context: Context) {
        val hasAccess = isNotificationAccessEnabled(context)
        if (!hasAccess) {
            detachCallback()
            activeController = null
            _mediaState.value = _mediaState.value.copy(hasNotificationAccess = false)
            return
        }
        runCatching {
            val manager = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            val component = ComponentName(context, SonoraNotificationListener::class.java)
            val controllers = manager.getActiveSessions(component)
            bindControllers(controllers, true)
        }
    }

    fun bindControllers(controllers: List<MediaController>?, hasAccess: Boolean) {
        val chosen = controllers?.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers?.firstOrNull()

        if (chosen?.sessionToken != registeredCallbackController?.sessionToken) {
            detachCallback()
            if (chosen != null) {
                runCatching {
                    chosen.registerCallback(controllerCallback, mainHandler)
                    registeredCallbackController = chosen
                }
            }
        }

        activeController = chosen
        if (chosen == null) {
            _mediaState.value = ExternalMediaState(hasNotificationAccess = hasAccess)
            return
        }
        updateFromController(chosen, hasAccess)
    }

    private fun detachCallback() {
        registeredCallbackController?.let { old ->
            runCatching { old.unregisterCallback(controllerCallback) }
        }
        registeredCallbackController = null
    }

    private fun updateFromController(controller: MediaController, hasAccess: Boolean) {
        val meta = controller.metadata
        val pb = controller.playbackState
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE) ?: "External Media"
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: controller.packageName
        val art = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val duration = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.takeIf { it > 0L } ?: 228000L
        val pos = pb?.position?.coerceAtLeast(0L) ?: 0L
        val playing = pb?.state == PlaybackState.STATE_PLAYING

        _mediaState.value = ExternalMediaState(
            title = title,
            artist = artist,
            sourceApp = formatAppName(controller.packageName),
            isPlaying = playing,
            positionMs = pos,
            durationMs = duration,
            albumArt = art,
            hasNotificationAccess = hasAccess
        )
    }

    fun togglePlayPause() {
        val ctrl = activeController ?: return
        if (ctrl.playbackState?.state == PlaybackState.STATE_PLAYING) {
            ctrl.transportControls.pause()
        } else {
            ctrl.transportControls.play()
        }
    }

    fun skipNext() {
        activeController?.transportControls?.skipToNext()
    }

    fun skipPrevious() {
        activeController?.transportControls?.skipToPrevious()
    }

    fun seekTo(positionMs: Long) {
        activeController?.transportControls?.seekTo(positionMs)
    }

    private fun formatAppName(pkg: String): String = when {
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

class SonoraNotificationListener : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        ExternalMediaRepository.refreshSessions(applicationContext)
    }
}
