package com.sonora.audio.player

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlayerUiState(
    val hasPermission: Boolean = false,
    val isScanning: Boolean = false,
    val tracks: List<LocalTrack> = emptyList(),
    val currentTrack: LocalTrack? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffle: Boolean = false,
    val repeatOne: Boolean = false,
    val speed: Float = 1.0f,
    val lyrics: List<LyricLine> = emptyList()
)

class PlayerViewModel(app: Application) : AndroidViewModel(app) {

    private val scanner = MediaStoreScanner(app)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var tickerJob: Job? = null

    private val _state = MutableStateFlow(PlayerUiState(hasPermission = scanner.hasPermission()))
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            sync()
            if (isPlaying) startTicker() else stopTicker()
        }
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) = sync()
        override fun onPlaybackStateChanged(playbackState: Int) = sync()
    }

    init {
        val token = SessionToken(app, ComponentName(app, SonoraPlaybackService::class.java))
        val future = MediaController.Builder(app, token).buildAsync()
        controllerFuture = future
        future.addListener({
            runCatching { future.get() }.onSuccess { mc ->
                controller = mc
                mc.addListener(listener)
                sync()
                if (mc.isPlaying) startTicker()
            }
        }, ContextCompat.getMainExecutor(app))

        if (scanner.hasPermission()) refreshLibrary()
    }

    fun onPermissionResult(granted: Boolean) {
        _state.update { it.copy(hasPermission = granted) }
        if (granted) refreshLibrary()
    }

    fun refreshLibrary() {
        if (!scanner.hasPermission()) return
        viewModelScope.launch {
            _state.update { it.copy(isScanning = true) }
            val list = scanner.scanTracks()
            _state.update { it.copy(isScanning = false, tracks = list) }
            sync()
        }
    }

    fun playTrackAt(index: Int) {
        val mc = controller ?: return
        val list = _state.value.tracks
        if (list.isEmpty()) return
        val items = list.map { t ->
            MediaItem.Builder()
                .setMediaId(t.id.toString())
                .setUri(Uri.parse(t.contentUri))
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(t.title)
                        .setArtist(t.artist)
                        .setAlbumTitle(t.album)
                        .setArtworkUri(Uri.parse(t.albumArtUri))
                        .build()
                )
                .build()
        }
        mc.setMediaItems(items, index.coerceIn(0, items.lastIndex), 0L)
        mc.prepare()
        mc.play()
        sync()
    }

    fun togglePlayPause() {
        val mc = controller ?: return
        if (mc.mediaItemCount == 0 && _state.value.tracks.isNotEmpty()) {
            playTrackAt(0)
            return
        }
        if (mc.isPlaying) mc.pause() else mc.play()
        sync()
    }

    fun skipNext() { controller?.seekToNextMediaItem(); sync() }
    fun skipPrev() { controller?.seekToPreviousMediaItem(); sync() }
    fun seekTo(ms: Long) { controller?.seekTo(ms.coerceAtLeast(0L)); _state.update { it.copy(positionMs = ms) } }

    fun toggleShuffle() {
        val mc = controller ?: return
        mc.shuffleModeEnabled = !mc.shuffleModeEnabled
        sync()
    }

    fun toggleRepeatOne() {
        val mc = controller ?: return
        mc.repeatMode = if (mc.repeatMode == Player.REPEAT_MODE_ONE) Player.REPEAT_MODE_OFF else Player.REPEAT_MODE_ONE
        sync()
    }

    fun cycleSpeed() {
        val next = when (_state.value.speed) {
            1.0f -> 1.25f
            1.25f -> 1.5f
            1.5f -> 0.75f
            else -> 1.0f
        }
        controller?.setPlaybackSpeed(next)
        _state.update { it.copy(speed = next) }
    }

    private fun sync() {
        val mc = controller ?: return
        val id = mc.currentMediaItem?.mediaId?.toLongOrNull()
        val track = _state.value.tracks.firstOrNull { it.id == id }
        val prevId = _state.value.currentTrack?.id
        _state.update {
            it.copy(
                currentTrack = track,
                isPlaying = mc.isPlaying,
                positionMs = mc.currentPosition.coerceAtLeast(0L),
                durationMs = mc.duration.takeIf { d -> d > 0L } ?: track?.durationMs ?: 0L,
                shuffle = mc.shuffleModeEnabled,
                repeatOne = mc.repeatMode == Player.REPEAT_MODE_ONE
            )
        }
        if (track != null && track.id != prevId) {
            viewModelScope.launch {
                val lyr = scanner.loadSidecarLyrics(track)
                _state.update { it.copy(lyrics = lyr) }
            }
        }
    }

    private fun startTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = viewModelScope.launch {
            while (isActive) {
                controller?.let { mc ->
                    _state.update { it.copy(positionMs = mc.currentPosition.coerceAtLeast(0L)) }
                }
                delay(300L)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    override fun onCleared() {
        stopTicker()
        controller?.removeListener(listener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }
}
