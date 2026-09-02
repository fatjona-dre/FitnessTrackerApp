package com.example.fitnesstrackerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import com.example.fitnesstrackerapp.notifications.NotificationHelper
import com.example.fitnesstrackerapp.sensors.StepCounterManager
import com.example.fitnesstrackerapp.ui.auth.LoginScreen
import com.example.fitnesstrackerapp.ui.dashboard.DashboardScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val stepCounterManager = try {
            StepCounterManager(this)
        } catch (e: Exception) {
            null
        }

        val notificationHelper = try {
            NotificationHelper(this)
        } catch (e: Exception) {
            null
        }

        setContent {
            MaterialTheme {
                Surface {
                    var isLoggedIn by remember { mutableStateOf(false) }

                    if (isLoggedIn) {
                        if (stepCounterManager != null && notificationHelper != null) {
                            DashboardScreen(
                                stepCounterManager = stepCounterManager,
                                notificationHelper = notificationHelper
                            )
                        } else {
                            // Mbrojtje në rast se emulatori nuk i mbështet sensorët
                            DashboardScreen(
                                stepCounterManager = StepCounterManager(this),
                                notificationHelper = NotificationHelper(this)
                            )
                        }
                    } else {
                        LoginScreen(
                            onLoginSuccess = { isLoggedIn = true }
                        )
                    }
                }
            }
        }
    }
}