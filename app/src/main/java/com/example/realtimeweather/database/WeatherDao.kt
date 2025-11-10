package com.example.realtimeweather.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    @Query("SELECT * FROM weather_history ORDER BY timestamp DESC")
    fun getAllWeatherHistory(): Flow<List<WeatherEntity>>
    
    @Query("SELECT * FROM weather_history WHERE city = :city ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestWeatherForCity(city: String): WeatherEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeather(weather: WeatherEntity)
    
    @Delete
    suspend fun deleteWeather(weather: WeatherEntity)
    
    @Query("DELETE FROM weather_history WHERE timestamp < :cutoffTime")
    suspend fun deleteOldWeather(cutoffTime: Long)
}
