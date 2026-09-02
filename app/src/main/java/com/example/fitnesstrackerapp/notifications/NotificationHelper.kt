package com.example.fitnesstrackerapp.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

class NotificationHelper(private val context: Context) {

    private val channelId = "fitness_tracker_channel"
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Fitness Alerts",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Njoftime për hapat dhe aktivitetin fitnes"
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun sendGoalReachedNotification(steps: Int) {
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Urime! Objektivi u arrit!")
            .setContentText("Keni arritur $steps hapa sot. Vazhdoni kështu!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        notificationManager.notify(1, notification)
    }
}