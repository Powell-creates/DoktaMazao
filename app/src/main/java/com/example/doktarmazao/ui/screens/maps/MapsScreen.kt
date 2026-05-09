package com.example.doktamazao.ui.screens.maps

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doktamazao.ui.viewmodel.MapViewModel
import com.example.doktamazao.ui.viewmodel.Shop
import kotlin.math.*
import android.widget.Toast
import androidx.compose.foundation.background

@Composable
fun MapsScreen() {
    val context = LocalContext.current
    val mapViewModel: MapViewModel = viewModel(context as ComponentActivity)

    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED
        )
    }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        permissionGranted = granted
        if (granted) {
            mapViewModel.init(context)
            mapViewModel.fetchLocationAndShops(context)
        }
    }

    LaunchedEffect(permissionGranted) {
        if (permissionGranted) {
            mapViewModel.init(context)
            mapViewModel.fetchLocationAndShops(context)
        }
    }

    val userLocation by mapViewModel.userLocation.collectAsState()
    val nearbyShops by mapViewModel.nearbyPlaces.collectAsState()
    val isLoading by mapViewModel.isLoading.collectAsState()
    val error by mapViewModel.error.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Nearby Shops",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1B3A1A)
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (isLoading) {
            CircularProgressIndicator(color = Color(0xFF388E3C))
        } else if (!permissionGranted) {
            Button(
                onClick = { requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enable Location to Show Shops")
            }
        } else {
            userLocation?.let { loc ->
                Text("Your location: %.4f, %.4f".format(loc.latitude, loc.longitude))
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (nearbyShops.isEmpty()) {
                Text("No shops found nearby.", color = Color.Gray)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(nearbyShops) { shop ->
                        ShopCard(shop, userLocation)
                    }
                }
            }
        }

        error?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun ShopCard(shop: Shop, userLocation: android.location.Location?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Store, contentDescription = null, tint = Color(0xFF388E3C))
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(shop.name, fontWeight = FontWeight.Medium)
                Text(shop.address, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                userLocation?.let {
                    val dist = haversine(it.latitude, it.longitude, shop.lat, shop.lng)
                    Text("%.1f km away".format(dist), style = MaterialTheme.typography.labelSmall, color = Color(0xFF1976D2))
                }
            }
            shop.rating?.let { rating ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color(0xFFFFF3E0), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFA000), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("%.1f".format(rating), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

private fun haversine(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val R = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) *
            cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return R * c
}