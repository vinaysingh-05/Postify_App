package com.example.postify.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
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
import com.example.postify.navigation.Routes
import com.example.postify.ui.components.BottomNavBar
import com.example.postify.ui.theme.*
import com.example.postify.viewmodel.AuthViewModel
import com.example.postify.viewmodel.PostViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    postViewModel: PostViewModel
) {
    val currentUser by authViewModel.userState.collectAsState()
    val posts by postViewModel.userPosts.collectAsState()
    val isLoading by postViewModel.isLoading.collectAsState()

    val totalLikesCalculated = remember(posts) { posts.sumOf { it.likes } }
    val totalPostsCalculated = remember(posts) { posts.size }

    LaunchedEffect(Unit) {
        authViewModel.refreshUser()
    }

    LaunchedEffect(currentUser) {
        currentUser?.let {
            postViewModel.fetchUserPosts(it.userId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Profile", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Routes.SETTINGS) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        bottomBar = { BottomNavBar(navController) },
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
                    model              = if (currentUser?.profileImageUrl?.isNotEmpty() == true) currentUser?.profileImageUrl else "https://api.dicebear.com/7.x/avataaars/svg?seed=${currentUser?.username ?: "User"}",
                    contentDescription = "Avatar",
                    modifier           = Modifier
                        .size(96.dp)
                        .clip(CircleShape),
                    contentScale       = ContentScale.Crop,
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(currentUser?.username ?: "", fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                    if (currentUser?.isPremium == true) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Prime User",
                            tint = PostifyBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (currentUser?.bio?.isNotEmpty() == true) {
                    Text(
                        currentUser?.bio ?: "",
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

            Text("My Posts", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))

            // ── Posts grid ────────────────────────────────────────────────
            if (isLoading && posts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Indigo500)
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
                        var showDeleteDialog by remember { mutableStateOf(false) }

                        if (showDeleteDialog) {
                            AlertDialog(
                                onDismissRequest = { showDeleteDialog = false },
                                title = { Text("Delete Post?") },
                                text = { Text("Are you sure you want to delete this post? This action cannot be undone.") },
                                confirmButton = {
                                    TextButton(onClick = {
                                        postViewModel.deletePost(post)
                                        showDeleteDialog = false
                                    }) {
                                        Text("Yes", color = Red500)
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showDeleteDialog = false }) {
                                        Text("No", color = Gray500)
                                    }
                                }
                            )
                        }

                        ProfilePostTile(
                            post     = post,
                            onDelete = { showDeleteDialog = true },
                        )
                    }
                }
            }
        }
    }
}

// ── Stat label/value widget ───────────────────────────────────────────────────

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(label, fontSize = 12.sp, color = Gray500)
    }
}

// ── Single grid tile with delete button ──────────────────────────────────────

@Composable
private fun ProfilePostTile(post: Post, onDelete: () -> Unit) {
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
        // Delete button
        IconButton(
            onClick  = onDelete,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(28.dp),
        ) {
            Icon(
                imageVector        = Icons.Filled.Delete,
                contentDescription = "Delete post",
                tint               = White,
                modifier           = Modifier.size(18.dp),
            )
        }
    }
}
