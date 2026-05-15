package com.example.postify.data

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import com.google.firebase.firestore.FieldValue

class PostifyRepository {

    private val firestore by lazy { FirebaseFirestore.getInstance() }
    private val storage by lazy { FirebaseStorage.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { firestore }

    // 🔥 LIVE FEED
    fun getLivePosts(): Flow<List<Post>> = callbackFlow {
        val listener = firestore.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val posts = snapshot?.toObjects(Post::class.java)?.mapIndexed { index, post ->
                    if (post.postId.isBlank()) post.copy(postId = snapshot.documents[index].id) else post
                } ?: emptyList()
                trySend(posts)
            }
        awaitClose { listener.remove() }
    }

    // 🔥 USER
    suspend fun getUserData(uid: String): User? {
        val doc = db.collection("users").document(uid).get().await()
        return doc.toObject(User::class.java)
    }

    suspend fun createOrUpdateUser(user: User) {
        db.collection("users").document(user.userId).set(user)
    }

    suspend fun updateUserProfile(userId: String, username: String, bio: String, profileImageUrl: String) {
        val updates = mutableMapOf<String, Any>(
            "username" to username,
            "bio" to bio
        )
        if (profileImageUrl.isNotEmpty()) {
            updates["profileImageUrl"] = profileImageUrl
        }
        db.collection("users").document(userId).update(updates).await()
    }

    suspend fun getAllPosts(): List<Post> {
        val snapshot = firestore.collection("posts")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .await()
        
        return snapshot.documents.map { doc ->
            val post = doc.toObject(Post::class.java)!!
            if (post.postId.isBlank()) post.copy(postId = doc.id) else post
        }
    }

    suspend fun getUserPosts(userId: String): List<Post> {
        val snapshot = firestore.collection("posts")
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .await()

        return snapshot.documents.map { doc ->
            val post = doc.toObject(Post::class.java)!!
            if (post.postId.isBlank()) post.copy(postId = doc.id) else post
        }
    }

    // 🔥 UPLOAD POST
    suspend fun uploadPost(imageUri: Uri, caption: String, user: User) {
        // PERMANENT LOCK CHECK
        if (user.postingLocked && !user.isPremium) {
            throw Exception("Posting is locked. Upgrade to Prime.")
        }

        val postId = UUID.randomUUID().toString()
        val imageRef = storage.reference.child("images/posts/$postId.jpg")

        try {
            imageRef.putFile(imageUri).await()
            val downloadUrl = imageRef.downloadUrl.await()
            val cleanImageUrl = downloadUrl.toString()

            val postData = hashMapOf(
                "postId" to postId,
                "userId" to user.userId,
                "username" to user.username,
                "userProfileImageUrl" to user.profileImageUrl,
                "imageUrl" to cleanImageUrl,
                "caption" to caption,
                "likes" to 0,
                "likedBy" to emptyList<String>(),
                "timestamp" to FieldValue.serverTimestamp()
            )

            firestore.collection("posts")
                .document(postId)
                .set(postData)
                .await()

            // Update user post counts and lock logic
            val userRef = firestore.collection("users").document(user.userId)
            
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(userRef)
                val newTotalPosts = (snapshot.getLong("totalPosts") ?: 0) + 1
                val isPremium = snapshot.getBoolean("isPremium") ?: false

                transaction.update(userRef, "totalPosts", newTotalPosts)
                
                // PERMANENT LOCK RULE: If total posts >= 2 and not premium, lock account
                if (newTotalPosts >= 2 && !isPremium) {
                    transaction.update(userRef, "postingLocked", true)
                }
            }.await()
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun canUserPost(userId: String): Boolean {
        val doc = db.collection("users").document(userId).get().await()
        val user = doc.toObject(User::class.java) ?: return false
        
        if (user.isPremium) return true
        
        // Permanent lock if posts >= 2
        return !user.postingLocked && user.totalPosts < 2
    }

    suspend fun updatePremiumStatus(userId: String, isPremium: Boolean) {
        val updates = mapOf(
            "isPremium" to isPremium,
            "postingLocked" to !isPremium // Unlock if upgraded
        )
        db.collection("users").document(userId).update(updates).await()
    }

    // 🔥 COMPLAINTS
    suspend fun submitComplaint(userId: String, subject: String, message: String) {
        val complaintId = UUID.randomUUID().toString()
        val complaintData = hashMapOf(
            "complaintId" to complaintId,
            "userId" to userId,
            "subject" to subject,
            "message" to message,
            "timestamp" to FieldValue.serverTimestamp()
        )
        firestore.collection("complaints").document(complaintId).set(complaintData).await()
    }

    // 🔥 LIKE
    suspend fun likePost(post: Post, currentUserId: String) {
        val postRef = firestore.collection("posts").document(post.postId)
        firestore.runTransaction { transaction ->
            val snapshot = transaction.get(postRef)
            val likedBy = snapshot.get("likedBy") as? List<String> ?: emptyList()
            val isLiked = likedBy.contains(currentUserId)

            if (isLiked) {
                transaction.update(postRef, "likedBy", FieldValue.arrayRemove(currentUserId))
                transaction.update(postRef, "likes", FieldValue.increment(-1))
            } else {
                transaction.update(postRef, "likedBy", FieldValue.arrayUnion(currentUserId))
                transaction.update(postRef, "likes", FieldValue.increment(1))
            }
        }.await()
    }

    // 🔥 DELETE
    suspend fun deletePost(post: Post) {
        if (post.postId.isBlank()) return
        firestore.collection("posts").document(post.postId).delete().await()
        if (post.imageUrl.isNotEmpty()) {
            try {
                storage.getReferenceFromUrl(post.imageUrl).delete().await()
            } catch (e: Exception) {
            }
        }
    }
}
