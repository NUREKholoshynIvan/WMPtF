package com.khnure.pzpi232.musicapp.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.khnure.pzpi232.musicapp.data.remote.models.UserDto
import com.khnure.pzpi232.musicapp.repository.MusicRepository
import com.khnure.pzpi232.musicapp.ui.BaseViewModel
import com.khnure.pzpi232.musicapp.utils.Resource
import kotlinx.coroutines.launch

class ProfileViewModel(repository: MusicRepository) : BaseViewModel(repository) {

    private val _profile = MutableLiveData<Resource<UserDto>>()
    val profile: LiveData<Resource<UserDto>> = _profile

    private val _updateState = MutableLiveData<Resource<UserDto>>()
    val updateState: LiveData<Resource<UserDto>> = _updateState

    init { loadProfile() }

    fun loadProfile() = viewModelScope.launch {
        _profile.value = Resource.Loading
        _profile.value = repository.getProfile()
    }

    fun updateProfile(username: String?, bio: String?) = viewModelScope.launch {
        _updateState.value = Resource.Loading
        _updateState.value = repository.updateProfile(username, bio)
    }

    fun logout() = repository.logout()
}
