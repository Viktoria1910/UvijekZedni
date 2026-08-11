package com.uvijekzedni.app.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.uvijekzedni.app.data.model.User
import com.uvijekzedni.app.ui.theme.AccentBlue
import com.uvijekzedni.app.ui.theme.DarkBlue
import com.uvijekzedni.app.ui.theme.DeepBlack
import com.uvijekzedni.app.ui.theme.PrimaryBlue
import com.uvijekzedni.app.ui.theme.PureWhite
import com.uvijekzedni.app.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(currentUser: User, onLogout: () -> Unit, navController: NavController) {
    val viewModel: ProfileViewModel = viewModel()
    val isAdmin = currentUser.role == "admin"
    var isEditing by remember { mutableStateOf(false) }
    var newDisplayName by remember { mutableStateOf(currentUser.displayName) }
    val snackbarHostState = remember { SnackbarHostState() }
    val updateResult by viewModel.updateResult.collectAsState()

    LaunchedEffect(updateResult) {
        updateResult?.let { (_, msg) ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearResult()
        }
    }
    
    // Generiranje inicijala iz displayName ili emaila (budući da photoUrl ne postoji u User klasi)
    val initials = currentUser.displayName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.firstOrNull()?.uppercase() ?: "" }
        .ifBlank { currentUser.email.firstOrNull()?.uppercase()?.toString() ?: "?" }

    LaunchedEffect(currentUser.displayName) {
        newDisplayName = currentUser.displayName
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Kružna profilna slika (inicijali unutar kruga s obrubom)
            Surface(
                modifier = Modifier.size(140.dp),
                shape = CircleShape,
                border = BorderStroke(4.dp, PrimaryBlue),
                color = DarkBlue
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = initials,
                        color = PureWhite,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Ime i Prezime (Uređivanje ili Prikaz)
            if (isEditing) {
                OutlinedTextField(
                    value = newDisplayName,
                    onValueChange = { newDisplayName = it },
                    label = { Text("Ime i prezime", color = AccentBlue) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color.Gray
                    ),
                    trailingIcon = {
                        IconButton(onClick = {
                            viewModel.updateProfile(newDisplayName)
                            isEditing = false
                        }) {
                            Icon(Icons.Default.Save, contentDescription = "Spremi", tint = AccentBlue)
                        }
                    },
                    singleLine = true
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = currentUser.displayName.uppercase().ifBlank { "NAVIJAČ" },
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                    IconButton(onClick = { isEditing = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Uredi", tint = AccentBlue, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Uloga unutar skupine
            Text(
                text = if (isAdmin) "ADMINISTRATOR SKUPINE" else "ČLAN SKUPINE",
                style = MaterialTheme.typography.bodyLarge,
                color = AccentBlue,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Admin panel gumb ako je korisnik administrator
            if (isAdmin) {
                Button(
                    onClick = { navController.navigate("admin") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkBlue)
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = AccentBlue)
                    Spacer(Modifier.size(12.dp))
                    Text("ADMIN PANEL", color = PureWhite, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Gumb za odjavu
            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C)),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Icon(Icons.Default.Logout, contentDescription = null, tint = PureWhite)
                Spacer(Modifier.size(12.dp))
                Text("ODJAVI SE", color = PureWhite, fontWeight = FontWeight.Black)
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
