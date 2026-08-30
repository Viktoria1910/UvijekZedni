package com.uvijekzedni.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uvijekzedni.app.data.model.Song
import com.uvijekzedni.app.data.repository.SongRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MusicViewModel : ViewModel() {
    private val repository = SongRepository()

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong

    init { loadSongs() }

    private fun loadSongs() {
        viewModelScope.launch {
            repository.getSongs().collect {
                _songs.value = it
                _isLoading.value = false
            }
        }
    }

    fun playSong(song: Song) { _currentSong.value = song }

    fun deleteSong(songId: String) {
        viewModelScope.launch { repository.deleteSong(songId) }
    }
}
