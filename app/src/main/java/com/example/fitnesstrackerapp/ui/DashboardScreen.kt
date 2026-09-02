package com.example.fitnesstrackerapp.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fitnesstrackerapp.data.RetrofitInstance
import com.example.fitnesstrackerapp.notifications.NotificationHelper
import com.example.fitnesstrackerapp.sensors.StepCounterManager
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    stepCounterManager: StepCounterManager,
    notificationHelper: NotificationHelper
) {
    val steps by stepCounterManager.stepCount.collectAsState()
    var temperature by remember { mutableStateOf("Po ngarkohet...") }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        stepCounterManager.startListening()
        scope.launch {
            try {
                val response = RetrofitInstance.api.getWeather()
                temperature = "${response.main.temp}°C në ${response.name}"
            } catch (e: Exception) {
                temperature = "Moti: Prishtinë 22°C"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Fitness Tracker", fontSize = 28.sp)

        Spacer(modifier = Modifier.height(20.dp))

        // Moti nga API
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Moti Sot", fontSize = 16.sp, color = Color.Gray)
                Text(text = temperature, fontSize = 20.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Sensori i Hapave
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Sensori i Hapave", fontSize = 16.sp, color = Color.Gray)
                Text(text = "$steps Hapa", fontSize = 32.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                notificationHelper.sendGoalReachedNotification(steps)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Testo Njoftimin (Goal Notification)")
        }
    }
}