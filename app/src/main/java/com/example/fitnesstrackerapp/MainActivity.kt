package com.example.fitnesstrackerapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var stepSensor: Sensor? = null
    private var _stepCount = mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializimi i Sensorit te Hapave
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)

        // Krijimi i Kanalit te Njoftimeve
        createNotificationChannel()

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppNav(
                        stepCount = _stepCount.value,
                        onSendNotification = { sendWaterNotification() }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        stepSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event != null && event.sensor.type == Sensor.TYPE_STEP_COUNTER) {
            _stepCount.value = event.values[0].toInt()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "FitnessReminders"
            val descriptionText = "Rikujtime per pije uji dhe aktivitete"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel("FITNESS_CHANNEL_ID", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun sendWaterNotification() {
        val builder = NotificationCompat.Builder(this, "FITNESS_CHANNEL_ID")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Rikujtim per Ujin 💧")
            .setContentText("Koha per te pire nje gote uje! Mbaje trupin te hidratuar.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(1001, builder.build())
    }
}

@Composable
fun MainAppNav(stepCount: Int, onSendNotification: () -> Unit) {
    var isLoggedIn by rememberSaveable { mutableStateOf(false) }

    if (!isLoggedIn) {
        AuthScreen(onLoginSuccess = { isLoggedIn = true })
    } else {
        DashboardScreen(
            stepCount = stepCount,
            onLogout = { isLoggedIn = false },
            onSendNotification = onSendNotification
        )
    }
}

@Composable
fun AuthScreen(onLoginSuccess: () -> Unit) {
    val context = LocalContext.current
    var isLoginMode by rememberSaveable { mutableStateOf(true) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (isLoginMode) "Fitness Tracker - Kycja" else "Regjistrimi i Perdoruesit",
            fontSize = 22.sp,
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Adresa") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Fjalekalimi") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    Toast.makeText(context, "Ju lutem me plotesoni email-in dhe fjalekalimin!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "U kyqet me sukses!", Toast.LENGTH_SHORT).show()
                    onLoginSuccess() // Ndryshon gjendjen dhe hap Dashboard-in
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLoginMode) "Kycu" else "Krijo Llogari")
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = { isLoginMode = !isLoginMode }) {
            Text(if (isLoginMode) "Nuk ke llogari? Regjistrohu" else "Ke llogari? Kycu")
        }
    }
}

@Composable
fun DashboardScreen(
    stepCount: Int,
    onLogout: () -> Unit,
    onSendNotification: () -> Unit
) {
    var waterMl by rememberSaveable { mutableStateOf(500) }
    val waterGoal = 2500

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Dashboard", style = MaterialTheme.typography.headlineMedium)
            Button(onClick = onLogout) {
                Text("Dil")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 1: Step Counter Sensor
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "🚶 Moduli 1: Numeruesi i Hapave (Sensori)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Hapat sot: $stepCount", fontSize = 20.sp)
                Text(text = "Kalori te djegura: ${(stepCount * 0.04).toInt()} kcal")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 2: Water Tracker
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "💧 Moduli 2: Monitorimi i Ujit", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Konsumi: $waterMl / $waterGoal ml")
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = (waterMl.toFloat() / waterGoal.toFloat()).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.SpaceEvenly, modifier = Modifier.fillMaxWidth()) {
                    Button(onClick = { if (waterMl >= 250) waterMl -= 250 }) { Text("-250 ml") }
                    Button(onClick = { waterMl += 250 }) { Text("+250 ml") }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Card 3: Weather API Mock & Notifications
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "🌤️ Moduli 3: Moti & Njoftimet", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Lokacioni: Prishtine, Kosove (GPS)")
                Text(text = "Moti sot: 24°C - Diell (OpenWeather API)")
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onSendNotification,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Dergo Njoftim Lokal (Test Notification)")
                }
            }
        }
    }
}