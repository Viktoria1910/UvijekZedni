package com.uvijekzedni.app.ui.screens.admin

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uvijekzedni.app.ui.theme.PrimaryBlue
import com.uvijekzedni.app.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateUserScreen(onNavigateBack: () -> Unit) {
    val viewModel: AdminViewModel = viewModel()
    val isLoading by viewModel.isLoading.collectAsState()
    val resultMessage by viewModel.resultMessage.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("user") }
    var passwordError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(resultMessage) {
        resultMessage?.let { (success, msg) ->
            snackbarHostState.showSnackbar(msg)
            if (success) {
                email = ""; password = ""; confirmPassword = ""; displayName = ""
            }
            viewModel.clearResult()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dodaj korisnika", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Natrag", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                "Novi korisnik",
                style      = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color      = PrimaryBlue
            )

            OutlinedTextField(
                value           = displayName,
                onValueChange   = { displayName = it },
                label           = { Text("Ime i prezime") },
                leadingIcon     = { Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue) },
                modifier        = Modifier.fillMaxWidth(),
                shape           = RoundedCornerShape(12.dp),
                colors          = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    focusedLabelColor  = PrimaryBlue
                ),
                singleLine = true
            )

            OutlinedTextField(
                value           = email,
                onValueChange   = { email = it },
                label           = { Text("E-mail adresa") },
                leadingIcon     = { Icon(Icons.Default.Email, contentDescription = null, tint = PrimaryBlue) },
                modifier        = Modifier.fillMaxWidth(),
                shape           = RoundedCornerShape(12.dp),
                colors          = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    focusedLabelColor  = PrimaryBlue
                ),
                singleLine = true
            )

            OutlinedTextField(
                value                  = password,
                onValueChange          = { password = it; passwordError = null },
                label                  = { Text("Lozinka") },
                leadingIcon            = { Icon(Icons.Default.Lock, contentDescription = null, tint = PrimaryBlue) },
                visualTransformation   = PasswordVisualTransformation(),
                modifier               = Modifier.fillMaxWidth(),
                shape                  = RoundedCornerShape(12.dp),
                colors                 = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    focusedLabelColor  = PrimaryBlue
                ),
                singleLine = true
            )

            OutlinedTextField(
                value                  = confirmPassword,
                onValueChange          = { confirmPassword = it; passwordError = null },
                label                  = { Text("Potvrda lozinke") },
                leadingIcon            = { Icon(Icons.Default.Lock, contentDescription = null, tint = PrimaryBlue) },
                visualTransformation   = PasswordVisualTransformation(),
                modifier               = Modifier.fillMaxWidth(),
                shape                  = RoundedCornerShape(12.dp),
                isError                = passwordError != null,
                supportingText         = { passwordError?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
                colors                 = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryBlue,
                    focusedLabelColor  = PrimaryBlue
                ),
                singleLine = true
            )

            Text("Uloga", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("user" to "Korisnik", "admin" to "Administrator").forEach { (role, label) ->
                    FilterChip(
                        selected = selectedRole == role,
                        onClick  = { selectedRole = role },
                        label    = { Text(label) },
                        colors   = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryBlue,
                            selectedLabelColor     = Color.White
                        )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = {
                    if (password != confirmPassword) {
                        passwordError = "Lozinke se ne podudaraju"
                        return@Button
                    }
                    if (password.length < 6) {
                        passwordError = "Lozinka mora imati najmanje 6 znakova"
                        return@Button
                    }
                    viewModel.createUser(email.trim(), password, displayName.trim(), selectedRole)
                },
                enabled  = email.isNotBlank() && password.isNotBlank() && displayName.isNotBlank() && !isLoading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text("Kreiraj korisnika", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
