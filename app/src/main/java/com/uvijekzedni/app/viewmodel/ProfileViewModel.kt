package com.uvijekzedni.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.uvijekzedni.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository(application)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _updateResult = MutableStateFlow<Pair<Boolean, String>?>(null)
    val updateResult: StateFlow<Pair<Boolean, String>?> = _updateResult

    fun updateProfile(displayName: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.updateUserProfile(displayName)
            _updateResult.value = if (result.isSuccess) {
                Pair(true, "Profil uspješno ažuriran!")
            } else {
                Pair(false, result.exceptionOrNull()?.message ?: "Greška pri ažuriranju")
            }
            _isLoading.value = false
        }
    }

    fun uploadProfileImage(imageBytes: ByteArray) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.uploadProfileImage(imageBytes)
            _updateResult.value = if (result.isSuccess) {
                Pair(true, "Profilna slika uspješno postavljena!")
            } else {
                Pair(false, result.exceptionOrNull()?.message ?: "Greška pri učitavanju slike")
            }
            _isLoading.value = false
        }
    }

    fun changePassword(newPassword: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.updatePassword(newPassword)
            _updateResult.value = if (result.isSuccess) {
                Pair(true, "Lozinka uspješno promijenjena!")
            } else {
                Pair(false, result.exceptionOrNull()?.message ?: "Greška pri promjeni lozinke")
            }
            _isLoading.value = false
        }
    }

    fun clearResult() {
        _updateResult.value = null
    }
}
