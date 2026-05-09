package com.example.doktamazao.ui.viewmodel

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

// A simple place model (no external library needed)
data class Shop(
    val name: String,
    val address: String,
    val rating: Float?,
    val lat: Double,
    val lng: Double
)

class MapViewModel : ViewModel() {
    private val _userLocation = MutableStateFlow<Location?>(null)
    val userLocation: StateFlow<Location?> = _userLocation

    private val _nearbyPlaces = MutableStateFlow<List<Shop>>(emptyList())
    val nearbyPlaces: StateFlow<List<Shop>> = _nearbyPlaces

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private var fusedLocationClient: FusedLocationProviderClient? = null

    fun init(context: Context) {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    }

    fun fetchLocationAndShops(context: Context) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                _error.value = "Location permission required"
                _isLoading.value = false
                return@launch
            }

            val location = getCurrentLocation()
            if (location == null) {
                _error.value = "Could not get location. Ensure GPS is on."
                _isLoading.value = false
                return@launch
            }

            _userLocation.value = location
            // Use hardcoded shops within ~10 km of the location
            _nearbyPlaces.value = getMockShops(location.latitude, location.longitude)
            _isLoading.value = false
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getCurrentLocation(): Location? {
        val client = fusedLocationClient ?: return null
        return suspendCancellableCoroutine { cont ->
            client.lastLocation.addOnCompleteListener { task ->
                if (task.isSuccessful && task.result != null) {
                    cont.resume(task.result)
                } else {
                    cont.resume(null)
                }
            }
        }
    }

    // A few realistic Kenyan veterinary / agrovet shops
    private fun getMockShops(userLat: Double, userLng: Double): List<Shop> {
        return listOf(
            Shop("Agrovet Nairobi", "Mfangano St, Nairobi", 4.2f, -1.286389, 36.817223),
            Shop("Vetcare Kenya", "Moi Avenue, Nairobi", 4.0f, -1.283253, 36.817245),
            Shop("Farmers Pride Ltd", "Kariokor, Nairobi", 4.5f, -1.278542, 36.823114),
            Shop("Green Vet Supplies", "Ngong Rd, Nairobi", 3.9f, -1.292407, 36.802177),
            Shop("AgriVet Centre", "Thika Rd, Nairobi", 3.8f, -1.240000, 36.880000)
        )
    }
}