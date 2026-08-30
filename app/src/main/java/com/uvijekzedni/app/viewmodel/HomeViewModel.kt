package com.uvijekzedni.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uvijekzedni.app.data.model.NextMatch
import com.uvijekzedni.app.data.model.Post
import com.uvijekzedni.app.data.repository.NextMatchRepository
import com.uvijekzedni.app.data.repository.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val repository = PostRepository()
    private val nextMatchRepository = NextMatchRepository()

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts

    private val _nextMatch = MutableStateFlow<NextMatch?>(null)
    val nextMatch: StateFlow<NextMatch?> = _nextMatch

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        loadPosts()
        observeNextMatch()
    }

    private fun loadPosts() {
        viewModelScope.launch {
            repository.getPosts().collect { list ->
                _posts.value = list
                _isLoading.value = false
            }
        }
    }

    private fun observeNextMatch() {
        viewModelScope.launch {
            nextMatchRepository.getNextMatchFlow().collect { match ->
                _nextMatch.value = match
            }
        }
    }

    fun fetchNextMatch() {
        viewModelScope.launch {
            _nextMatch.value = nextMatchRepository.getNextMatch()
        }
    }

    fun toggleAttendance(userId: String) {
        viewModelScope.launch {
            nextMatchRepository.toggleAttendance(userId)
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch { repository.deletePost(postId) }
    }
}
