package com.example.realtimeweather

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.realtimeweather.api.Constant
import com.example.realtimeweather.api.NetworkResponse
import com.example.realtimeweather.api.RetrofitInstance
import com.example.realtimeweather.api.WeatherModel
import com.example.realtimeweather.database.WeatherDatabase
import com.example.realtimeweather.database.WeatherEntity
import com.example.realtimeweather.notifications.WeatherNotificationManager

class WeatherViewModel :ViewModel() {

    private val weatherApi = RetrofitInstance.weatherApi
    private val _weatherResult = MutableLiveData<NetworkResponse<WeatherModel>>()
    val weatherResult : LiveData<NetworkResponse<WeatherModel>> = _weatherResult
    
    private lateinit var weatherDao: com.example.realtimeweather.database.WeatherDao
    private lateinit var notificationManager: WeatherNotificationManager

    fun initialize(context: Context) {
        val database = WeatherDatabase.getDatabase(context)
        weatherDao = database.weatherDao()
        notificationManager = WeatherNotificationManager(context)
    }

    fun getData(city : String){
        _weatherResult.value = NetworkResponse.Loading
        viewModelScope.launch {
            try{
                val response = weatherApi.getWeather(Constant.apiKey,city)
                if(response.isSuccessful){
                    response.body()?.let { weatherData ->
                        _weatherResult.value = NetworkResponse.Success(weatherData)
                        
                        // Save to database
                        if (::weatherDao.isInitialized) {
                            val weatherEntity = WeatherEntity(
                                city = weatherData.name,
                                temperature = weatherData.main.temp.toDouble(),
                                condition = weatherData.weather.firstOrNull()?.description ?: "Unknown",
                                humidity = weatherData.main.humidity.toInt(),
                                windSpeed = weatherData.wind.speed.toDouble()
                            )
                            weatherDao.insertWeather(weatherEntity)
                        }
                        
                        // Schedule notifications
                        if (::notificationManager.isInitialized) {
                            notificationManager.scheduleWeatherNotifications(city)
                        }
                    }
                }else{
                    _weatherResult.value = NetworkResponse.Error("Failed to load data")
                }
            }
            catch (e : Exception){
                _weatherResult.value = NetworkResponse.Error("Failed to load data: ${e.message}")
            }
        }
    }
    
    fun getWeatherHistory() = if (::weatherDao.isInitialized) {
        weatherDao.getAllWeatherHistory()
    } else {
        null
    }

}