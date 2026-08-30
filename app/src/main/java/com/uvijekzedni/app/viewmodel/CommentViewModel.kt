package com.uvijekzedni.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uvijekzedni.app.data.model.Comment
import com.uvijekzedni.app.data.model.Post
import com.uvijekzedni.app.data.model.User
import com.uvijekzedni.app.data.repository.CommentRepository
import com.uvijekzedni.app.data.repository.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CommentViewModel : ViewModel() {
    private val repository = CommentRepository()
    private val postRepository = PostRepository()

    private val _comments = MutableStateFlow<List<Comment>>(emptyList())
    val comments: StateFlow<List<Comment>> = _comments

    private val _post = MutableStateFlow<Post?>(null)
    val post: StateFlow<Post?> = _post

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadComments(postId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            
            // Load Post details
            _post.value = postRepository.getPostById(postId)
            
            // Load Comments
            repository.getComments(postId).collect { list ->
                _comments.value = list
                _isLoading.value = false
                
                // Sync count back to post if needed (Self-healing)
                if (_post.value?.commentCount != list.size) {
                    postRepository.updateCommentCount(postId, list.size)
                }
            }
        }
    }

    fun addComment(postId: String, user: User, content: String) {
        if (content.isBlank()) return
        
        viewModelScope.launch {
            val comment = Comment(
                userId = user.uid,
                userName = user.displayName.ifBlank { "Navijač" },
                userPhotoUrl = user.photoUrl,
                content = content.trim()
            )
            repository.addComment(postId, comment)
        }
    }

    fun deleteComment(postId: String, commentId: String) {
        viewModelScope.launch {
            repository.deleteComment(postId, commentId)
        }
    }
}
