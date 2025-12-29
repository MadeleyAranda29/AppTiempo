package com.example.myapplication.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.BuildConfig
import com.example.myapplication.ui.theme.ElTiempoTheme
import com.example.myapplication.ui.weather.WeatherUiState
import com.example.myapplication.ui.weather.WeatherViewModel
import com.example.myapplication.ui.weather.WeatherViewModelFactory
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.runtime.collectAsState

@Composable
fun MainScreen() {
    // Coordenadas por defecto (ahora Piura, Perú)
    val lat = -5.1945
    val lon = -80.6328

    val factory = WeatherViewModelFactory()
    val vm: WeatherViewModel = viewModel(factory = factory)
    val uiState by vm.uiState.collectAsState()

    // Estado local para mostrar coordenadas seleccionadas (debug/UX)
    val selectedCoord = remember { androidx.compose.runtime.mutableStateOf<Pair<Double, Double>?>(null) }

    LaunchedEffect(Unit) {
        vm.load(lat, lon, BuildConfig.OPENWEATHER_API_KEY)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Map selector: el usuario puede tocar para seleccionar ubicación y recargar clima
        MapSelector(modifier = Modifier
            .fillMaxWidth()
            .height(240.dp), initialLat = lat, initialLon = lon) { selLat, selLon ->
            // cargar datos para las coordenadas seleccionadas
            selectedCoord.value = selLat to selLon
            vm.load(selLat, selLon, BuildConfig.OPENWEATHER_API_KEY)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Mostrar coordenadas seleccionadas (si hay)
        selectedCoord.value?.let { (sLat, sLon) ->
            Text(text = "Coordenadas seleccionadas: ${"%.4f".format(sLat)}, ${"%.4f".format(sLon)}", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(4.dp))

        when (uiState) {
            is WeatherUiState.Loading -> LoadingCard()
            is WeatherUiState.Error -> ErrorCard((uiState as WeatherUiState.Error).message) { vm.retry(BuildConfig.OPENWEATHER_API_KEY) }
            is WeatherUiState.Success -> WeatherCardWithData((uiState as WeatherUiState.Success).data)
        }

        Spacer(modifier = Modifier.height(20.dp))
        ForecastRow()
    }
}

@Composable
private fun LoadingCard() {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Cargando datos...", style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
private fun ErrorCard(message: String, onRetry: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Error: $message", color = Color.Red)
            Spacer(modifier = Modifier.height(8.dp))
            androidx.compose.material3.Button(onClick = onRetry) {
                androidx.compose.material3.Text(text = "Reintentar")
            }
        }
    }
}

@Composable
private fun WeatherCardWithData(data: com.example.myapplication.data.network.models.WeatherResponse) {
    val tempText = data.main?.temp?.let { "${it.toInt()}°C" } ?: "--°C"
    val humidityText = data.main?.humidity?.let { "$it %" } ?: "-- %"
    val pressureText = data.main?.pressure?.let { "$it hPa" } ?: "-- hPa"
    val windText = data.wind?.speed?.let { "${it} m/s" } ?: "-- m/s"
    val sunrise = data.sys?.sunrise
    val sunset = data.sys?.sunset

    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Temperature and icon
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Fecha:", style = MaterialTheme.typography.bodySmall)
                    Text(text = data.name ?: "-", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = tempText, fontSize = 48.sp, fontWeight = FontWeight.Bold)
                }
                Icon(
                    imageVector = Icons.Default.Brightness7,
                    contentDescription = "weather",
                    tint = Color(0xFFFFC107),
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // three small cards: sunrise, wind, sunset
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MiniInfoCard(icon = Icons.Default.Brightness5, title = "Amanecer", value = formatTimeFromUnix(sunrise))
                MiniInfoCard(icon = Icons.Default.Air, title = "Viento", value = windText)
                MiniInfoCard(icon = Icons.Default.Brightness7, title = "Atardecer", value = formatTimeFromUnix(sunset))
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Humidity and Pressure
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(text = "Humidity", style = MaterialTheme.typography.bodySmall)
                    Text(text = humidityText, style = MaterialTheme.typography.bodyMedium)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Pressure", style = MaterialTheme.typography.bodySmall)
                    Text(text = pressureText, style = MaterialTheme.typography.bodyMedium)
                }
            }

        }
    }
}

private fun formatTimeFromUnix(seconds: Long?): String {
    if (seconds == null || seconds <= 0L) return "--:--"
    val date = Date(seconds * 1000)
    val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
    return sdf.format(date)
}

@Composable
private fun MiniInfoCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String) {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.width(110.dp)) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = title, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = title, style = MaterialTheme.typography.bodySmall)
            Text(text = value, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ForecastRow() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        ForecastCard(day = "Lunes", tempRange = "20°C 30°C", icon = Icons.Default.Brightness7)
        ForecastCard(day = "Martes", tempRange = "19°C 28°C", icon = Icons.Default.Cloud)
        ForecastCard(day = "Miércoles", tempRange = "20°C 27°C", icon = Icons.Default.Brightness7)
    }
}

@Composable
private fun ForecastCard(day: String, tempRange: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.width(110.dp)) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = day, fontWeight = FontWeight.Bold)
            Icon(imageVector = icon, contentDescription = day, modifier = Modifier.size(32.dp))
            Text(text = tempRange, style = MaterialTheme.typography.bodySmall)
        }
    }
}

// Optional preview
@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun PreviewMainScreen() {
    ElTiempoTheme {
        MainScreen()
    }
}
