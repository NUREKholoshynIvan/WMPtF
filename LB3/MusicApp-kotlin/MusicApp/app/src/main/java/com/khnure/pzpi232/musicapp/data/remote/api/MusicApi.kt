package com.khnure.pzpi232.musicapp.data.remote.api

import com.khnure.pzpi232.musicapp.data.remote.models.*
import retrofit2.Response
import retrofit2.http.*

interface MusicApi {

    // Auth
    @POST("users/login")
    suspend fun login(@Body request: AuthRequest): Response<AuthResponse>

    @POST("users/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @GET("users/profile")
    suspend fun getProfile(): Response<UserDto>

    @PUT("users/profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<UserDto>

    // Tracks
    @GET("tracks")
    suspend fun getTracks(
        @Query("genre") genre: String? = null,
        @Query("search") search: String? = null,
        @Query("artist") artist: String? = null,
        @Query("album") album: String? = null
    ): Response<List<TrackDto>>

    @GET("tracks/genres")
    suspend fun getGenres(): Response<List<String>>

    @GET("tracks/{id}/stream")
    @Streaming
    suspend fun streamTrack(@Path("id") id: String): Response<okhttp3.ResponseBody>

    // Playlists
    @GET("playlists")
    suspend fun getPlaylists(): Response<List<PlaylistDto>>

    @POST("playlists")
    suspend fun createPlaylist(@Body request: CreatePlaylistRequest): Response<PlaylistDto>

    @POST("playlists/{id}/tracks")
    suspend fun addTrackToPlaylist(
        @Path("id") playlistId: String,
        @Body request: AddTrackRequest
    ): Response<PlaylistDto>

    @DELETE("playlists/{id}/tracks/{trackId}")
    suspend fun removeTrackFromPlaylist(
        @Path("id") playlistId: String,
        @Path("trackId") trackId: String
    ): Response<PlaylistDto>

    @DELETE("playlists/{id}")
    suspend fun deletePlaylist(@Path("id") id: String): Response<Unit>

    // Reviews
    @GET("reviews/track/{trackId}")
    suspend fun getReviews(@Path("trackId") trackId: String): Response<List<ReviewDto>>

    @POST("reviews")
    suspend fun addReview(@Body request: ReviewRequest): Response<ReviewDto>

    @DELETE("reviews/{id}")
    suspend fun deleteReview(@Path("id") id: String): Response<Unit>
}
