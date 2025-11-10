package com.example.realtimeweather.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.realtimeweather.R
import com.example.realtimeweather.api.Constant
import com.example.realtimeweather.api.RetrofitInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherNotificationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val city = inputData.getString("city") ?: "London"
            val weatherApi = RetrofitInstance.weatherApi
            
            val response = weatherApi.getWeather(Constant.apiKey, city)
            if (response.isSuccessful) {
                response.body()?.let { weatherData ->
                    checkAndSendNotification(weatherData)
                }
            }
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
    
    private fun checkAndSendNotification(weatherData: com.example.realtimeweather.api.WeatherModel) {
        val temperature = weatherData.main.temp
        val condition = weatherData.weather.firstOrNull()?.description?.lowercase() ?: ""
        val humidity = weatherData.main.humidity
        
        val shouldNotify = when {
            temperature > 35 -> "🌡️ Hot Weather Alert! Temperature is ${temperature.toInt()}°C"
            temperature < 5 -> "🥶 Cold Weather Alert! Temperature is ${temperature.toInt()}°C"
            humidity > 80 -> "💧 High Humidity Alert! Humidity is ${humidity}%"
            condition.contains("rain") -> "🌧️ Rain Alert! It's raining in ${weatherData.name}"
            condition.contains("storm") -> "⛈️ Storm Alert! Storm conditions in ${weatherData.name}"
            else -> null
        }
        
        shouldNotify?.let { message ->
            sendNotification(message)
        }
    }
    
    private fun sendNotification(message: String) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "weather_alerts",
                "Weather Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }
        
        val notification = NotificationCompat.Builder(applicationContext, "weather_alerts")
            .setContentTitle("Weather Alert")
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(1, notification)
    }
}
