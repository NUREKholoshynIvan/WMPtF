package com.khnure.pzpi232.musicapp.ui.playlist

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.khnure.pzpi232.musicapp.data.local.entities.PlaylistEntity
import com.khnure.pzpi232.musicapp.data.remote.models.PlaylistDto
import com.khnure.pzpi232.musicapp.repository.MusicRepository
import com.khnure.pzpi232.musicapp.ui.BaseViewModel
import com.khnure.pzpi232.musicapp.utils.Resource
import kotlinx.coroutines.launch

class PlaylistViewModel(repository: MusicRepository) : BaseViewModel(repository) {

    val playlists: LiveData<List<PlaylistEntity>> = repository.getLocalPlaylists().asLiveData()

    private val _actionState = MutableLiveData<Resource<Any>>()
    val actionState: LiveData<Resource<Any>> = _actionState

    init { fetchPlaylists() }

    fun fetchPlaylists() = viewModelScope.launch {
        repository.fetchPlaylists()
    }

    fun createPlaylist(name: String) = viewModelScope.launch {
        _actionState.value = repository.createPlaylist(name)
            .let { if (it is Resource.Success) Resource.Success(it.data as Any) else it as Resource<Any> }
        fetchPlaylists()
    }

    fun addTrackToPlaylist(playlistId: String, trackId: String) = viewModelScope.launch {
        _actionState.value = repository.addTrackToPlaylist(playlistId, trackId)
            .let { if (it is Resource.Success) Resource.Success(it.data as Any) else it as Resource<Any> }
    }

    fun deletePlaylist(id: String) = viewModelScope.launch {
        repository.deletePlaylist(id)
        fetchPlaylists()
    }
}
