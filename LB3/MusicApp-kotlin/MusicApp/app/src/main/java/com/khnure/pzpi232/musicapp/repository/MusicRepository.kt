package com.khnure.pzpi232.musicapp.repository

import com.khnure.pzpi232.musicapp.data.local.MusicDatabase
import com.khnure.pzpi232.musicapp.data.local.entities.ListenLaterEntity
import com.khnure.pzpi232.musicapp.data.local.entities.PlaylistEntity
import com.khnure.pzpi232.musicapp.data.local.entities.TrackEntity
import com.khnure.pzpi232.musicapp.data.remote.api.MusicApi
import com.khnure.pzpi232.musicapp.data.remote.models.*
import com.khnure.pzpi232.musicapp.utils.Resource
import com.khnure.pzpi232.musicapp.utils.SessionManager
import kotlinx.coroutines.flow.Flow

class MusicRepository(
    private val api: MusicApi,
    private val db: MusicDatabase,
    private val session: SessionManager
) {
    // ---------- Auth ----------
    suspend fun login(email: String, password: String): Resource<AuthResponse> = safeCall {
        val r = api.login(AuthRequest(email, password))
        if (r.isSuccessful) {
            r.body()!!.also { auth ->
                session.token = auth.token
                session.userId = auth.user.id
                session.username = auth.user.username
                session.email = auth.user.email
            }
        } else error(r.errorBody()?.string() ?: "Помилка входу")
    }

    suspend fun register(username: String, email: String, password: String): Resource<AuthResponse> = safeCall {
        val r = api.register(RegisterRequest(username, email, password))
        if (r.isSuccessful) {
            r.body()!!.also { auth ->
                session.token = auth.token
                session.userId = auth.user.id
                session.username = auth.user.username
                session.email = auth.user.email
            }
        } else error(r.errorBody()?.string() ?: "Помилка реєстрації")
    }

    fun logout() = session.clear()

    // ---------- Profile ----------
    suspend fun getProfile(): Resource<UserDto> = safeCall {
        val r = api.getProfile()
        if (r.isSuccessful) r.body()!! else error(r.errorBody()?.string() ?: "Помилка")
    }

    suspend fun updateProfile(username: String?, bio: String?): Resource<UserDto> = safeCall {
        val r = api.updateProfile(UpdateProfileRequest(username, bio))
        if (r.isSuccessful) r.body()!! else error(r.errorBody()?.string() ?: "Помилка")
    }

    // ---------- Tracks ----------
    suspend fun fetchTracks(genre: String? = null, search: String? = null, artist: String? = null, album: String? = null): Resource<List<TrackDto>> = safeCall {
        val r = api.getTracks(genre, search, artist, album)
        if (r.isSuccessful) {
            val tracks = r.body()!!
            db.trackDao().clearAll()
            db.trackDao().insertAll(tracks.map { it.toEntity() })
            tracks
        } else error(r.errorBody()?.string() ?: "Помилка")
    }

    fun getLocalTracks(): Flow<List<TrackEntity>> = db.trackDao().getAllTracks()
    fun searchLocalTracks(q: String): Flow<List<TrackEntity>> = db.trackDao().searchTracks(q)

    suspend fun getGenres(): Resource<List<String>> = safeCall {
        val r = api.getGenres()
        if (r.isSuccessful) r.body()!! else error("Помилка завантаження жанрів")
    }

    fun getStreamUrl(trackId: String) = "${AppUrl.BASE}tracks/$trackId/stream"
    fun getDownloadUrl(trackId: String) = "${AppUrl.BASE}tracks/$trackId/download"

    // ---------- Playlists ----------
    suspend fun fetchPlaylists(): Resource<List<PlaylistDto>> = safeCall {
        val r = api.getPlaylists()
        if (r.isSuccessful) {
            val list = r.body()!!
            db.playlistDao().clearAll()
            db.playlistDao().insertAll(list.map { it.toEntity() })
            list
        } else error(r.errorBody()?.string() ?: "Помилка")
    }

    fun getLocalPlaylists(): Flow<List<PlaylistEntity>> = db.playlistDao().getAllPlaylists()

    suspend fun createPlaylist(name: String): Resource<PlaylistDto> = safeCall {
        val r = api.createPlaylist(CreatePlaylistRequest(name))
        if (r.isSuccessful) r.body()!! else error(r.errorBody()?.string() ?: "Помилка")
    }

    suspend fun addTrackToPlaylist(playlistId: String, trackId: String): Resource<PlaylistDto> = safeCall {
        val r = api.addTrackToPlaylist(playlistId, AddTrackRequest(trackId))
        if (r.isSuccessful) r.body()!! else error(r.errorBody()?.string() ?: "Помилка")
    }

    suspend fun removeTrackFromPlaylist(playlistId: String, trackId: String): Resource<PlaylistDto> = safeCall {
        val r = api.removeTrackFromPlaylist(playlistId, trackId)
        if (r.isSuccessful) r.body()!! else error(r.errorBody()?.string() ?: "Помилка")
    }

    suspend fun deletePlaylist(id: String): Resource<Unit> = safeCall {
        val r = api.deletePlaylist(id)
        if (r.isSuccessful) Unit else error("Помилка видалення")
    }

    // ---------- Listen Later ----------
    fun getListenLaterTracks(): Flow<List<TrackEntity>> = db.listenLaterDao().getListenLaterTracks()

    suspend fun toggleListenLater(trackId: String): Boolean {
        val dao = db.listenLaterDao()
        return if (dao.isAdded(trackId) > 0) {
            dao.remove(trackId); false
        } else {
            dao.add(ListenLaterEntity(trackId)); true
        }
    }

    suspend fun isInListenLater(trackId: String) = db.listenLaterDao().isAdded(trackId) > 0

    // ---------- Reviews ----------
    suspend fun getReviews(trackId: String): Resource<List<ReviewDto>> = safeCall {
        val r = api.getReviews(trackId)
        if (r.isSuccessful) r.body()!! else error(r.errorBody()?.string() ?: "Помилка")
    }

    suspend fun addReview(trackId: String, text: String, rating: Int): Resource<ReviewDto> = safeCall {
        val r = api.addReview(ReviewRequest(trackId, text, rating))
        if (r.isSuccessful) r.body()!! else error(r.errorBody()?.string() ?: "Помилка")
    }

    suspend fun deleteReview(id: String): Resource<Unit> = safeCall {
        val r = api.deleteReview(id)
        if (r.isSuccessful) Unit else error("Помилка")
    }

    // ---------- Utils ----------
    private suspend fun <T> safeCall(block: suspend () -> T): Resource<T> =
        try { Resource.Success(block()) }
        catch (e: Exception) { Resource.Error(e.message ?: "Невідома помилка") }

    private fun TrackDto.toEntity() = TrackEntity(id, title, artist, album, genre, duration, coverUrl, plays, uploadedById, uploadedByName, createdAt)
    private fun PlaylistDto.toEntity() = PlaylistEntity(id, name, userId, tracks.joinToString(","), createdAt)
}

object AppUrl {
    const val BASE = "http://10.0.2.2:5000/api/"
}
