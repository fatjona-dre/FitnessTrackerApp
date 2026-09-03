package com.example.fitnesstrackerapp.ui.components

import android.content.Context
import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline

@Composable
fun MapViewCard() {

    val pristina = GeoPoint(42.6629, 21.1655)

    val routePoints = remember {
        listOf(
            GeoPoint(42.6629, 21.1655),
            GeoPoint(42.6640, 21.1670),
            GeoPoint(42.6655, 21.1685),
            GeoPoint(42.6670, 21.1700)
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF1F8E9)
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                text = "📍 Rrugëtimi i Ecurisë Sot",
                fontSize = 15.sp,
                color = Color(0xFF33691E)
            )

            Spacer(modifier = Modifier.height(8.dp))

            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),

                factory = { context ->

                    // Konfigurimi i osmdroid
                    Configuration.getInstance().load(
                        context,
                        context.getSharedPreferences(
                            "osmdroid",
                            Context.MODE_PRIVATE
                        )
                    )

                    // Identifikimi i aplikacionit për OpenStreetMap
                    Configuration.getInstance().setUserAgentValue(
                        context.packageName
                    )

                    MapView(context).apply {

                        // Harta standarde OpenStreetMap
                        setTileSource(TileSourceFactory.MAPNIK)

                        // Zoom dhe lëvizje
                        setMultiTouchControls(true)

                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )

                        // Pozita fillestare - Prishtinë
                        controller.setZoom(14.0)
                        controller.setCenter(pristina)

                        // Marker në Prishtinë
                        val marker = Marker(this)
                        marker.position = pristina
                        marker.title = "Nisja e ecurisë"
                        overlays.add(marker)

                        // Rruga e ecjes
                        val polyline = Polyline(this)
                        polyline.setPoints(routePoints)
                        polyline.color = android.graphics.Color.RED
                        polyline.width = 10f
                        overlays.add(polyline)

                        invalidate()
                    }
                }
            )
        }
    }
}