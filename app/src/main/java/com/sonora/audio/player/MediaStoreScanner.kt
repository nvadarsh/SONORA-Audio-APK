package com.sonora.audio.player

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class LocalTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val contentUri: String,
    val albumArtUri: String,
    val filePath: String?
)

data class LyricLine(val timeMs: Long, val text: String)

class MediaStoreScanner(private val context: Context) {

    companion object {
        private val ART_URI = Uri.parse("content://media/external/audio/albumart")

        fun requiredPermission(): String =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_AUDIO
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }
    }

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, requiredPermission()) == PackageManager.PERMISSION_GRANTED

    suspend fun scanTracks(): List<LocalTrack> = withContext(Dispatchers.IO) {
        if (!hasPermission()) return@withContext emptyList()
        @Suppress("DEPRECATION")
        val dataColName = MediaStore.Audio.Media.DATA
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            dataColName
        )
        val tracks = mutableListOf<LocalTrack>()
        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= 5000",
                null,
                "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"
            )?.use { c ->
                val idIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val albumIdIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val durIdx = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val dataIdx = c.getColumnIndex(dataColName)
                while (c.moveToNext()) {
                    val id = c.getLong(idIdx)
                    val albumId = c.getLong(albumIdIdx)
                    tracks.add(
                        LocalTrack(
                            id = id,
                            title = c.getString(titleIdx)?.ifBlank { "Unknown Track" } ?: "Unknown Track",
                            artist = c.getString(artistIdx)?.takeUnless { it.isBlank() || it == "<unknown>" } ?: "Unknown Artist",
                            album = c.getString(albumIdx)?.takeUnless { it.isBlank() || it == "<unknown>" } ?: "Unknown Album",
                            durationMs = c.getLong(durIdx).coerceAtLeast(0L),
                            contentUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id).toString(),
                            albumArtUri = ContentUris.withAppendedId(ART_URI, albumId).toString(),
                            filePath = if (dataIdx >= 0) c.getString(dataIdx) else null
                        )
                    )
                }
            }
        }
        tracks
    }

    suspend fun loadSidecarLyrics(track: LocalTrack): List<LyricLine> = withContext(Dispatchers.IO) {
        val path = track.filePath ?: return@withContext emptyList()
        val f = File(path)
        val lrc = File(f.parentFile ?: return@withContext emptyList(), "${f.nameWithoutExtension}.lrc")
        if (!lrc.isFile || !lrc.canRead()) return@withContext emptyList()
        val regex = Regex("""\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?]""")
        val out = mutableListOf<LyricLine>()
        runCatching {
            lrc.readLines().forEach { line ->
                val matches = regex.findAll(line).toList()
                val text = line.replace(regex, "").trim()
                if (matches.isNotEmpty() && text.isNotEmpty()) {
                    matches.forEach { m ->
                        val min = m.groupValues[1].toLongOrNull() ?: 0L
                        val sec = m.groupValues[2].toLongOrNull() ?: 0L
                        out.add(LyricLine(min * 60_000L + sec * 1_000L, text))
                    }
                }
            }
        }
        out.sortedBy { it.timeMs }
    }
}
