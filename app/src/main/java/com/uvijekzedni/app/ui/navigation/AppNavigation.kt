package com.uvijekzedni.app.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import coil.compose.AsyncImage
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.uvijekzedni.app.R
import com.uvijekzedni.app.ui.screens.admin.AddLocationScreen
import com.uvijekzedni.app.ui.screens.admin.AdminDashboardScreen
import com.uvijekzedni.app.ui.screens.admin.CreateNotificationScreen
import com.uvijekzedni.app.ui.screens.admin.CreatePostScreen
import com.uvijekzedni.app.ui.screens.admin.CreateUserScreen
import com.uvijekzedni.app.ui.screens.admin.EditNextMatchScreen
import com.uvijekzedni.app.ui.screens.admin.EditPostScreen
import com.uvijekzedni.app.ui.screens.admin.ManageLocationsScreen
import com.uvijekzedni.app.ui.screens.admin.ManageSongsScreen
import com.uvijekzedni.app.ui.screens.admin.ManageUsersScreen
import com.uvijekzedni.app.ui.screens.admin.UploadMediaScreen
import com.uvijekzedni.app.ui.screens.admin.UploadSongScreen
import com.uvijekzedni.app.ui.screens.auth.LoginScreen
import com.uvijekzedni.app.ui.screens.home.CommentsScreen
import com.uvijekzedni.app.ui.screens.home.HomeScreen
import com.uvijekzedni.app.ui.screens.home.NotificationsScreen
import com.uvijekzedni.app.ui.screens.map.MapScreen
import com.uvijekzedni.app.ui.screens.music.MusicScreen
import com.uvijekzedni.app.ui.screens.profile.ProfileScreen
import com.uvijekzedni.app.ui.theme.DarkBlue
import com.uvijekzedni.app.ui.theme.DeepBlack
import com.uvijekzedni.app.ui.theme.PrimaryBlue
import com.uvijekzedni.app.ui.theme.PureWhite
import com.uvijekzedni.app.viewmodel.AuthState
import com.uvijekzedni.app.viewmodel.AuthViewModel

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem("home",    "Vijesti", Icons.Default.Home),
    BottomNavItem("music",   "Pjesme",  Icons.Default.MusicNote),
    BottomNavItem("map",     "Stadioni", Icons.Default.LocationOn),
    BottomNavItem("profile", "Profil",  Icons.Default.Person)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.authState.collectAsState()

    when (val state = authState) {
        is AuthState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        is AuthState.Unauthenticated, is AuthState.Error -> {
            LoginScreen(authViewModel = authViewModel)
        }
        is AuthState.Authenticated -> {
            val user = state.user
            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route ?: "home"
            
            val isMainTab = currentRoute in listOf("home", "music", "map", "profile")
            val showBackButton = !isMainTab

            Scaffold(
                topBar = {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = DeepBlack,
                        shadowElevation = if (currentRoute == "home") 8.dp else 0.dp
                    ) {
                        val headerModifier = if (currentRoute == "home") {
                            Modifier.background(Brush.verticalGradient(listOf(DarkBlue, DeepBlack)))
                        } else {
                            Modifier.background(DeepBlack)
                        }

                        Column(
                            modifier = headerModifier
                                .statusBarsPadding()
                                .padding(horizontal = 16.dp, vertical = if (currentRoute == "home") 16.dp else 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // LIJEVO: Natrag ili Obavijesti
                                if (showBackButton) {
                                    IconButton(onClick = { navController.popBackStack() }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Natrag", tint = PureWhite)
                                    }
                                } else {
                                    IconButton(onClick = { navController.navigate("notifications") }) {
                                        Icon(Icons.Default.Notifications, contentDescription = "Obavijesti", tint = PureWhite, modifier = Modifier.size(28.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.weight(1f))

                                // SREDINA: Naslov
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (currentRoute == "home") {
                                        Text(
                                            text = "UVIJEK ŽEDNI",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Black,
                                            color = PureWhite,
                                            letterSpacing = 2.sp
                                        )
                                        Text(
                                            text = "IVANOVAC",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = PrimaryBlue,
                                            letterSpacing = 4.sp
                                        )
                                    } else {
                                        Text(
                                            text = when {
                                                currentRoute == "music" -> "GLAZBA"
                                                currentRoute == "map" -> "STADIONI"
                                                currentRoute == "profile" -> "PROFIL"
                                                currentRoute == "notifications" -> "OBAVIJESTI"
                                                currentRoute == "admin" -> "ADMIN PANEL"
                                                currentRoute.startsWith("admin/") -> "ADMIN"
                                                else -> "UVIJEK ŽEDNI"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = PureWhite,
                                            letterSpacing = 1.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.weight(1f))
                                
                                // DESNO: Profil
                                val initials = user.displayName
                                    .split(" ")
                                    .filter { it.isNotBlank() }
                                    .take(2)
                                    .joinToString("") { it.firstOrNull()?.uppercase() ?: "" }
                                    .ifBlank { user.email.firstOrNull()?.uppercase() ?: "?" }

                                Surface(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clickable { navController.navigate("profile") },
                                    shape = CircleShape,
                                    color = DarkBlue,
                                    border = androidx.compose.foundation.BorderStroke(2.dp, PrimaryBlue)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (user.photoUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = user.photoUrl,
                                                contentDescription = "Profil",
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                            )
                                        } else {
                                            Text(
                                                text = initials,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = PureWhite
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                bottomBar = {
                    if (isMainTab) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 8.dp
                        ) {
                            val navBackStackEntryState by navController.currentBackStackEntryAsState()
                            val currentDestination = navBackStackEntryState?.destination
                            bottomNavItems.forEach { item ->
                                NavigationBarItem(
                                    icon  = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, style = MaterialTheme.typography.labelMedium) },
                                    selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor   = MaterialTheme.colorScheme.primary,
                                        selectedTextColor   = MaterialTheme.colorScheme.primary,
                                        indicatorColor      = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    onClick = {
                                        navController.navigate(item.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState    = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController    = navController,
                    startDestination = "home",
                    modifier         = Modifier.padding(innerPadding)
                ) {
                    composable("home") {
                        HomeScreen(currentUser = user, navController = navController)
                    }
                    composable("music") {
                        MusicScreen(currentUser = user, navController = navController)
                    }
                    composable("map") {
                        MapScreen(currentUser = user, navController = navController)
                    }
                    composable("profile") {
                        ProfileScreen(
                            currentUser  = user,
                            onLogout     = { authViewModel.logout() },
                            navController = navController
                        )
                    }
                    composable("notifications") {
                        NotificationsScreen(currentUser = user)
                    }
                    composable("comments/{postId}") { backStackEntry ->
                        val postId = backStackEntry.arguments?.getString("postId") ?: ""
                        CommentsScreen(postId = postId, currentUser = user)
                    }
                    composable("admin") {
                        AdminDashboardScreen(
                            currentUser   = user,
                            navController = navController
                        )
                    }
                    composable("admin/create_user") {
                        CreateUserScreen(onNavigateBack = { navController.popBackStack() })
                    }
                    composable("admin/manage_users") {
                        ManageUsersScreen(onNavigateBack = { navController.popBackStack() })
                    }
                    composable("admin/manage_songs") {
                        ManageSongsScreen(onNavigateBack = { navController.popBackStack() })
                    }
                    composable("admin/manage_locations") {
                        ManageLocationsScreen(onNavigateBack = { navController.popBackStack() })
                    }
                    composable("admin/create_notification") {
                        CreateNotificationScreen(onNavigateBack = { navController.popBackStack() })
                    }
                    composable("admin/edit_next_match") {
                        EditNextMatchScreen(onNavigateBack = { navController.popBackStack() })
                    }
                    composable("admin/create_post") {
                        CreatePostScreen(
                            currentUser   = user,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable("admin/edit_post/{postId}") { backStackEntry ->
                        val postId = backStackEntry.arguments?.getString("postId") ?: ""
                        EditPostScreen(
                            postId = postId,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable("admin/upload_media") {
                        UploadMediaScreen(
                            currentUser   = user,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                    composable("admin/upload_song") {
                        UploadSongScreen(onNavigateBack = { navController.popBackStack() })
                    }
                    composable("admin/add_location") {
                        AddLocationScreen(onNavigateBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}
