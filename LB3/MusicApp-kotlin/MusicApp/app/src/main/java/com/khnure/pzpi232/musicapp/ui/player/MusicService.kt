package com.khnure.pzpi232.musicapp.ui.player

import android.app.*
import android.content.Intent
import android.media.MediaPlayer
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.khnure.pzpi232.musicapp.R
import com.khnure.pzpi232.musicapp.data.local.entities.TrackEntity
import com.khnure.pzpi232.musicapp.repository.AppUrl

class MusicService : Service() {

    private val binder = MusicBinder()
    private var mediaPlayer: MediaPlayer? = null
    var currentTrack: TrackEntity? = null
    var isPlaying = false
    var onCompletionListener: (() -> Unit)? = null
    var onStateChanged: (() -> Unit)? = null

    inner class MusicBinder : Binder() {
        fun getService() = this@MusicService
    }

    override fun onBind(intent: Intent): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    fun playTrack(track: TrackEntity) {
        currentTrack = track
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            setDataSource("${AppUrl.BASE}tracks/${track.id}/stream")
            prepareAsync()
            setOnPreparedListener {
                start()
                isPlaying = true
                onStateChanged?.invoke()
                showNotification(track)
            }
            setOnCompletionListener {
                isPlaying = false
                onStateChanged?.invoke()
                onCompletionListener?.invoke()
            }
        }
    }

    fun togglePlayPause() {
        mediaPlayer?.let {
            if (it.isPlaying) { it.pause(); isPlaying = false }
            else { it.start(); isPlaying = true }
            onStateChanged?.invoke()
            currentTrack?.let { t -> showNotification(t) }
        }
    }

    fun seekTo(ms: Int) = mediaPlayer?.seekTo(ms)

    fun getCurrentPosition() = mediaPlayer?.currentPosition ?: 0

    fun getDuration() = mediaPlayer?.duration ?: 0

    fun stop() {
        mediaPlayer?.release()
        mediaPlayer = null
        isPlaying = false
        stopForeground(STOP_FOREGROUND_REMOVE)
    }

    private fun showNotification(track: TrackEntity) {
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(track.title)
            .setContentText(track.artist)
            .setSmallIcon(R.drawable.ic_music_note)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        startForeground(1, notification)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Music Playback", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
    }

    companion object { const val CHANNEL_ID = "music_channel" }
}
