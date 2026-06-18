package com.khnure.pzpi232.musicapp.data.local.dao

import androidx.room.*
import com.khnure.pzpi232.musicapp.data.local.entities.ListenLaterEntity
import com.khnure.pzpi232.musicapp.data.local.entities.PlaylistEntity
import com.khnure.pzpi232.musicapp.data.local.entities.TrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Query("SELECT * FROM tracks ORDER BY cachedAt DESC")
    fun getAllTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE genre = :genre ORDER BY cachedAt DESC")
    fun getTracksByGenre(genre: String): Flow<List<TrackEntity>>

    @Query("SELECT * FROM tracks WHERE title LIKE '%' || :q || '%' OR artist LIKE '%' || :q || '%' OR album LIKE '%' || :q || '%'")
    fun searchTracks(q: String): Flow<List<TrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tracks: List<TrackEntity>)

    @Query("DELETE FROM tracks")
    suspend fun clearAll()
}

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun getAllPlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(playlists: List<PlaylistEntity>)

    @Delete
    suspend fun delete(playlist: PlaylistEntity)

    @Query("DELETE FROM playlists")
    suspend fun clearAll()
}

@Dao
interface ListenLaterDao {
    @Query("SELECT t.* FROM tracks t INNER JOIN listen_later ll ON t.id = ll.trackId ORDER BY ll.addedAt DESC")
    fun getListenLaterTracks(): Flow<List<TrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(entity: ListenLaterEntity)

    @Query("DELETE FROM listen_later WHERE trackId = :trackId")
    suspend fun remove(trackId: String)

    @Query("SELECT COUNT(*) FROM listen_later WHERE trackId = :trackId")
    suspend fun isAdded(trackId: String): Int
}
