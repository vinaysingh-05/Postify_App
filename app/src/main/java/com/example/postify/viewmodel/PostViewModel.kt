package com.example.postify.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postify.data.Post
import com.example.postify.data.PostifyRepository
import com.example.postify.data.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PostViewModel : ViewModel() {
    private val repository = PostifyRepository()

    private val _feedPosts = MutableStateFlow<List<Post>>(emptyList())
    val feedPosts: StateFlow<List<Post>> = _feedPosts.asStateFlow()

    private val _userPosts = MutableStateFlow<List<Post>>(emptyList())
    val userPosts: StateFlow<List<Post>> = _userPosts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun fetchAllPosts() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = repository.getAllPosts()
                _feedPosts.value = result
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to fetch posts"
                _feedPosts.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun fetchUserPosts(userId: String) {
        if (userId.isBlank()) return
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = repository.getUserPosts(userId)
                _userPosts.value = result
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to fetch user posts"
                _userPosts.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun uploadPost(imageUri: Uri?, caption: String, user: User?, onLimitReached: () -> Unit, onSuccess: () -> Unit) {
        if (imageUri == null || user == null) {
            _error.value = "Missing image or user info"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val canPost = repository.canUserPost(user.userId)
                if (canPost) {
                    repository.uploadPost(imageUri, caption, user)
                    fetchAllPosts()
                    fetchUserPosts(user.userId)
                    onSuccess()
                } else {
                    onLimitReached()
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to upload post"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun togglePremium(userId: String, isPremium: Boolean, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.updatePremiumStatus(userId, isPremium)
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to update premium status"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun submitComplaint(userId: String, subject: String, message: String, onSuccess: () -> Unit) {
        if (subject.isBlank() || message.isBlank()) {
            _error.value = "Please fill in all fields"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.submitComplaint(userId, subject, message)
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to submit complaint"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun likePost(post: Post, userId: String) {
        if (userId.isBlank()) return
        viewModelScope.launch {
            try {
                repository.likePost(post, userId)
                fetchAllPosts() 
                fetchUserPosts(post.userId) 
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to like post"
            }
        }
    }

    fun deletePost(post: Post) {
        viewModelScope.launch {
            try {
                repository.deletePost(post)
                fetchAllPosts() 
                fetchUserPosts(post.userId)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to delete post"
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
