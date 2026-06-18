package com.khnure.pzpi232.musicapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.khnure.pzpi232.musicapp.repository.MusicRepository

abstract class BaseViewModel(protected val repository: MusicRepository) : ViewModel()

class ViewModelFactory(private val repo: MusicRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        return modelClass.getConstructor(MusicRepository::class.java).newInstance(repo) as T
    }
}
