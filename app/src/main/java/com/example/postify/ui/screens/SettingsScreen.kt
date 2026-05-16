package com.example.postify.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.example.postify.navigation.Routes
import com.example.postify.ui.components.PostifyTextField
import com.example.postify.ui.theme.*
import com.example.postify.viewmodel.AuthViewModel
import com.example.postify.viewmodel.ThemeViewModel
import com.example.postify.viewmodel.AppTheme
import com.example.postify.viewmodel.PostViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    postViewModel: PostViewModel,
    themeViewModel: ThemeViewModel
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val currentUser by authViewModel.userState.collectAsState()
    val isLoading by authViewModel.isLoading.collectAsState()

    var username by remember { mutableStateOf(currentUser?.username ?: "") }
    var bio by remember { mutableStateOf(currentUser?.bio ?: "") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    // Dialog states
    var showPricingDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }
    var showComplaintDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUri = uri
        }
    }

    LaunchedEffect(Unit) {
        authViewModel.refreshUser()
    }

    // Update local state when user is loaded
    LaunchedEffect(currentUser) {
        currentUser?.let {
            username = it.username
            bio = it.bio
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
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))

            // ── Profile Picture Edit ───────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clickable { launcher.launch("image/*") },
                contentAlignment = Alignment.BottomEnd
            ) {
                AsyncImage(
                    model = imageUri ?: (if (currentUser?.profileImageUrl?.isNotEmpty() == true) currentUser?.profileImageUrl else "https://api.dicebear.com/7.x/avataaars/svg?seed=${currentUser?.username ?: "User"}"),
                    contentDescription = "Profile Picture",
                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = CircleShape,
                    color = PostifyBlue,
                    shadowElevation = 4.dp
                ) {
                    Icon(Icons.Default.CameraAlt, "Change", tint = White, modifier = Modifier.padding(6.dp))
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Edit Profile Fields ────────────────────────────────────────
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Username", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                PostifyTextField(value = username, onValueChange = { username = it }, placeholder = "Username")

                Text("Bio", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                PostifyTextField(value = bio, onValueChange = { bio = it }, placeholder = "Bio...", singleLine = false, minLines = 3)
            }

            Spacer(Modifier.height(32.dp))

            // ── Premium Section ────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = PostifyBlue)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (currentUser?.isPremium == true) "Postify Prime Active" else "Postify Free Plan",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (currentUser?.isPremium == true) "You have unlimited access to all features." else "You are currently limited to 2 posts per day.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { showPricingDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PostifyBlue),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (currentUser?.isPremium == true) "View Plan Details" else "Upgrade to Prime", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider(color = Gray200.copy(alpha = 0.5f))

            // ── Appearance Section ─────────────────────────────────────────
            Text(
                text = "Appearance",
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = PostifyBlue
            )
            val currentAppTheme by themeViewModel.currentTheme.collectAsState()
            ListItem(
                headlineContent = { Text("Dark Mode", fontWeight = FontWeight.Medium) },
                leadingContent = { Icon(Icons.Default.Palette, null, tint = PostifyBlue) },
                trailingContent = {
                    Switch(
                        checked = currentAppTheme == AppTheme.DARK,
                        onCheckedChange = { themeViewModel.toggleTheme() }
                    )
                },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
            )
            HorizontalDivider(color = Gray200.copy(alpha = 0.5f))

            // ── Official Website Card ──────────────────────────────────────
            Spacer(Modifier.height(16.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { uriHandler.openUri("https://vinaysingh-05.github.io/Postify-App-Website/") }
                    .border(1.dp, PostifyBlue.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = PostifyBlue.copy(alpha = 0.1f)
                    ) {
                        Icon(Icons.Default.Language, null, modifier = Modifier.padding(8.dp), tint = PostifyBlue)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text("Official Website", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Explore the full Postify experience", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Gray400)
                }
            }

            Spacer(Modifier.height(24.dp))
            HorizontalDivider(color = Gray200.copy(alpha = 0.5f))

            // ── New Sections Added ─────────────────────────────────────────
            SettingsRow(icon = Icons.Default.Help, title = "Help & Support", onClick = { showHelpDialog = true })
            SettingsRow(icon = Icons.Default.Report, title = "Report a Problem", onClick = { showComplaintDialog = true })
            SettingsRow(icon = Icons.Default.PrivacyTip, title = "Privacy Policy", onClick = { showPrivacyDialog = true })
            SettingsRow(icon = Icons.Default.Description, title = "Terms & Conditions", onClick = { showTermsDialog = true })

            Spacer(Modifier.height(24.dp))
            HorizontalDivider(color = Gray200.copy(alpha = 0.5f))

            // ── Other Options ──────────────────────────────────────────────
            SettingsRow(icon = Icons.Default.Info, title = "About Developer", onClick = { navController.navigate(Routes.DEVELOPER) })

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    authViewModel.updateProfile(username, bio, imageUri) {
                        authViewModel.refreshUser()
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PostifyBlue),
                enabled = !isLoading
            ) {
                Text("Save Changes", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))

            OutlinedButton(
                onClick = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Red500)
            ) {
                Text("Logout", fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(40.dp))
        }
    }

    // ── Dialogs ───────────────────────────────────────────────────────────

    if (showPricingDialog) {
        PricingDialog(
            isPremium = currentUser?.isPremium == true,
            onDismiss = { showPricingDialog = false },
            onUpgrade = {
                currentUser?.let { user ->
                    postViewModel.togglePremium(user.userId, true) {
                        authViewModel.refreshUser()
                        showPricingDialog = false
                    }
                }
            },
            onDowngrade = {
                currentUser?.let { user ->
                    postViewModel.togglePremium(user.userId, false) {
                        authViewModel.refreshUser()
                        showPricingDialog = false
                    }
                }
            }
        )
    }

    if (showPrivacyDialog) {
        LegalDialog(
            title = "Privacy Policy",
            content = """
                Welcome to Postify. Your privacy is paramount.
                
                1. Data Protection: We utilize industry-standard encryption to protect your personal data.
                2. Image Privacy: Your uploaded images are stored securely in Firebase Storage and are only accessible through your account and the feed.
                3. Account Security: We recommend using strong passwords and never sharing your credentials.
                4. No Sharing: Postify does not share, sell, or rent your data to any third-party advertisers.
                5. Secure Storage: All metadata and user details are hosted on Firebase Firestore, protected by Google's security protocols.
                6. Content Control: You have full control over your content. Deleting a post removes it permanently from our servers.
            """.trimIndent(),
            onDismiss = { showPrivacyDialog = false }
        )
    }

    if (showTermsDialog) {
        LegalDialog(
            title = "Terms & Conditions",
            content = """
                By using Postify, you agree to the following:
                
                1. Guidelines: Users must not upload harmful, illegal, or sexually explicit content.
                2. Community: Respect other users. No bullying, harassment, or hate speech.
                3. No Spam: Do not use automated systems to post content or spam the platform.
                4. Moderation: Postify reserves the right to remove content that violates our policies.
                5. Premium Plans: Postify Prime features are non-transferable and subject to our billing policies.
                6. Responsibility: You are solely responsible for the content you upload and its consequences.
            """.trimIndent(),
            onDismiss = { showTermsDialog = false }
        )
    }

    if (showComplaintDialog) {
        ComplaintDialog(
            onDismiss = { showComplaintDialog = false },
            onSubmit = { subject, message ->
                currentUser?.let { user ->
                    postViewModel.submitComplaint(user.userId, subject, message) {
                        showComplaintDialog = false
                        Toast.makeText(context, "Complaint submitted successfully!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }

    if (showHelpDialog) {
        HelpSupportDialog(onDismiss = { showHelpDialog = false })
    }
}

@Composable
private fun PricingDialog(isPremium: Boolean, onDismiss: () -> Unit, onUpgrade: () -> Unit, onDowngrade: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {},
        title = { 
            Text(
                "Choose Your Peaceful Experience", 
                fontWeight = FontWeight.Black, 
                fontSize = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            ) 
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                // FREE PLAN
                PlanCard(
                    title = "FREE PLAN",
                    price = "$0",
                    features = listOf("Upload only 2 posts/images", "Basic profile", "Limited access"),
                    isActive = !isPremium,
                    buttonText = "Start Free",
                    onClick = onDismiss
                )

                // PREMIUM MONTHLY
                PlanCard(
                    title = "PREMIUM MONTHLY",
                    price = "$0.60/month",
                    features = listOf("Upload up to 10 posts/images", "HD uploads", "Premium themes", "Better profile customization", "Early access features"),
                    isActive = false,
                    badge = "Most Popular",
                    buttonText = "Upgrade Now",
                    onClick = onUpgrade,
                    isGlowing = true
                )

                // LIFETIME OFFER
                PlanCard(
                    title = "LIFETIME OFFER",
                    price = "$12 / 3 Years",
                    features = listOf("Unlimited posting", "Verified badge", "AI positive captions", "Future premium access", "All themes unlocked", "Exclusive animations"),
                    isActive = isPremium,
                    buttonText = "Get Lifetime Access",
                    onClick = onUpgrade,
                    accentColor = Color(0xFF00FFFF) // Cyan glow
                )
                
                if (isPremium) {
                    OutlinedButton(
                        onClick = onDowngrade, 
                        modifier = Modifier.fillMaxWidth(),
                        border = borderStroke(1.dp, Red500)
                    ) {
                        Text("Downgrade to Free (Debug)", color = Red500)
                    }
                }
            }
        },
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.padding(16.dp)
    )
}

@Composable
private fun PlanCard(
    title: String,
    price: String,
    features: List<String>,
    isActive: Boolean,
    buttonText: String,
    onClick: () -> Unit,
    badge: String? = null,
    isGlowing: Boolean = false,
    accentColor: Color = PostifyBlue
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isActive || isGlowing) 2.dp else 1.dp,
                color = if (isActive || isGlowing) accentColor else Gray200.copy(alpha = 0.3f),
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isGlowing) MaterialTheme.colorScheme.surface.copy(alpha = 0.9f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isGlowing) 8.dp else 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            if (badge != null) {
                Surface(
                    color = accentColor,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Text(
                        badge, 
                        fontSize = 10.sp, 
                        fontWeight = FontWeight.Bold, 
                        color = White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            
            Text(title, fontWeight = FontWeight.Black, fontSize = 14.sp, color = accentColor)
            Text(price, fontWeight = FontWeight.ExtraBold, fontSize = 28.sp)
            
            Spacer(Modifier.height(16.dp))
            
            features.forEach { feature ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(16.dp), tint = accentColor)
                    Spacer(Modifier.width(8.dp))
                    Text(feature, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            
            Spacer(Modifier.height(20.dp))
            
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = if (isActive) Gray400 else accentColor),
                shape = RoundedCornerShape(12.dp),
                enabled = !isActive
            ) {
                Text(buttonText, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun borderStroke(width: androidx.compose.ui.unit.Dp, color: Color) = 
    androidx.compose.foundation.BorderStroke(width, color)

@Composable
private fun LegalDialog(title: String, content: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Text(
                content,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Justify,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = PostifyBlue)
            }
        }
    )
}

@Composable
private fun ComplaintDialog(onDismiss: () -> Unit, onSubmit: (String, String) -> Unit) {
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Report a Problem", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PostifyTextField(value = subject, onValueChange = { subject = it }, placeholder = "Subject")
                PostifyTextField(value = message, onValueChange = { message = it }, placeholder = "Describe your issue...", singleLine = false, minLines = 5)
            }
        },
        confirmButton = {
            Button(onClick = { onSubmit(subject, message) }, colors = ButtonDefaults.buttonColors(containerColor = PostifyBlue)) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun HelpSupportDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Help & Support", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                Text("FAQ", fontWeight = FontWeight.Bold, color = PostifyBlue)
                Text("Q: How to delete a post?\nA: Go to profile and click the trash icon on the post.", fontSize = 13.sp)
                Text("Q: Post limit reset time?\nA: Limits reset every 24 hours.", fontSize = 13.sp)
                
                HorizontalDivider(color = Gray200.copy(alpha = 0.3f))
                
                Text("Contact Support", fontWeight = FontWeight.Bold, color = PostifyBlue)
                Text("Email: support@postify.com", fontSize = 13.sp)
                
                HorizontalDivider(color = Gray200.copy(alpha = 0.3f))
                
                Text("App Information", fontWeight = FontWeight.Bold, color = PostifyBlue)
                Text("Version: 1.2.0\nBuild: 2024.01", fontSize = 12.sp, color = Gray500)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text(title, fontWeight = FontWeight.Medium) },
        leadingContent = { Icon(icon, null, tint = PostifyBlue) },
        trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, modifier = Modifier.size(20.dp), tint = Gray400) },
        modifier = Modifier.clickable { onClick() },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
    HorizontalDivider(color = Gray200.copy(alpha = 0.5f))
}
