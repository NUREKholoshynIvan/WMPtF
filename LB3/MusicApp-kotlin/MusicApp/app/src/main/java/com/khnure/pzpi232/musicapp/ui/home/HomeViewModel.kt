package com.khnure.pzpi232.musicapp.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.khnure.pzpi232.musicapp.data.local.entities.TrackEntity
import com.khnure.pzpi232.musicapp.data.remote.models.TrackDto
import com.khnure.pzpi232.musicapp.repository.MusicRepository
import com.khnure.pzpi232.musicapp.ui.BaseViewModel
import com.khnure.pzpi232.musicapp.utils.Resource
import kotlinx.coroutines.launch

class HomeViewModel(repository: MusicRepository) : BaseViewModel(repository) {

    val localTracks: LiveData<List<TrackEntity>> = repository.getLocalTracks().asLiveData()
    val listenLaterTracks: LiveData<List<TrackEntity>> = repository.getListenLaterTracks().asLiveData()

    private val _genres = MutableLiveData<List<String>>()
    val genres: LiveData<List<String>> = _genres

    private val _fetchState = MutableLiveData<Resource<List<TrackDto>>>()
    val fetchState: LiveData<Resource<List<TrackDto>>> = _fetchState

    private val _listenLaterToggle = MutableLiveData<Boolean>()
    val listenLaterToggle: LiveData<Boolean> = _listenLaterToggle

    init { loadGenres(); fetchTracks() }

    fun fetchTracks(genre: String? = null, search: String? = null, artist: String? = null, album: String? = null) {
        _fetchState.value = Resource.Loading
        viewModelScope.launch {
            _fetchState.value = repository.fetchTracks(genre, search, artist, album)
        }
    }

    fun loadGenres() = viewModelScope.launch {
        repository.getGenres().let { if (it is Resource.Success) _genres.value = it.data }
    }

    fun toggleListenLater(trackId: String) = viewModelScope.launch {
        _listenLaterToggle.value = repository.toggleListenLater(trackId)
    }

    suspend fun isInListenLater(trackId: String) = repository.isInListenLater(trackId)
}
