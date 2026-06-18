package com.khnure.pzpi232.musicapp.data.remote.models

import com.google.gson.annotations.SerializedName

data class AuthRequest(val email: String, val password: String)
data class RegisterRequest(val username: String, val email: String, val password: String)
data class AuthResponse(val token: String, val user: UserDto)

data class UserDto(
    val id: String,
    val username: String,
    val email: String,
    val bio: String?,
    val avatar: String?
)

data class TrackDto(
    val id: String,
    val title: String,
    val artist: String,
    val album: String?,
    val genre: String,
    val duration: Int,
    val coverUrl: String?,
    val plays: Int,
    @SerializedName("uploadedBy") val uploadedById: String,
    val uploadedByName: String,
    val createdAt: String
)

data class PlaylistDto(
    val id: String,
    val name: String,
    val userId: String,
    val tracks: List<String>,
    val createdAt: String
)

data class ReviewDto(
    val id: String,
    val trackId: String,
    val userId: String,
    val username: String,
    val text: String,
    val rating: Int,
    val createdAt: String
)

data class ReviewRequest(val trackId: String, val text: String, val rating: Int)
data class UpdateProfileRequest(val username: String?, val bio: String?)
data class CreatePlaylistRequest(val name: String)
data class AddTrackRequest(val trackId: String)
