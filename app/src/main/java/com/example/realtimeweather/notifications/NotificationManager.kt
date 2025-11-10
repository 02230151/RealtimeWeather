package com.example.realtimeweather.notifications

import android.content.Context
import androidx.work.*
import java.util.concurrent.TimeUnit

class WeatherNotificationManager(private val context: Context) {
    
    fun scheduleWeatherNotifications(city: String) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        
        val weatherRequest = PeriodicWorkRequestBuilder<WeatherNotificationWorker>(
            4, TimeUnit.HOURS, // Check every 4 hours
            1, TimeUnit.HOURS   // With 1 hour flex
        )
            .setConstraints(constraints)
            .setInputData(
                Data.Builder()
                    .putString("city", city)
                    .build()
            )
            .addTag("weather_notification")
            .build()
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "weather_notification_work",
            ExistingPeriodicWorkPolicy.REPLACE,
            weatherRequest
        )
    }
    
    fun cancelWeatherNotifications() {
        WorkManager.getInstance(context).cancelUniqueWork("weather_notification_work")
    }
}
