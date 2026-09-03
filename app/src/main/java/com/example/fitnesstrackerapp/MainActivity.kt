package com.example.fitnesstrackerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.example.fitnesstrackerapp.notifications.NotificationHelper
import com.example.fitnesstrackerapp.sensors.StepCounterManager
import com.example.fitnesstrackerapp.ui.dashboard.DashboardScreen
import com.example.fitnesstrackerapp.ui.dashboard.FitnessTrackerAppTheme
import com.example.fitnesstrackerapp.ui.login.LoginScreen
import com.example.fitnesstrackerapp.ui.profile.ProfileScreen

class MainActivity : ComponentActivity() {

    private lateinit var stepCounterManager: StepCounterManager
    private lateinit var notificationHelper: NotificationHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        stepCounterManager = StepCounterManager(this)
        notificationHelper = NotificationHelper(this)

        setContent {
            FitnessTrackerAppTheme {
            // Shteti i faqes kryesore:
            // "login", "dashboard", apo "profile"
            var currentScreen by remember {
                mutableStateOf("login")
            }

            var loggedInUsername by remember {
                mutableStateOf("Përdorues")
            }

            // Të dhënat e profilit
            var userWeight by remember {
                mutableStateOf("75")
            }

            var userHeight by remember {
                mutableStateOf("178")
            }

            var userAge by remember {
                mutableStateOf("22")
            }

            when (currentScreen) {

                "login" -> {
                    LoginScreen(
                        onLoginSuccess = { username ->
                            loggedInUsername = username
                            currentScreen = "dashboard"
                        }
                    )
                }

                "dashboard" -> {
                    DashboardScreen(
                        stepCounterManager = stepCounterManager,
                        notificationHelper = notificationHelper,
                        username = loggedInUsername,

                        onOpenProfile = {
                            currentScreen = "profile"
                        },

                        onLogout = {
                            currentScreen = "login"
                        }
                    )
                }

                "profile" -> {
                    ProfileScreen(
                        username = loggedInUsername,

                        weight = userWeight,
                        onWeightChange = {
                            userWeight = it
                        },

                        height = userHeight,
                        onHeightChange = {
                            userHeight = it
                        },

                        age = userAge,
                        onAgeChange = {
                            userAge = it
                        },

                        onBackToDashboard = {
                            currentScreen = "dashboard"
                        }
                    )
                }
            }
        }
    }
}}