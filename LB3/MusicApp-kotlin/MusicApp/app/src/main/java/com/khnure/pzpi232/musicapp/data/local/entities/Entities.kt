package com.khnure.pzpi232.musicapp.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String?,
    val genre: String,
    val duration: Int,
    val coverUrl: String?,
    val plays: Int,
    val uploadedById: String,
    val uploadedByName: String,
    val createdAt: String,
    val isListenLater: Boolean = false,
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val userId: String,
    val trackIds: String,   // JSON array stored as string
    val createdAt: String
)

@Entity(tableName = "listen_later")
data class ListenLaterEntity(
    @PrimaryKey val trackId: String,
    val addedAt: Long = System.currentTimeMillis()
)
