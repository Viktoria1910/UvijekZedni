package com.uvijekzedni.app.ui.screens.map

import android.Manifest
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.uvijekzedni.app.data.model.User
import com.uvijekzedni.app.ui.theme.PrimaryBlue
import com.uvijekzedni.app.viewmodel.MapViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun MapScreen(currentUser: User, navController: NavController) {
    val viewModel: MapViewModel = viewModel()
    val locations by viewModel.locations.collectAsState()
    val isAdmin = currentUser.role == "admin"

    // Filter state: "all", "field", "cafe"
    var filter by remember { mutableStateOf("all") }

    val locationPermission = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    val hasPermission = locationPermission.status.isGranted

    // Centar Zagreba kao defaultna pozicija
    val zagreb = LatLng(45.8150, 15.9819)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(zagreb, 13f)
    }

    val filteredLocations = when (filter) {
        "field" -> locations.filter { it.type == "field" }
        "cafe"  -> locations.filter { it.type == "cafe" }
        else    -> locations
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title  = { Text("Karta", fontWeight = FontWeight.Bold, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PrimaryBlue)
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick        = { navController.navigate("admin/add_location") },
                    containerColor = PrimaryBlue
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Dodaj lokaciju", tint = Color.White)
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "all"   to "Sve",
                    "field" to "Tereni",
                    "cafe"  to "Kafići"
                ).forEach { (key, label) ->
                    if (filter == key) {
                        Button(
                            onClick = { filter = key },
                            shape   = RoundedCornerShape(20.dp),
                            colors  = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                        ) { Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White) }
                    } else {
                        OutlinedButton(
                            onClick = { filter = key },
                            shape   = RoundedCornerShape(20.dp)
                        ) { Text(label, style = MaterialTheme.typography.labelMedium, color = PrimaryBlue) }
                    }
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                GoogleMap(
                    modifier              = Modifier.fillMaxSize(),
                    cameraPositionState   = cameraPositionState,
                    properties            = MapProperties(isMyLocationEnabled = hasPermission),
                    uiSettings            = MapUiSettings(zoomControlsEnabled = true)
                ) {
                    filteredLocations.forEach { location ->
                        Marker(
                            state   = MarkerState(position = LatLng(location.latitude, location.longitude)),
                            title   = location.name,
                            snippet = location.address,
                            icon    = BitmapDescriptorFactory.defaultMarker(
                                if (location.type == "field")
                                    BitmapDescriptorFactory.HUE_AZURE
                                else
                                    BitmapDescriptorFactory.HUE_ORANGE
                            )
                        )
                    }
                }

                if (!hasPermission) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Button(
                            onClick = { locationPermission.launchPermissionRequest() },
                            colors  = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            modifier = Modifier.fillMaxWidth(),
                            shape   = RoundedCornerShape(12.dp)
                        ) {
                            Text("Dopusti pristup lokaciji", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
