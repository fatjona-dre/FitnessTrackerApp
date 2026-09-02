package com.example.fitnesstrackerapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

@Composable
fun MapViewCard() {
    val pristina = LatLng(42.6629, 21.1655)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(pristina, 14f)
    }

    val routePoints = remember {
        listOf(
            LatLng(42.6629, 21.1655),
            LatLng(42.6640, 21.1670),
            LatLng(42.6655, 21.1685),
            LatLng(42.6670, 21.1700)
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "📍 Rrugëtimi i Ecurisë Sot",
                fontSize = 15.sp,
                color = Color(0xFF33691E)
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Box me lartësi 220.dp parandalon ekranin e bardhë
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            ) {
                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState
                ) {
                    Marker(
                        state = MarkerState(position = pristina),
                        title = "Nisja e ecurisë"
                    )
                    Polyline(
                        points = routePoints,
                        color = Color.Red,
                        width = 10f
                    )
                }
            }
        }
    }
}