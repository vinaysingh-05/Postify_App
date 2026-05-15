package com.example.postify.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.postify.ui.components.PostifyTextField
import com.example.postify.ui.theme.Indigo500
import com.example.postify.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    onGoToSignup  : () -> Unit,
    onSkip: () -> Unit,   // ADD THIS
) {
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val isLoading by authViewModel.isLoading.collectAsState()
    val error by authViewModel.error.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.widthIn(max = 360.dp),
        ) {
            // Brand title
            Text(
                text = "Postify",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Indigo500,
                modifier = Modifier.padding(bottom = 16.dp),
            )

            // Email field
            PostifyTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = "Email",
            )

            // Password field
            PostifyTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = "Password",
                visualTransformation = PasswordVisualTransformation(),
            )

            if (error != null) {
                Text(
                    text = error!!,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(4.dp))

            // Login button
            Button(
                onClick = {
                    authViewModel.login(email, password, onLoginSuccess)
                },
                enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Indigo500),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text("Login", fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }

            // Sign-up link
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Don't have an account? ",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                TextButton(onClick = onGoToSignup, contentPadding = PaddingValues(0.dp)) {
                    Text("Sign up", color = Indigo500, fontWeight = FontWeight.Medium)
                }
            }

            // SKIP BUTTON (ADDED)
            TextButton(
                onClick = onSkip
            ) {
                Text("Skip for now", color = Indigo500)
            }
        }
    }
}