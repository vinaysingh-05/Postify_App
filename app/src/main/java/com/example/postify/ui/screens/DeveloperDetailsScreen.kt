package com.example.postify.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.postify.ui.components.BottomNavBar
import com.example.postify.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperDetailsScreen(navController: NavController) {
    val uriHandler = LocalUriHandler.current

    val githubLink = "https://github.com/vinaysingh-05/"
    val linkedinLink = "https://www.linkedin.com/in/vinay-kumar0805/"
    val emailAddress = "mailto:vk8964210@gmail.com"

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack, 
                            contentDescription = "Back", 
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                title = { Text("About App", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        bottomBar = { BottomNavBar(navController) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Removed 'P' icon surface
            
            Text("About Postify", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            
            Spacer(Modifier.height(16.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Welcome to Postify—a premium, real-time social platform. Experience seamless feed scrolling with custom pull-to-refresh animations, safe post deletion, and an interactive dual-theme mode designed to look stunning with our signature blue accents on both clean light backdrops and pure amoled dark canvases.\n\nOur mission is to provide a distraction-free environment for sharing moments. Postify leverages high-performance cloud infrastructure to ensure your posts are delivered instantly, while our minimalist design philosophy keeps the focus on what matters most: your content.\n\nBuilt with modern technologies like Jetpack Compose and Firebase, Postify ensures a secure and responsive experience for all users. We value your privacy and strive to build a positive community where creativity thrives.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 24.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            
            Spacer(Modifier.height(32.dp))

            Text("Contact Developer", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(16.dp))

            // Social Links Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SocialIcon(
                    icon = Icons.Default.Terminal,
                    label = "GitHub",
                    onClick = { uriHandler.openUri(githubLink) }
                )
                SocialIcon(
                    icon = Icons.Default.Language,
                    label = "LinkedIn",
                    onClick = { uriHandler.openUri(linkedinLink) }
                )
                SocialIcon(
                    icon = Icons.Default.Email,
                    label = "Email",
                    onClick = { uriHandler.openUri(emailAddress) }
                )
            }
            
            Spacer(Modifier.height(48.dp))
            
            Text("Postify v1.0.0", fontSize = 12.sp, color = Gray400)
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun SocialIcon(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.size(50.dp),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        shape = CircleShape,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            modifier = Modifier.size(24.dp)
        )
    }
}
