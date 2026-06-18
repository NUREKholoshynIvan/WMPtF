package com.khnure.pzpi232.musicapp.ui.review

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.khnure.pzpi232.musicapp.data.remote.models.ReviewDto
import com.khnure.pzpi232.musicapp.repository.MusicRepository
import com.khnure.pzpi232.musicapp.ui.BaseViewModel
import com.khnure.pzpi232.musicapp.utils.Resource
import kotlinx.coroutines.launch

class ReviewViewModel(repository: MusicRepository) : BaseViewModel(repository) {

    private val _reviews = MutableLiveData<Resource<List<ReviewDto>>>()
    val reviews: LiveData<Resource<List<ReviewDto>>> = _reviews

    private val _addState = MutableLiveData<Resource<ReviewDto>>()
    val addState: LiveData<Resource<ReviewDto>> = _addState

    fun loadReviews(trackId: String) = viewModelScope.launch {
        _reviews.value = Resource.Loading
        _reviews.value = repository.getReviews(trackId)
    }

    fun addReview(trackId: String, text: String, rating: Int) = viewModelScope.launch {
        _addState.value = Resource.Loading
        val result = repository.addReview(trackId, text, rating)
        _addState.value = result
        if (result is Resource.Success) loadReviews(trackId)
    }

    fun deleteReview(id: String, trackId: String) = viewModelScope.launch {
        repository.deleteReview(id)
        loadReviews(trackId)
    }
}
