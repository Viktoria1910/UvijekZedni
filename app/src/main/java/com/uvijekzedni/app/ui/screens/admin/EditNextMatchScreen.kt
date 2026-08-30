package com.uvijekzedni.app.ui.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uvijekzedni.app.ui.theme.DeepBlack
import com.uvijekzedni.app.ui.theme.PrimaryBlue
import com.uvijekzedni.app.ui.theme.PureWhite
import com.uvijekzedni.app.viewmodel.AdminViewModel

@Composable
fun EditNextMatchScreen(onNavigateBack: () -> Unit) {
    val viewModel: AdminViewModel = viewModel()
    val nextMatch by viewModel.nextMatch.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val resultMessage by viewModel.resultMessage.collectAsState()

    var opponent by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var dateTime by remember { mutableStateOf("") }
    var homeLogoUrl by remember { mutableStateOf("") }
    var awayLogoUrl by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.fetchNextMatch()
    }

    LaunchedEffect(nextMatch) {
        nextMatch?.let {
            opponent = it.opponent
            location = it.location
            dateTime = it.dateTime
            homeLogoUrl = it.homeLogoUrl
            awayLogoUrl = it.awayLogoUrl
        }
    }

    LaunchedEffect(resultMessage) {
        resultMessage?.let { (success, msg) ->
            snackbarHostState.showSnackbar(msg)
            if (success) {
                onNavigateBack()
            }
            viewModel.clearResult()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = opponent,
                onValueChange = { opponent = it },
                label = { Text("Protivnik (npr. UŽ IVANOVAC vs NK OSIJEK)") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Event, contentDescription = null) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = Color.Gray
                )
            )

            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Lokacija (npr. Stadion Ivanovac)") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = Color.Gray
                )
            )

            OutlinedTextField(
                value = dateTime,
                onValueChange = { dateTime = it },
                label = { Text("Vrijeme (npr. Subota, 18:00h)") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Timer, contentDescription = null) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = Color.Gray
                )
            )

            OutlinedTextField(
                value = homeLogoUrl,
                onValueChange = { homeLogoUrl = it },
                label = { Text("URL loga domaćina") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = Color.Gray
                )
            )

            OutlinedTextField(
                value = awayLogoUrl,
                onValueChange = { awayLogoUrl = it },
                label = { Text("URL loga gosta") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Image, contentDescription = null) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PureWhite,
                    unfocusedTextColor = PureWhite,
                    focusedBorderColor = PrimaryBlue,
                    unfocusedBorderColor = Color.Gray
                )
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { viewModel.updateNextMatch(opponent, location, dateTime, homeLogoUrl, awayLogoUrl) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                enabled = opponent.isNotBlank() && location.isNotBlank() && dateTime.isNotBlank() && !isLoading,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
                } else {
                    Text("AŽURIRAJ UTAKMICU", fontWeight = FontWeight.Bold)
                }
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
        )
    }
}
