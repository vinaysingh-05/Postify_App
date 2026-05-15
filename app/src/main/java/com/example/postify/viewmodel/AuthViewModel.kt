package com.example.postify.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postify.data.PostifyRepository
import com.example.postify.data.User
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val repository = PostifyRepository()

    private val _userState = MutableStateFlow<User?>(null)
    val userState: StateFlow<User?> = _userState.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        auth.currentUser?.let { firebaseUser ->
            fetchUserData(firebaseUser.uid)
        }
    }

    private fun fetchUserData(uid: String) {
        viewModelScope.launch {
            try {
                val user = repository.getUserData(uid)
                _userState.value = user
            } catch (e: Exception) {
                _error.value = "Failed to load user data"
            }
        }
    }

    fun refreshUser() {
        auth.currentUser?.uid?.let { fetchUserData(it) }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                result.user?.let { firebaseUser ->
                    val user = repository.getUserData(firebaseUser.uid)
                    _userState.value = user
                    onSuccess()
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Login failed"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun signup(email: String, password: String, username: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                result.user?.let { firebaseUser ->
                    val newUser = User(
                        userId = firebaseUser.uid,
                        email = email,
                        username = username
                    )
                    repository.createOrUpdateUser(newUser)
                    _userState.value = newUser
                    onSuccess()
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Signup failed"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun logout() {
        auth.signOut()
        _userState.value = null
    }

    fun updateProfile(username: String, bio: String, imageUri: android.net.Uri?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val userId = auth.currentUser?.uid ?: return@launch
                var imageUrl = _userState.value?.profileImageUrl ?: ""

                if (imageUri != null) {
                    val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance().reference
                        .child("profile_images/$userId.jpg")
                    storageRef.putFile(imageUri).await()
                    imageUrl = storageRef.downloadUrl.await().toString()
                }

                repository.updateUserProfile(userId, username, bio, imageUrl)
                fetchUserData(userId)
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to update profile"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
