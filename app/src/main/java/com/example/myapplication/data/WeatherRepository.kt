package com.example.myapplication.data

import com.example.myapplication.data.network.RetrofitClient
import com.example.myapplication.data.network.models.WeatherResponse
import kotlinx.coroutines.delay
import java.io.IOException

class WeatherRepository {
    private val service = RetrofitClient.weatherService

    suspend fun getCurrentWeather(lat: Double, lon: Double, apiKey: String): Result<WeatherResponse> {
        val maxAttempts = 3
        var attempt = 0
        var lastException: Throwable? = null
        var backoff = 1000L // 1s
        while (attempt < maxAttempts) {
            try {
                val resp = service.getCurrentWeather(lat, lon, apiKey)
                return Result.success(resp)
            } catch (e: Throwable) {
                lastException = e
                // Solo reintentar en errores de red / IO
                if (e is IOException) {
                    attempt++
                    if (attempt >= maxAttempts) break
                    try {
                        delay(backoff)
                    } catch (_: InterruptedException) {}
                    backoff *= 2
                    continue
                }
                return Result.failure(e)
            }
        }
        return Result.failure(lastException ?: Exception("Unknown network error"))
    }
}
