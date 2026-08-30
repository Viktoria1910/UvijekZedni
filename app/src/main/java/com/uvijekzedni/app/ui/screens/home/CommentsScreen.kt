package com.uvijekzedni.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.uvijekzedni.app.data.model.Comment
import com.uvijekzedni.app.data.model.Post
import com.uvijekzedni.app.data.model.User
import com.uvijekzedni.app.ui.theme.DarkBlue
import com.uvijekzedni.app.ui.theme.DeepBlack
import com.uvijekzedni.app.ui.theme.PrimaryBlue
import com.uvijekzedni.app.ui.theme.PureWhite
import com.uvijekzedni.app.viewmodel.CommentViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CommentsScreen(postId: String, currentUser: User) {
    val viewModel: CommentViewModel = viewModel()
    val comments by viewModel.comments.collectAsState()
    val post by viewModel.post.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var commentText by remember { mutableStateOf("") }

    LaunchedEffect(postId) {
        viewModel.loadComments(postId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
            .imePadding()
    ) {
        // Comments List + Post Header
        Box(modifier = Modifier.weight(1f)) {
            if (isLoading && post == null) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = PrimaryBlue)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Post Details Header
                    item {
                        post?.let { FullPostHeader(it) }
                    }

                    // Comment Count
                    item {
                        Text(
                            text = if (comments.isEmpty()) "KOMENTARI (0)" else "${comments.size} KOMENTARA",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black,
                            color = PrimaryBlue,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                    }

                    if (comments.isEmpty() && !isLoading) {
                        item {
                            Text(
                                "Još nema komentara. Budi prvi!",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }
                    } else {
                        items(comments, key = { it.id }) { comment ->
                            CommentItem(
                                comment = comment,
                                isAdmin = currentUser.role == "admin",
                                isOwnComment = comment.userId == currentUser.uid,
                                onDelete = { viewModel.deleteComment(postId, comment.id) }
                            )
                        }
                    }
                }
            }
        }

        // Input Field
        Surface(
            color = DarkBlue,
            tonalElevation = 8.dp,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    placeholder = { Text("Napiši komentar...", color = Color.Gray) },
                    modifier = Modifier.weight(1f),
                    maxLines = 3,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color.Gray
                    )
                )
                
                Spacer(Modifier.width(8.dp))
                
                IconButton(
                    onClick = {
                        viewModel.addComment(postId, currentUser, commentText)
                        commentText = ""
                    },
                    enabled = commentText.isNotBlank(),
                    modifier = Modifier.background(if (commentText.isNotBlank()) PrimaryBlue else Color.DarkGray, CircleShape)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Pošalji", tint = PureWhite)
                }
            }
        }
    }
}

@Composable
fun FullPostHeader(post: Post) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkBlue),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column {
            if (post.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = post.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentScale = ContentScale.Crop
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = post.title.uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = PureWhite
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.LightGray,
                    lineHeight = 20.sp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Objavio: ${post.authorName} • ${SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(post.createdAt))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun CommentItem(comment: Comment, isAdmin: Boolean, isOwnComment: Boolean, onDelete: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            modifier = Modifier.size(36.dp),
            shape = CircleShape,
            color = PrimaryBlue.copy(alpha = 0.1f)
        ) {
            if (comment.userPhotoUrl.isNotBlank()) {
                AsyncImage(
                    model = comment.userPhotoUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                }
            }
        }
        
        Spacer(Modifier.width(12.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Surface(
                color = DarkBlue,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = comment.userName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = PrimaryBlue
                    )
                    Text(
                        text = comment.content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = PureWhite
                    )
                }
            }
            Text(
                text = SimpleDateFormat("dd.MM. HH:mm", Locale.getDefault()).format(Date(comment.createdAt)),
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }
        
        if (isAdmin || isOwnComment) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Obriši", tint = Color.Gray, modifier = Modifier.size(18.dp))
            }
        }
    }
}
