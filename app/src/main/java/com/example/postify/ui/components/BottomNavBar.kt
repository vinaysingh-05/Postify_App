package com.example.postify.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.postify.navigation.Routes
import com.example.postify.ui.theme.Gray400
import com.example.postify.ui.theme.Indigo500

// ── Data class ────────────────────────────────────────────────────────────────

private data class NavItem(
    val label: String,
    val icon : ImageVector,
    val route: String,
)

private val navItems = listOf(
    NavItem("Home",    Icons.Filled.Home,    Routes.HOME),
    NavItem("Create",  Icons.Filled.AddBox,  Routes.CREATE),
    NavItem("Profile", Icons.Filled.Person,  Routes.PROFILE),
)

// ── Composable ────────────────────────────────────────────────────────────────

@Composable
fun BottomNavBar(navController: NavController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute   = backStackEntry?.destination?.route

    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        navItems.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick  = {
                    if (!selected) {
                        navController.navigate(item.route) {
                            popUpTo(Routes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState    = true
                        }
                    }
                },
                icon  = {
                    Icon(
                        imageVector        = item.icon,
                        contentDescription = item.label,
                        tint               = if (selected) Indigo500 else Gray400,
                    )
                },
                label = { Text(item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = Indigo500,
                    selectedTextColor   = Indigo500,
                    unselectedIconColor = Gray400,
                    unselectedTextColor = Gray400,
                    indicatorColor      = Indigo500.copy(alpha = 0.12f),
                ),
            )
        }
    }
}
