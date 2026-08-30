package com.uvijekzedni.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.uvijekzedni.app.data.model.User
import com.uvijekzedni.app.ui.theme.PrimaryBlue
import com.uvijekzedni.app.ui.theme.PrimaryBlueDark
import com.uvijekzedni.app.ui.theme.PrimaryBlueLight

data class AdminAction(
    val label: String,
    val icon: ImageVector,
    val route: String,
    val colorStart: Color,
    val colorEnd: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(currentUser: User, navController: NavController) {
    val actions = listOf(
        AdminAction("Popis članova",   Icons.Default.People,       "admin/manage_users", Color(0xFF1E3A8A), Color(0xFF3B82F6)),
        AdminAction("Upravljaj pjesmama", Icons.Default.LibraryMusic, "admin/manage_songs", Color(0xFF4527A0), Color(0xFF7E57C2)),
        AdminAction("Upravljaj kartom",  Icons.Default.Map,          "admin/manage_locations", Color(0xFF004D40), Color(0xFF26A69A)),
        AdminAction("Dodaj korisnika",  Icons.Default.PersonAdd,    "admin/create_user",  Color(0xFF1565C0), Color(0xFF0288D1)),
        AdminAction("Nova obavijest",    Icons.Default.NotificationsActive, "admin/create_notification", Color(0xFFC62828), Color(0xFFEF5350)),
        AdminAction("Slijedeća tekma",   Icons.Default.Event,        "admin/edit_next_match", Color(0xFF2E7D32), Color(0xFF66BB6A)),
        AdminAction("Nova objava",       Icons.Default.Newspaper,    "admin/create_post",  Color(0xFF1976D2), Color(0xFF42A5F5)),
        AdminAction("Dodaj medij",       Icons.Default.PhotoLibrary, "admin/upload_media", Color(0xFF0277BD), Color(0xFF29B6F6)),
        AdminAction("Dodaj pjesmu",      Icons.Default.MusicNote,    "admin/upload_song",  Color(0xFF01579B), Color(0xFF4FC3F7)),
        AdminAction("Dodaj lokaciju",    Icons.Default.LocationOn,   "admin/add_location", Color(0xFF003C8F), Color(0xFF1565C0))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin panel", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Natrag", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(PrimaryBlue, PrimaryBlueLight)))
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        "Dobrodošao, ${currentUser.displayName.ifBlank { "Admin" }}!",
                        style      = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color      = Color.White
                    )
                    Text(
                        "Upravljaj sadržajem aplikacije",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            LazyVerticalGrid(
                columns             = GridCells.Fixed(2),
                contentPadding      = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement   = Arrangement.spacedBy(12.dp),
                modifier            = Modifier.fillMaxSize()
            ) {
                items(actions) { action ->
                    AdminActionCard(action = action) {
                        navController.navigate(action.route)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminActionCard(action: AdminAction, onClick: () -> Unit) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape     = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(action.colorStart, action.colorEnd))),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector        = action.icon,
                    contentDescription = action.label,
                    tint               = Color.White,
                    modifier           = Modifier.size(40.dp)
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text       = action.label,
                    color      = Color.White,
                    fontWeight = FontWeight.Bold,
                    style      = MaterialTheme.typography.bodyMedium,
                    textAlign  = TextAlign.Center
                )
            }
        }
    }
}
