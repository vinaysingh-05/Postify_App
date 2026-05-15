package com.example.postify.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.postify.data.Post
import com.example.postify.data.User
import com.example.postify.data.PostifyRepository
import com.example.postify.ui.theme.*
import com.example.postify.viewmodel.AuthViewModel
import com.example.postify.viewmodel.PostViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewProfileScreen(
    navController: NavController,
    userId       : String,
    postViewModel: PostViewModel,
    authViewModel: AuthViewModel
) {
    var otherUser by remember { mutableStateOf<User?>(null) }
    val posts by postViewModel.userPosts.collectAsState()
    val isLoading by postViewModel.isLoading.collectAsState()
    val repository = remember { PostifyRepository() }

    val totalLikesCalculated = remember(posts) { posts.sumOf { it.likes } }
    val totalPostsCalculated = remember(posts) { posts.size }

    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            otherUser = repository.getUserData(userId)
            postViewModel.fetchUserPosts(userId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text(otherUser?.username ?: "Profile", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
        ) {
            // ── Profile header ────────────────────────────────────────────
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier            = Modifier.fillMaxWidth(),
            ) {
                AsyncImage(
                    model              = if (otherUser?.profileImageUrl?.isNotEmpty() == true) otherUser?.profileImageUrl else "https://api.dicebear.com/7.x/avataaars/svg?seed=${otherUser?.username ?: "User"}",
                    contentDescription = "Avatar",
                    modifier           = Modifier
                        .size(96.dp)
                        .clip(CircleShape),
                    contentScale       = ContentScale.Crop,
                )
                Spacer(Modifier.height(12.dp))
                Text(otherUser?.username ?: "", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                if (otherUser?.bio?.isNotEmpty() == true) {
                    Text(
                        otherUser?.bio ?: "",
                        fontSize = 14.sp,
                        color = Gray500,
                        modifier = Modifier.padding(horizontal = 32.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
                Spacer(Modifier.height(16.dp))

                // Stats row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(48.dp),
                    verticalAlignment     = Alignment.CenterVertically,
                ) {
                    StatItem(label = "Posts", value = totalPostsCalculated.toString())
                    StatItem(label = "Likes", value = totalLikesCalculated.toString())
                }
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider(color = Gray200.copy(alpha = 0.5f))
            Spacer(Modifier.height(16.dp))

            Text("Posts", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))

            // ── Posts grid ────────────────────────────────────────────────
            if (isLoading && posts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            } else if (posts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No posts yet", color = Gray500)
                }
            } else {
                LazyVerticalGrid(
                    columns            = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement   = Arrangement.spacedBy(4.dp),
                    modifier           = Modifier.fillMaxSize(),
                ) {
                    items(posts, key = { it.postId }) { post ->
                        ProfilePostTile(post = post)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(label, fontSize = 12.sp, color = Gray500)
    }
}

@Composable
private fun ProfilePostTile(post: Post) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(8.dp)),
    ) {
        AsyncImage(
            model              = post.imageUrl,
            contentDescription = "Post",
            modifier           = Modifier.fillMaxSize(),
            contentScale       = ContentScale.Crop,
        )
    }
}
