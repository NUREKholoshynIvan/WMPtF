package com.khnure.pzpi232.musicapp.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.khnure.pzpi232.musicapp.data.remote.models.AuthResponse
import com.khnure.pzpi232.musicapp.repository.MusicRepository
import com.khnure.pzpi232.musicapp.ui.BaseViewModel
import com.khnure.pzpi232.musicapp.utils.Resource
import kotlinx.coroutines.launch

class AuthViewModel(repository: MusicRepository) : BaseViewModel(repository) {

    private val _authState = MutableLiveData<Resource<AuthResponse>>()
    val authState: LiveData<Resource<AuthResponse>> = _authState

    fun login(email: String, password: String) {
        _authState.value = Resource.Loading
        viewModelScope.launch {
            _authState.value = repository.login(email, password)
        }
    }

    fun register(username: String, email: String, password: String) {
        _authState.value = Resource.Loading
        viewModelScope.launch {
            _authState.value = repository.register(username, email, password)
        }
    }
}
