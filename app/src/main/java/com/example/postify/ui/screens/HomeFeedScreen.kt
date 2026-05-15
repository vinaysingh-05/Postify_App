package com.example.postify.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.postify.data.Post
import com.example.postify.navigation.Routes
import com.example.postify.ui.components.BottomNavBar
import com.example.postify.ui.theme.*
import com.example.postify.viewmodel.AuthViewModel
import com.example.postify.viewmodel.PostViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFeedScreen(
    navController: NavController,
    postViewModel: PostViewModel,
    authViewModel: AuthViewModel
) {
    val posts by postViewModel.feedPosts.collectAsState()
    val isLoading by postViewModel.isLoading.collectAsState()
    val currentUser by authViewModel.userState.collectAsState()

    LaunchedEffect(Unit) {
        postViewModel.fetchAllPosts()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Postify", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        bottomBar = { BottomNavBar(navController) },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            // Instagram-style loading bar at the top
            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(2.dp).align(Alignment.TopCenter),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.Transparent
                )
            }

            if (posts.isEmpty() && !isLoading) {
                Text(
                    text = "No posts yet. Be the first to post!",
                    modifier = Modifier.align(Alignment.Center),
                    color = Gray500
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(posts, key = { it.postId.ifBlank { "post_${System.identityHashCode(it)}" } }) { post ->
                        PostCard(
                            post    = post,
                            currentUserId = currentUser?.userId ?: "",
                            onLike  = {
                                currentUser?.let { user ->
                                    postViewModel.likePost(post, user.userId)
                                }
                            },
                            onUserClick = { userId ->
                                if (userId == (currentUser?.userId ?: "")) {
                                    navController.navigate(Routes.PROFILE)
                                } else {
                                    navController.navigate(Routes.VIEW_PROFILE.replace("{userId}", userId))
                                }
                            }
                        )
                        HorizontalDivider(color = Gray200, thickness = 0.5.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun PostCard(post: Post, currentUserId: String, onLike: () -> Unit, onUserClick: (String) -> Unit) {
    val isLiked = post.likedBy.contains(currentUserId)
    
    // Animation state for the 1.2x pop effect
    var isLikedInternal by remember { mutableStateOf(isLiked) }
    LaunchedEffect(isLiked) {
        isLikedInternal = isLiked
    }

    val scale by animateFloatAsState(
        targetValue = if (isLikedInternal) 1.2f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "LikeAnimation"
    )

    var isPremium by remember { mutableStateOf(false) }
    val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
    
    LaunchedEffect(post.userId) {
        firestore.collection("users").document(post.userId).get().addOnSuccessListener { 
            isPremium = it.getBoolean("isPremium") ?: false
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.clickable { onUserClick(post.userId) }
        ) {
            AsyncImage(
                model = if (post.userProfileImageUrl.isNotEmpty()) post.userProfileImageUrl else "https://api.dicebear.com/7.x/avataaars/svg?seed=${post.username}",
                contentDescription = post.username,
                modifier = Modifier.size(40.dp).clip(CircleShape),
                contentScale = ContentScale.Crop,
            )
            Spacer(Modifier.width(12.dp))
            Text(post.username, fontWeight = FontWeight.Medium, color = Gray700)
            if (isPremium) {
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = "Prime User",
                    tint = PostifyBlue,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        AsyncImage(
            model = post.imageUrl,
            contentDescription = "Post",
            modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop,
        )
        if (post.caption.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(post.caption, color = Gray700)
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = {
                    isLikedInternal = !isLikedInternal
                    onLike()
                },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (isLiked) Red500 else Gray700,
                    modifier = Modifier.size(24.dp).scale(scale),
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(post.likes.toString(), fontWeight = FontWeight.Medium, color = Gray700, fontSize = 14.sp)
        }
    }
}
