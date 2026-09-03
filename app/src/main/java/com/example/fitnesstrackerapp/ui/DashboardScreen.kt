package com.example.fitnesstrackerapp.ui.dashboard

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitnesstrackerapp.data.RetrofitInstance
import com.example.fitnesstrackerapp.notifications.NotificationHelper
import com.example.fitnesstrackerapp.sensors.StepCounterManager
import com.example.fitnesstrackerapp.ui.components.MapViewCard
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    stepCounterManager: StepCounterManager,
    notificationHelper: NotificationHelper,
    username: String = "Përdorues",
    onOpenProfile: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    // Hardware Sensor & Simulator Variables
    val realSteps by stepCounterManager.stepCount.collectAsState()

    // Vendosim 1500 hapa si vlerë fillestare (By Default)
    var simulatedSteps by remember { mutableStateOf(1500) }
    val totalSteps = realSteps + simulatedSteps

    // Calculated Health Analytics
    val caloriesBurned = (totalSteps * 0.04).toInt()
    val distanceKm = String.format("%.2f", totalSteps * 0.0008)

    // Water Tracker State (Sot)
    var waterIntakeMl by remember { mutableStateOf(0) }
    val waterGoalMl = 2000

    // REST API Weather State
    var temperature by remember { mutableStateOf("Po ngarkohet...") }
    val scope = rememberCoroutineScope()

    val context = androidx.compose.ui.platform.LocalContext.current
    // Permission Launcher for Android 13+ Notifications
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            notificationHelper.sendGoalReachedNotification(totalSteps)
        }
    }

    LaunchedEffect(Unit) {
        stepCounterManager.startListening()
        scope.launch {
            try {
                val response = RetrofitInstance.api.getWeather()
                temperature = "${response.main.temp}°C në ${response.name}"
            } catch (e: Exception) {
                temperature = "22.0°C në Prishtinë"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. TOP BAR: Aktiviteti Sot & Butonat për Profil e Çkyçje
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFECEFF1))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Aktiviteti Sot,", fontSize = 13.sp, color = Color.Gray)
                    Text(text = username, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onOpenProfile) {
                        Text("Profili 👤", fontSize = 13.sp)
                    }
                    OutlinedButton(onClick = onLogout) {
                        Text("Çkyçu", fontSize = 13.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 2. MODULI: Moti Sot (OpenWeather REST API)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "☁️ Moti Sot", fontSize = 14.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = temperature, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. MODULI: Aktiviteti i Sotëm (Hapat, Kaloritë, Distanca)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "👟 Aktiviteti i Sotëm (Hardware Sensor)", fontSize = 14.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "$totalSteps / 10,000 Hapa", fontSize = 24.sp, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "🔥 $caloriesBurned kcal të djegura", fontWeight = FontWeight.Medium)
                    Text(text = "📍 $distanceKm km", fontWeight = FontWeight.Medium)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { simulatedSteps += 500 },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                    ) {
                        Text(text = "+500 Hapa")
                    }
                    OutlinedButton(onClick = { simulatedSteps = 1500 }) {
                        Text(text = "Reset")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 4. MODULI: Google Maps Tracker
        MapViewCard()

        Spacer(modifier = Modifier.height(12.dp))

        // 5. MODULI: Hydration Tracker (Uji Sot)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F7FA))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "💧 Matësi i Ujit Sot", fontSize = 14.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "$waterIntakeMl / $waterGoalMl ml", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = (waterIntakeMl.toFloat() / waterGoalMl).coerceAtMost(1.0f),
                    modifier = Modifier.fillMaxWidth().height(8.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { waterIntakeMl += 250 },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00ACC1))
                    ) {
                        Text(text = "+250 ml")
                    }
                    OutlinedButton(onClick = { if (waterIntakeMl >= 250) waterIntakeMl -= 250 }) {
                        Text(text = "-250 ml")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 6. BUTTON: Testimi i Njoftimit Lokale
        Button(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

                    val permissionGranted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED

                    if (permissionGranted) {
                        notificationHelper.sendGoalReachedNotification(totalSteps)
                    } else {
                        permissionLauncher.launch(
                            Manifest.permission.POST_NOTIFICATIONS
                        )
                    }

                } else {
                    notificationHelper.sendGoalReachedNotification(totalSteps)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF673AB7)
            )
        ) {
            Text(text = "Aktivizo Njoftimin")
        }
    }
}