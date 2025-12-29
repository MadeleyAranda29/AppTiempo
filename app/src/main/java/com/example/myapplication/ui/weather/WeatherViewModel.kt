package com.example.myapplication.ui.weather

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.WeatherRepository
import com.example.myapplication.data.network.models.WeatherResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

private const val TAG = "WeatherViewModel"

sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(val data: WeatherResponse) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel(private val repo: WeatherRepository = WeatherRepository()) : ViewModel() {
    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState

    // Guardar las últimas coordenadas para retry
    private var lastLat: Double? = null
    private var lastLon: Double? = null

    fun load(lat: Double, lon: Double, apiKey: String) {
        Log.d(TAG, "load() called with lat=$lat lon=$lon apiKeyPresent=${apiKey.isNotBlank()}")
        lastLat = lat
        lastLon = lon
        viewModelScope.launch {
            if (apiKey.isBlank()) {
                val msg = "API key not provided. Add openweatherApiKey in local.properties or set project property."
                _uiState.value = WeatherUiState.Error(msg)
                Log.e(TAG, msg)
                return@launch
            }
            _uiState.value = WeatherUiState.Loading
            val result = repo.getCurrentWeather(lat, lon, apiKey)
            result.fold(onSuccess = { resp ->
                _uiState.value = WeatherUiState.Success(resp)
                Log.d(TAG, "Weather loaded: temp=${resp.main?.temp} humidity=${resp.main?.humidity}")
            }, onFailure = { e ->
                val friendly = when (e) {
                    is SocketTimeoutException -> "Tiempo de espera agotado al conectar con el servidor. Reintenta."
                    is UnknownHostException -> "Sin conexión a Internet o el servidor no responde."
                    is ConnectException -> "No se pudo conectar al servidor. Comprueba tu red."
                    else -> e.message ?: "Error desconocido al obtener el clima"
                }
                _uiState.value = WeatherUiState.Error(friendly)
                Log.e(TAG, "Error loading weather", e)
            })
        }
    }

    fun retry(apiKey: String) {
        val lat = lastLat
        val lon = lastLon
        if (lat != null && lon != null) {
            load(lat, lon, apiKey)
        } else {
            Log.w(TAG, "No last coordinates to retry")
        }
    }
}
