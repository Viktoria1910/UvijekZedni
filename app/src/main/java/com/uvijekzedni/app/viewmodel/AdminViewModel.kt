package com.uvijekzedni.app.viewmodel

import android.app.Application
import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uvijekzedni.app.data.model.User
import com.uvijekzedni.app.data.repository.AuthRepository
import com.uvijekzedni.app.data.repository.MediaRepository
import com.uvijekzedni.app.data.repository.NextMatchRepository
import com.uvijekzedni.app.data.repository.NotificationRepository
import com.uvijekzedni.app.data.repository.PostRepository
import com.uvijekzedni.app.data.repository.SongRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AdminViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository(application)
    private val postRepository = PostRepository()
    private val mediaRepository = MediaRepository()
    private val songRepository = SongRepository()
    private val notificationRepository = NotificationRepository()
    private val nextMatchRepository = NextMatchRepository()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _resultMessage = MutableStateFlow<Pair<Boolean, String>?>(null)
    val resultMessage: StateFlow<Pair<Boolean, String>?> = _resultMessage

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users

    private val _nextMatch = MutableStateFlow<com.uvijekzedni.app.data.model.NextMatch?>(null)
    val nextMatch: StateFlow<com.uvijekzedni.app.data.model.NextMatch?> = _nextMatch

    fun fetchUsers() {
        viewModelScope.launch {
            _isLoading.value = true
            val result = authRepository.getAllUsers()
            if (result.isSuccess) {
                _users.value = result.getOrDefault(emptyList())
            }
            _isLoading.value = false
        }
    }

    fun deleteUser(uid: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = authRepository.deleteUser(uid)
            if (result.isSuccess) {
                _users.value = _users.value.filter { it.uid != uid }
                _resultMessage.value = Pair(true, "Korisnik uspješno obrisan!")
            } else {
                _resultMessage.value = Pair(false, "Greška pri brisanju korisnika")
            }
            _isLoading.value = false
        }
    }

    fun fetchNextMatch() {
        viewModelScope.launch {
            _nextMatch.value = nextMatchRepository.getNextMatch()
        }
    }

    fun createUser(email: String, password: String, displayName: String, role: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = authRepository.createUser(email, password, displayName, role)
            _resultMessage.value = if (result.isSuccess)
                Pair(true, "Korisnik '$displayName' uspješno kreiran!")
            else
                Pair(false, result.exceptionOrNull()?.message ?: "Greška pri kreiranju korisnika")
            _isLoading.value = false
        }
    }

    fun createPost(title: String, content: String, imageBytes: ByteArray?, authorName: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = postRepository.createPost(title, content, imageBytes, authorName)
            _resultMessage.value = if (result.isSuccess)
                Pair(true, "Objava uspješno objavljena!")
            else
                Pair(false, result.exceptionOrNull()?.message ?: "Greška pri objavljivanju")
            _isLoading.value = false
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
            _isLoading.value = true
            val result = mediaRepository.uploadMedia(uri, title, type, uploaderName, contentResolver)
            _resultMessage.value = if (result.isSuccess)
                Pair(true, "Medij uspješno učitan!")
            else
                Pair(false, result.exceptionOrNull()?.message ?: "Greška pri učitavanju")
            _isLoading.value = false
        }
    }

    fun uploadSong(uri: Uri, title: String, artist: String, contentResolver: ContentResolver) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = songRepository.uploadSong(uri, title, artist, contentResolver)
            _resultMessage.value = if (result.isSuccess)
                Pair(true, "Pjesma uspješno dodana!")
            else
                Pair(false, result.exceptionOrNull()?.message ?: "Greška pri učitavanju pjesme")
            _isLoading.value = false
        }
    }

    fun createNotification(title: String, message: String, type: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = notificationRepository.createNotification(title, message, type)
            _resultMessage.value = if (result.isSuccess)
                Pair(true, "Obavijest poslana!")
            else
                Pair(false, result.exceptionOrNull()?.message ?: "Greška pri slanju")
            _isLoading.value = false
        }
    }

    fun updateNextMatch(opponent: String, location: String, dateTime: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = nextMatchRepository.updateNextMatch(opponent, location, dateTime)
            _resultMessage.value = if (result.isSuccess)
                Pair(true, "Podaci o utakmici ažurirani!")
            else
                Pair(false, result.exceptionOrNull()?.message ?: "Greška pri ažuriranju")
            _isLoading.value = false
        }
    }

    fun clearResult() { _resultMessage.value = null }
}
