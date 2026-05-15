package com.example.postify.data

import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class User(
    val userId: String = "",
    val email: String = "",
    val username: String = "",
    val bio: String = "",
    val profileImageUrl: String = "",
    val totalPosts: Int = 0,
    val totalLikes: Int = 0,
    val isPremium: Boolean = false,
    val dailyPostCount: Int = 0, // Legacy, can be kept for compatibility
    val lastPostDate: String = "", // Legacy
    val postingLocked: Boolean = false
)

@IgnoreExtraProperties
data class Post(
    val postId: String = "",
    val userId: String = "",
    val username: String = "",
    val userProfileImageUrl: String = "",
    val imageUrl: String = "",
    val caption: String = "",
    val likes: Int = 0,
    val likedBy: List<String> = emptyList(),
    val timestamp: Any? = null
)
