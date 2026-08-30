package com.uvijekzedni.app.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.uvijekzedni.app.data.model.NextMatch
import com.uvijekzedni.app.data.model.Post
import com.uvijekzedni.app.data.model.User
import com.uvijekzedni.app.ui.theme.AccentBlue
import com.uvijekzedni.app.ui.theme.DarkBlue
import com.uvijekzedni.app.ui.theme.DeepBlack
import com.uvijekzedni.app.ui.theme.PrimaryBlue
import com.uvijekzedni.app.ui.theme.PureWhite
import com.uvijekzedni.app.viewmodel.HomeViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(currentUser: User, navController: NavController) {
    val viewModel: HomeViewModel = viewModel()
    val posts by viewModel.posts.collectAsState()
    val nextMatch by viewModel.nextMatch.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val isAdmin = currentUser.role == "admin"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        when {
            isLoading && posts.isEmpty() -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = PrimaryBlue
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    item {
                        NextMatchCard(
                            nextMatch = nextMatch,
                            isAdmin = isAdmin,
                            currentUserId = currentUser.uid,
                            onEditClick = { navController.navigate("admin/edit_next_match") },
                            onAttendClick = { viewModel.toggleAttendance(currentUser.uid) }
                        )
                    }

                    item {
                        Text(
                            text = "ZADNJE VIJESTI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = PureWhite,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    item {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(posts, key = { it.id }) { post ->
                                PostCard(
                                    post = post,
                                    isAdmin = isAdmin,
                                    onDelete = { viewModel.deletePost(post.id) },
                                    onCommentClick = { navController.navigate("comments/${post.id}") },
                                    onEditClick = { navController.navigate("admin/edit_post/${post.id}") }
                                )
                            }
                        }
                    }
                    
                    item { Spacer(modifier = Modifier.height(100.dp)) }
                }
            }
        }

        if (isAdmin) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SmallFloatingActionButton(
                    onClick = { navController.navigate("admin/create_notification") },
                    containerColor = Color(0xFFC62828),
                    contentColor = PureWhite
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = "Nova obavijest")
                }
                
                FloatingActionButton(
                    onClick = { navController.navigate("admin/create_post") },
                    containerColor = PrimaryBlue,
                    contentColor = PureWhite
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Nova objava")
                }
            }
        }
    }
}

@Composable
fun NextMatchCard(
    nextMatch: NextMatch?, 
    isAdmin: Boolean, 
    currentUserId: String,
    onEditClick: () -> Unit,
    onAttendClick: () -> Unit
) {
    val isAttending = nextMatch?.attendingUsers?.contains(currentUserId) == true
    val attendanceCount = nextMatch?.attendingUsers?.size ?: 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DarkBlue),
        border = BorderStroke(2.dp, if (isAttending) Color(0xFF4CAF50) else AccentBlue.copy(alpha = 0.8f)),
        elevation = CardDefaults.cardElevation(16.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = if (isAttending) 
                            listOf(DarkBlue, Color(0xFF1B5E20).copy(alpha = 0.2f))
                        else 
                            listOf(DarkBlue, Color(0xFF002855))
                    )
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SLJEDEĆA UTAKMICA",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    color = if (isAttending) Color(0xFF81C784) else AccentBlue,
                    letterSpacing = 1.sp
                )
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isAdmin) {
                        IconButton(onClick = onEditClick, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Edit, contentDescription = "Uredi", tint = AccentBlue, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                    }
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color.Red,
                        contentColor = Color.White
                    ) {
                        Text(
                            "LIVE",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Club Logos Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClubLogo(url = nextMatch?.homeLogoUrl, label = "DOMAĆIN")
                
                Text(
                    text = "VS",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = PureWhite
                )

                ClubLogo(url = nextMatch?.awayLogoUrl, label = "GOST")
            }

            Spacer(Modifier.height(24.dp))
            
            Text(
                text = nextMatch?.opponent?.uppercase() ?: "TRAŽI SE PROTIVNIK",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = PureWhite,
                letterSpacing = 1.sp
            )

            Spacer(Modifier.height(16.dp))
            
            HorizontalDivider(color = PureWhite.copy(alpha = 0.1f), thickness = 1.dp)

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = nextMatch?.dateTime?.uppercase() ?: "TBD",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = nextMatch?.location?.uppercase() ?: "TBD",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray
                        )
                    }
                }

                Button(
                    onClick = onAttendClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAttending) Color(0xFF2E7D32) else PrimaryBlue
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        if (isAttending) Icons.Default.CheckCircle else Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (isAttending) "DOLAZIM" else "IDEM!",
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp
                    )
                }
            }
            
            if (attendanceCount > 0) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (attendanceCount == 1) "1 navijač dolazi" else "$attendanceCount navijača dolazi",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isAttending) Color(0xFF81C784) else Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ClubLogo(url: String?, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(80.dp),
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.05f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            if (!url.isNullOrBlank()) {
                AsyncImage(
                    model = url,
                    contentDescription = label,
                    modifier = Modifier.fillMaxSize().padding(12.dp),
                    contentScale = ContentScale.Fit
                )
            } else {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.SportsSoccer, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
                }
            }
        }
    }
}

@Composable
fun PostCard(post: Post, isAdmin: Boolean, onDelete: () -> Unit, onCommentClick: () -> Unit, onEditClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(280.dp)
            .height(320.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkBlue),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (post.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = post.imageUrl,
                    contentDescription = post.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, DeepBlack.copy(alpha = 0.9f)),
                                startY = 300f
                            )
                        )
                )
            } else {
                Box(modifier = Modifier.fillMaxSize().background(DarkBlue))
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = post.title.uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
            }

            // Top Buttons Row
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Komentari gumb + Brojač
                Surface(
                    onClick = onCommentClick,
                    modifier = Modifier.height(32.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    contentColor = PureWhite
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ChatBubbleOutline, 
                            contentDescription = "Komentiraj", 
                            modifier = Modifier.size(16.dp),
                            tint = if (post.commentCount > 0) AccentBlue else PureWhite
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = (if (post.commentCount < 0) 0 else post.commentCount).toString(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (post.commentCount > 0) AccentBlue else PureWhite
                        )
                    }
                }

                if (isAdmin) {
                    IconButton(
                        onClick = onEditClick,
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Uredi", tint = AccentBlue, modifier = Modifier.size(18.dp))
                    }

                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Obriši", tint = Color.Red, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
