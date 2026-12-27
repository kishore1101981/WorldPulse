package com.example.ui.components

import android.content.Context
import android.media.MediaPlayer

/**
 * Real Avengers ringtone audio player for the 3-tap Evolution Easter Egg.
 * Plays R.raw.avengers_theme directly, with loop support, volume control, and clean lifecycle release.
 */
class MarvelRealAudioPlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null

    init {
        try {
            mediaPlayer = MediaPlayer.create(context, com.example.R.raw.avengers_theme)?.apply {
                isLooping = true
                setVolume(1f, 1f)
            }
        } catch (_: Exception) {}
    }

    fun setPlaying(isPlaying: Boolean) {
        val player = mediaPlayer ?: return
        try {
            if (isPlaying) {
                if (!player.isPlaying) {
                    player.start()
                }
            } else {
                if (player.isPlaying) {
                    player.pause()
                }
            }
        } catch (_: Exception) {}
    }

    fun setMuted(isMuted: Boolean) {
        val player = mediaPlayer ?: return
        try {
            val v = if (isMuted) 0f else 1f
            player.setVolume(v, v)
        } catch (_: Exception) {}
    }

    fun seekToSec(sec: Float) {
        val player = mediaPlayer ?: return
        try {
            val ms = (sec * 1000f).toInt().coerceIn(0, player.duration.coerceAtLeast(1000))
            player.seekTo(ms)
        } catch (_: Exception) {}
    }

    fun release() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {}
        mediaPlayer = null
    }
}
