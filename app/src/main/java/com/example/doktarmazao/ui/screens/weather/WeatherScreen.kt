package com.example.doktamazao.ui.screens.weather

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.doktamazao.ui.viewmodel.WeatherViewModel
import com.example.doktamazao.ui.viewmodel.WeatherState

@Composable
fun WeatherScreen() {
    val context = LocalContext.current
    val weatherViewModel: WeatherViewModel = viewModel(context as ComponentActivity)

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
            weatherViewModel.init(context)
            weatherViewModel.fetchWeather(context)
        }
    }

    LaunchedEffect(permissionGranted) {
        if (permissionGranted) {
            weatherViewModel.init(context)
            weatherViewModel.fetchWeather(context)
        }
    }

    val weatherState by weatherViewModel.weatherState.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Live Weather",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1B3A1A)
        )
        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFDCEFDB), Color(0xFFFFFFFF))
                    )
                ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                when (val state = weatherState) {
                    is WeatherState.Loading -> {
                        CircularProgressIndicator(color = Color(0xFF388E3C))
                    }
                    is WeatherState.Success -> {
                        InfoRow(Icons.Default.Thermostat, "Temperature", "${state.temperature}°C")
                        Spacer(modifier = Modifier.height(12.dp))
                        InfoRow(Icons.Default.Air, "Wind Speed", "${state.windSpeed} km/h")
                        Spacer(modifier = Modifier.height(12.dp))
                        val description = when (state.weatherCode) {
                            0 -> "Clear sky"
                            1,2,3 -> "Partly cloudy"
                            45,48 -> "Fog"
                            51,53,55 -> "Drizzle"
                            61,63,65 -> "Rain"
                            71,73,75 -> "Snow"
                            95,96,99 -> "Thunderstorm"
                            else -> "Unknown"
                        }
                        InfoRow(Icons.Default.Cloud, "Condition", description)
                    }
                    is WeatherState.Error -> {
                        Text(state.message, color = MaterialTheme.colorScheme.error)
                    }
                    is WeatherState.Idle -> {
                        Text("Fetching weather…")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (!permissionGranted) {
            Button(
                onClick = { requestPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF388E3C))
            ) {
                Icon(Icons.Default.LocationOn, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Enable Location for Weather")
            }
        } else {
            OutlinedButton(
                onClick = { weatherViewModel.fetchWeather(context) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Refresh Weather")
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color(0xFF388E3C), modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelLarge, color = Color.DarkGray)
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        }
    }
}