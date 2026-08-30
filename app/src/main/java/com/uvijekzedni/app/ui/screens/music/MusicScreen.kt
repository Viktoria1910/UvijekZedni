package com.uvijekzedni.app.ui.screens.music

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.navigation.NavController
import com.uvijekzedni.app.data.model.Song
import com.uvijekzedni.app.data.model.User
import com.uvijekzedni.app.ui.theme.DarkBlue
import com.uvijekzedni.app.ui.theme.DeepBlack
import com.uvijekzedni.app.ui.theme.PrimaryBlue
import com.uvijekzedni.app.ui.theme.PureWhite
import com.uvijekzedni.app.viewmodel.MusicViewModel
import kotlinx.coroutines.delay

@Composable
fun MusicScreen(currentUser: User, navController: NavController) {
    val viewModel: MusicViewModel = viewModel()
    val songs by viewModel.songs.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val currentSong by viewModel.currentSong.collectAsState()
    val isAdmin = currentUser.role == "admin"
    val context = LocalContext.current

    val exoPlayer = remember { ExoPlayer.Builder(context).build() }
    var isPlaying by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var currentPosition by remember { mutableStateOf("0:00") }
    var totalDuration by remember { mutableStateOf("0:00") }
    var searchQuery by remember { mutableStateOf("") }

    // Filter songs based on search
    val filteredSongs = remember(songs, searchQuery) {
        if (searchQuery.isBlank()) songs
        else songs.filter { 
            it.title.contains(searchQuery, ignoreCase = true) || 
            it.artist.contains(searchQuery, ignoreCase = true) 
        }
    }

    // Update player when song changes
    LaunchedEffect(currentSong) {
        currentSong?.let { song ->
            exoPlayer.setMediaItem(MediaItem.fromUri(song.url))
            exoPlayer.prepare()
            exoPlayer.play()
        }
    }

    // Player state listener
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Progress polling
    LaunchedEffect(Unit) {
        while (true) {
            val pos = exoPlayer.currentPosition
            val dur = exoPlayer.duration.takeIf { it > 0 } ?: 1L
            progress = pos.toFloat() / dur.toFloat()
            currentPosition = formatTime(pos)
            totalDuration = formatTime(dur)
            delay(500)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Pretraži pjesme...", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PrimaryBlue) },
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = Color.Gray.copy(alpha = 0.3f)
                )
            )

            Box(modifier = Modifier.weight(1f)) {
                when {
                    isLoading -> CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color    = PrimaryBlue
                    )
                    filteredSongs.isEmpty() -> Text(
                        if (searchQuery.isBlank()) "Nema pjesama još." else "Nema rezultata za '$searchQuery'",
                        modifier = Modifier.align(Alignment.Center),
                        color    = Color.Gray
                    )
                    else -> LazyColumn(
                        modifier       = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredSongs, key = { it.id }) { song ->
                            SongListItem(
                                song      = song,
                                isPlaying = currentSong?.id == song.id && isPlaying,
                                isSelected = currentSong?.id == song.id,
                                onClick   = {
                                    if (currentSong?.id == song.id) {
                                        if (isPlaying) exoPlayer.pause() else exoPlayer.play()
                                    } else {
                                        viewModel.playSong(song)
                                    }
                                }
                            )
                        }
                        // Space for mini player
                        if (currentSong != null) {
                            item { Spacer(modifier = Modifier.height(140.dp)) }
                        }
                    }
                }
            }

            // Mini Player
            if (currentSong != null) {
                MiniPlayer(
                    song            = currentSong!!,
                    isPlaying       = isPlaying,
                    progress        = progress,
                    currentPosition = currentPosition,
                    totalDuration   = totalDuration,
                    onPlayPause     = { if (isPlaying) exoPlayer.pause() else exoPlayer.play() },
                    onPrevious      = {
                        val idx = songs.indexOf(currentSong)
                        if (idx > 0) viewModel.playSong(songs[idx - 1])
                    },
                    onNext          = {
                        val idx = songs.indexOf(currentSong)
                        if (idx < songs.size - 1) viewModel.playSong(songs[idx + 1])
                    },
                    onSeek          = { fraction ->
                        val dur = exoPlayer.duration
                        if (dur > 0) exoPlayer.seekTo((dur * fraction).toLong())
                    }
                )
            }
        }

        // Admin FAB
        if (isAdmin) {
            FloatingActionButton(
                onClick = { navController.navigate("admin/upload_song") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .padding(bottom = if (currentSong != null) 140.dp else 0.dp),
                containerColor = PrimaryBlue,
                contentColor = PureWhite
            ) {
                Icon(Icons.Default.Add, contentDescription = "Dodaj pjesmu")
            }
        }
    }
}

@Composable
fun SongListItem(song: Song, isPlaying: Boolean, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape     = RoundedCornerShape(12.dp),
        colors    = CardDefaults.cardColors(
            containerColor = if (isSelected) PrimaryBlue.copy(alpha = 0.1f) else DarkBlue
        ),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue) else null
    ) {
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isPlaying) PrimaryBlue else Color.White.copy(alpha = 0.05f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = if (isPlaying) Icons.Default.Pause else Icons.Default.MusicNote,
                    contentDescription = null,
                    tint               = if (isPlaying) Color.White else PrimaryBlue,
                    modifier           = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = song.title,
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color      = if (isSelected) PrimaryBlue else PureWhite
                )
                Text(
                    text  = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun MiniPlayer(
    song: Song,
    isPlaying: Boolean,
    progress: Float,
    currentPosition: String,
    totalDuration: String,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Float) -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        colors    = CardDefaults.cardColors(containerColor = DarkBlue),
        border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = song.title,
                        style      = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color      = PureWhite,
                        maxLines   = 1
                    )
                    Text(
                        text  = song.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPrevious) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = "Prethodno", tint = PureWhite)
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(PrimaryBlue)
                            .clickable { onPlayPause() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint     = PureWhite,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    IconButton(onClick = onNext) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Sljedeće", tint = PureWhite)
                    }
                }
            }
            
            Spacer(Modifier.height(12.dp))
            
            Slider(
                value         = progress.coerceIn(0f, 1f),
                onValueChange = onSeek,
                colors        = SliderDefaults.colors(
                    thumbColor          = PrimaryBlue,
                    activeTrackColor    = PrimaryBlue,
                    inactiveTrackColor  = Color.White.copy(alpha = 0.1f)
                ),
                modifier = Modifier.height(20.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(currentPosition, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text(totalDuration, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
