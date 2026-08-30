package com.uvijekzedni.app.ui.screens.map

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.uvijekzedni.app.data.model.FootballLocation
import com.uvijekzedni.app.data.model.User
import com.uvijekzedni.app.ui.theme.DarkBlue
import com.uvijekzedni.app.ui.theme.DeepBlack
import com.uvijekzedni.app.ui.theme.PrimaryBlue
import com.uvijekzedni.app.ui.theme.PureWhite
import com.uvijekzedni.app.viewmodel.MapViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun MapScreen(currentUser: User, navController: NavController) {
    val viewModel: MapViewModel = viewModel()
    val locations by viewModel.locations.collectAsState()
    val isAdmin = currentUser.role == "admin"
    val context = LocalContext.current

    var selectedLocation by remember { mutableStateOf<FootballLocation?>(null) }
    var filter by remember { mutableStateOf("all") }

    val locationPermission = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    val hasPermission = locationPermission.status.isGranted

    // OSM Config & Overlay
    Configuration.getInstance().userAgentValue = context.packageName
    val mapView = remember { MapView(context) }
    val myLocationOverlay = remember {
        MyLocationNewOverlay(GpsMyLocationProvider(context), mapView).apply {
            enableMyLocation()
            enableFollowLocation()
        }
    }

    val filteredLocations = when (filter) {
        "field" -> locations.filter { it.type == "field" }
        "cafe"  -> locations.filter { it.type == "cafe" }
        else    -> locations
    }

    Scaffold(
        containerColor = DeepBlack,
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick        = { navController.navigate("admin/add_location") },
                    containerColor = PrimaryBlue,
                    contentColor = PureWhite
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Dodaj lokaciju")
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // KARTA (Ispod svega)
            AndroidView(
                factory = { _ ->
                    mapView.apply {
                        setTileSource(TileSourceFactory.MAPNIK)
                        setMultiTouchControls(true)
                        controller.setZoom(13.0)
                        controller.setCenter(GeoPoint(45.8150, 15.9819)) // Zagreb
                        
                        if (hasPermission) {
                            overlays.add(myLocationOverlay)
                        }
                    }
                },
                modifier = Modifier.fillMaxSize(),
                update = { view ->
                    view.overlays.removeAll { it is Marker }
                    
                    filteredLocations.forEach { loc ->
                        val marker = Marker(view)
                        marker.position = GeoPoint(loc.latitude, loc.longitude)
                        marker.title = loc.name
                        marker.snippet = loc.address
                        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        marker.setOnMarkerClickListener { m, _ ->
                            selectedLocation = loc
                            m.showInfoWindow()
                            true
                        }
                        view.overlays.add(marker)
                    }
                    
                    if (hasPermission && !view.overlays.contains(myLocationOverlay)) {
                        view.overlays.add(myLocationOverlay)
                    }
                    
                    view.invalidate()
                }
            )

            // FILTERI (Na vrhu karte)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                color = DeepBlack.copy(alpha = 0.7f), // Poluprozirna pozadina da se vidi karta ispod
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "all"   to "Sve",
                        "field" to "Tereni",
                        "cafe"  to "Kafići"
                    ).forEach { (key, label) ->
                        val isSelected = filter == key
                        Button(
                            onClick = { filter = key },
                            shape   = RoundedCornerShape(20.dp),
                            colors  = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) PrimaryBlue else Color.DarkGray.copy(alpha = 0.5f),
                                contentColor = if (isSelected) Color.White else Color.LightGray
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // DETALJI LOKACIJE (Na dnu karte)
            selectedLocation?.let { location ->
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = DarkBlue,
                    tonalElevation = 8.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (location.type == "field") Icons.Default.SportsSoccer else Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = PrimaryBlue
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = location.name.uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = PureWhite
                            )
                        }
                        Text(
                            text = location.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val gmmIntentUri = android.net.Uri.parse("google.navigation:q=${location.latitude},${location.longitude}")
                                val mapIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, gmmIntentUri)
                                mapIntent.setPackage("com.google.android.apps.maps")
                                context.startActivity(mapIntent)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                        ) {
                            Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("POKRENI NAVIGACIJU", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (!hasPermission) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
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
