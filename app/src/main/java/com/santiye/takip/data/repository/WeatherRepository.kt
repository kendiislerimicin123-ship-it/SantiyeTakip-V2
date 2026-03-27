package com.santiye.takip.data.repository

import com.santiye.takip.data.remote.WeatherApi
import com.santiye.takip.data.remote.WeatherResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor() {

    companion object {
        const val BASE_URL = "https://api.openweathermap.org/data/2.5/"
        // API key'ini buraya gir
        const val API_KEY = "2c7c9fde8bfc1ee890dc4e2dfd223e98"
    }

    private val api: WeatherApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }

    suspend fun getWeatherByCity(city: String): Result<WeatherResponse> {
        return try {
            val response = api.getWeatherByCity(city, API_KEY)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWeatherByCoords(lat: Double, lon: Double): Result<WeatherResponse> {
        return try {
            val response = api.getCurrentWeather(lat, lon, API_KEY)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}