package com.khnure.pzpi232.musicapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.khnure.pzpi232.musicapp.data.local.dao.ListenLaterDao
import com.khnure.pzpi232.musicapp.data.local.dao.PlaylistDao
import com.khnure.pzpi232.musicapp.data.local.dao.TrackDao
import com.khnure.pzpi232.musicapp.data.local.entities.ListenLaterEntity
import com.khnure.pzpi232.musicapp.data.local.entities.PlaylistEntity
import com.khnure.pzpi232.musicapp.data.local.entities.TrackEntity

@Database(
    entities = [TrackEntity::class, PlaylistEntity::class, ListenLaterEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MusicDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun listenLaterDao(): ListenLaterDao
}
