package com.example.postify.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.postify.ui.screens.*
import com.example.postify.viewmodel.AuthViewModel
import com.example.postify.viewmodel.PostViewModel
import com.example.postify.viewmodel.ThemeViewModel
import com.google.firebase.auth.FirebaseAuth

// ── Route constants ──────────────────────────────────────────────────────────
object Routes {
    const val LOGIN     = "login"
    const val SIGNUP    = "signup"
    const val HOME      = "home"
    const val CREATE    = "create"
    const val PROFILE      = "profile"
    const val SETTINGS     = "settings"
    const val DEVELOPER    = "developer"
    const val VIEW_PROFILE = "view_profile/{userId}"
}

// ── Navigation graph ─────────────────────────────────────────────────────────
@Composable
fun PostifyNavGraph(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
    postViewModel: PostViewModel = viewModel(),
    themeViewModel: ThemeViewModel = viewModel()
) {
    val currentUser by authViewModel.userState.collectAsState()
    val startRoute = remember {
        if (FirebaseAuth.getInstance().currentUser != null) Routes.HOME else Routes.LOGIN
    }

    NavHost(
        navController  = navController,
        startDestination = startRoute,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,

                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },

                onGoToSignup = {
                    navController.navigate(Routes.SIGNUP)
                },

                onSkip = {   // ADD THIS
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.SIGNUP) {
            SignupScreen(
                authViewModel = authViewModel,
                onSignupSuccess = { navController.navigate(Routes.HOME) { popUpTo(Routes.LOGIN) { inclusive = true } } },
                onGoToLogin     = { navController.popBackStack() },
            )
        }

        composable(Routes.HOME) {
            HomeFeedScreen(
                navController = navController,
                postViewModel = postViewModel,
                authViewModel = authViewModel
            )
        }

        composable(Routes.CREATE) {
            CreatePostScreen(
                authViewModel = authViewModel,
                postViewModel = postViewModel,
                onPostSubmitted = { navController.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = true } } },
                onBack          = { navController.popBackStack() },
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                navController = navController,
                authViewModel = authViewModel,
                postViewModel = postViewModel
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                navController = navController,
                authViewModel = authViewModel,
                postViewModel = postViewModel,
                themeViewModel = themeViewModel
            )
        }

        composable(Routes.DEVELOPER) {
            DeveloperDetailsScreen(
                navController = navController
            )
        }

        composable(
            route = Routes.VIEW_PROFILE,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            ViewProfileScreen(
                navController = navController,
                userId        = userId,
                postViewModel = postViewModel,
                authViewModel = authViewModel
            )
        }
    }
}
