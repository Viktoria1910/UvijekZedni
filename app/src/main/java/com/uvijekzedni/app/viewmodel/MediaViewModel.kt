package com.uvijekzedni.app.viewmodel

import android.content.ContentResolver
import android.net.Uri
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

    private val _uploadMessage = MutableStateFlow<String?>(null)
    val uploadMessage: StateFlow<String?> = _uploadMessage

    private val _isUploading = MutableStateFlow(false)
    val isUploading: StateFlow<Boolean> = _isUploading

    init { loadMedia() }

    private fun loadMedia() {
        viewModelScope.launch {
            repository.getMediaItems().collect {
                _mediaItems.value = it
                _isLoading.value = false
            }
        }
    }

    fun uploadMedia(
        uri: Uri,
        title: String,
        type: String,
        uploaderName: String,
        contentResolver: ContentResolver
    ) {
        viewModelScope.launch {
            _isUploading.value = true
            val result = repository.uploadMedia(uri, title, type, uploaderName, contentResolver)
            _uploadMessage.value = if (result.isSuccess) "Uspješno učitano!"
                                   else result.exceptionOrNull()?.message ?: "Greška"
            _isUploading.value = false
        }
    }

    fun deleteMedia(mediaId: String) {
        viewModelScope.launch { repository.deleteMedia(mediaId) }
    }

    fun clearMessage() { _uploadMessage.value = null }
}
