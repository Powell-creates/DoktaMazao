package com.example.doktamazao.ui.viewmodel

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.doktamazao.network.OpenMeteoApiService
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlin.coroutines.resume

class WeatherViewModel : ViewModel() {
    private val api = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(OpenMeteoApiService::class.java)

    private val _weatherState = MutableStateFlow<WeatherState>(WeatherState.Idle)
    val weatherState: StateFlow<WeatherState> = _weatherState.asStateFlow()

    private var fusedLocationClient: FusedLocationProviderClient? = null

    fun init(context: Context) {
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    }

    fun fetchWeather(context: Context) {
        viewModelScope.launch {
            _weatherState.value = WeatherState.Loading
            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                _weatherState.value = WeatherState.Error("Location permission denied")
                return@launch
            }

            val location = getCurrentLocation()
            if (location == null) {
                _weatherState.value = WeatherState.Error("Could not get location")
                return@launch
            }

            try {
                val response = api.getCurrentWeather(
                    lat = location.latitude,
                    lon = location.longitude
                )
                val current = response.current_weather
                if (current != null) {
                    _weatherState.value = WeatherState.Success(
                        temperature = current.temperature,
                        windSpeed = current.windspeed,
                        weatherCode = current.weathercode
                    )
                } else {
                    _weatherState.value = WeatherState.Error("No weather data available")
                }
            } catch (e: Exception) {
                _weatherState.value = WeatherState.Error(e.localizedMessage ?: "Weather fetch failed")
            }
        }
    }

    @Suppress("MissingPermission")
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
}

sealed class WeatherState {
    data object Idle : WeatherState()
    data object Loading : WeatherState()
    data class Success(
        val temperature: Double,
        val windSpeed: Double,
        val weatherCode: Int
    ) : WeatherState()
    data class Error(val message: String) : WeatherState()
}