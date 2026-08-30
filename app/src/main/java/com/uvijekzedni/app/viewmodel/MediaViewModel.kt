package com.uvijekzedni.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uvijekzedni.app.data.model.MediaItem
import com.uvijekzedni.app.data.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MediaViewModel : ViewModel() {
    private val repository = MediaRepository()

    private val _mediaItems = MutableStateFlow<List<MediaItem>>(emptyList())
    val mediaItems: StateFlow<List<MediaItem>> = _mediaItems

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init { loadMedia() }

    private fun loadMedia() {
        viewModelScope.launch {
            repository.getMediaItems().collect {
                _mediaItems.value = it
                _isLoading.value = false
            }
        }
    }

    fun deleteMedia(mediaId: String) {
        viewModelScope.launch { repository.deleteMedia(mediaId) }
    }
}
