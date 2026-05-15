package com.example.postify.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.postify.ui.components.PostifyTextField
import com.example.postify.ui.components.PremiumUpgradeModal
import com.example.postify.ui.theme.*
import com.example.postify.viewmodel.AuthViewModel
import com.example.postify.viewmodel.PostViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    authViewModel: AuthViewModel,
    postViewModel: PostViewModel,
    onPostSubmitted: () -> Unit,
    onBack         : () -> Unit,
) {
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    var caption  by remember { mutableStateOf("") }
    var showPremiumModal by remember { mutableStateOf(false) }
    
    val currentUser by authViewModel.userState.collectAsState()
    val isLoading by postViewModel.isLoading.collectAsState()
    val error by postViewModel.error.collectAsState()

    if (showPremiumModal) {
        PremiumUpgradeModal(
            onDismiss = { 
                showPremiumModal = false
                onBack() // Return to home screen as requested
            },
            onUpgrade = {
                showPremiumModal = false
                currentUser?.let { user ->
                    postViewModel.togglePremium(user.userId, true) {
                        authViewModel.refreshUser()
                    }
                }
            }
        )
    }

    // Image picker launcher
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? -> 
        if (uri != null) {
            imageUri = uri
            postViewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
                title = {
                    Text(
                        "Create Post",
                        fontWeight = FontWeight.SemiBold,
                        fontSize   = 18.sp,
                        color      = MaterialTheme.colorScheme.onSurface,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            // Image preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Gray50)
                    .border(
                        width = 1.dp,
                        color = Gray200,
                        shape = RoundedCornerShape(12.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (imageUri != null) {
                    AsyncImage(
                        model              = imageUri,
                        contentDescription = "Selected image",
                        modifier           = Modifier.fillMaxSize(),
                        contentScale       = ContentScale.Crop,
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector        = Icons.Filled.Upload,
                            contentDescription = null,
                            tint               = Gray400,
                            modifier           = Modifier.size(48.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Upload an image", color = Gray500)
                    }
                }
            }

            OutlinedButton(
                onClick  = { launcher.launch("image/*") },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.outlinedButtonColors(contentColor = PostifyBlue),
            ) {
                Text("Choose Image", fontWeight = FontWeight.Medium)
            }

            Text("Caption", fontWeight = FontWeight.Medium, color = Gray700, fontSize = 14.sp)
            PostifyTextField(
                value         = caption,
                onValueChange = { caption = it },
                placeholder   = "Write a caption...",
                singleLine    = false,
                minLines      = 3,
                maxLines      = 6,
                modifier      = Modifier.fillMaxWidth()
            )
            
            if (error != null) {
                Text(text = error!!, color = Red500, fontSize = 14.sp)
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick  = {
                    postViewModel.uploadPost(
                        imageUri = imageUri,
                        caption = caption,
                        user = currentUser,
                        onLimitReached = { showPremiumModal = true },
                        onSuccess = {
                            authViewModel.refreshUser()
                            onPostSubmitted()
                        }
                    )
                },
                enabled  = imageUri != null && !isLoading && currentUser != null && caption.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = PostifyBlue),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = White, modifier = Modifier.size(24.dp))
                } else {
                    Text("Post", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
