package com.example.safezonelocator

import android.annotation.SuppressLint
import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlin.math.*

class SafeZoneViewModel(application: Application) : AndroidViewModel(application) {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)

    private val zones = listOf(
        SafeZone(1, "Police Station Kahawa", -1.19482, 36.94544, "Police"),
        SafeZone(2, "Kiambu Hospital", -1.1719792, 36.8296533, "Hospital"),
        SafeZone(3, "Women Shelter Nairobi", -1.2921, 36.8219, "Shelter"),
        SafeZone(4, "Nairobi Police Station", -1.2863, 36.8172, "Police"),
        SafeZone(id = 5, name = "Kenyatta national Hospital", latitude = -1.3006, longitude = 36.8065, category = "Hospital"),
        SafeZone(id = 6, name = "Nairobi Police Station", latitude = -1.2863, longitude = 36.8172, category = "Police"),
        SafeZone(id = 7, name = "The Nairobi Hospital", latitude = -1.2921, longitude = 36.7924, category = "Hospital"),
        SafeZone(id = 8, name = "Aga Khan University Hospital", latitude = -1.2608, longitude = 36.8240, category = "Hospital"),
        SafeZone(id = 7, name = "Avenue Hospital", latitude = -1.2645, longitude = 36.8179, category = "Hospital"),
        SafeZone(id = 8, name = "AAR Hospital", -1.2377, 36.8445, "Hospital")


    )

    var uiState by mutableStateOf<SafeZoneUiState>(SafeZoneUiState.Idle)
        private set

    @SuppressLint("MissingPermission")
    fun findNearestSafeZone() {
        uiState = SafeZoneUiState.Loading

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    val nearest = zones.minByOrNull {
                        calculateDistance(location.latitude, location.longitude, it.latitude, it.longitude)
                    }
                    uiState = if (nearest != null) {
                        SafeZoneUiState.Success(nearest)
                    } else {
                        SafeZoneUiState.Error("No safe zones found.")
                    }
                } else {
                    uiState = SafeZoneUiState.Error("Could not retrieve location. Ensure GPS is on.")
                }
            }
            .addOnFailureListener {
                uiState = SafeZoneUiState.Error("Location request failed: ${it.message}")
            }
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2.0)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadius * c
    }
}

sealed class SafeZoneUiState {
    object Idle : SafeZoneUiState()
    object Loading : SafeZoneUiState()
    data class Success(val zone: SafeZone) : SafeZoneUiState()
    data class Error(val message: String) : SafeZoneUiState()
}
