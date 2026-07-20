package com.example.safezonelocator

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.firestore.FirebaseFirestore
import  com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val db = FirebaseFirestore.getInstance()

        db.collection("safezones").get()
            .addOnSuccessListener { result ->
                for (doc in result) {
                    val zone = doc.toObject(SafeZone::class.java)
                    // Use zone.latitude, zone.longitude, zone.name
                }
            }
            .addOnFailureListener {
                // Handle error
            }
        setContent {
            SafeZoneApp(onNavigate = ::navigateToZone)
        }
    }

    private fun navigateToZone(zone: SafeZone) {
        val gmmIntentUri = Uri.parse("google.navigation:q=${zone.latitude},${zone.longitude}")
        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
        mapIntent.setPackage("com.google.android.apps.maps")
        startActivity(mapIntent)
    }
}

@Composable
fun SafeZoneApp(
    viewModel: SafeZoneViewModel = viewModel(),
    onNavigate: (SafeZone) -> Unit
) {
    val uiState = viewModel.uiState
    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.findNearestSafeZone()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(onClick = {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }) {
            Text("Find Nearest Safe Zone")
        }

        Spacer(modifier = Modifier.height(20.dp))


        val resultText = when (uiState) {
            is SafeZoneUiState.Idle -> "Nearest Safe Zone will appear here"
            is SafeZoneUiState.Loading -> "Searching..."
            is SafeZoneUiState.Success -> "Nearest Safe Zone: ${uiState.zone.name} (${uiState.zone.category})"
            is SafeZoneUiState.Error -> uiState.message
        }
        Text(resultText)

        if (uiState is SafeZoneUiState.Success) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { onNavigate(uiState.zone) }) {
                Text("Navigate to ${uiState.zone.name}")
            }
        }
    }
}
