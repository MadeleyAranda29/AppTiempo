package com.example.myapplication.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

private const val MAP_TAG = "MapSelector"

@Composable
fun MapSelector(
    modifier: Modifier = Modifier,
    initialLat: Double = -5.1945,
    initialLon: Double = -80.6328,
    onLocationSelected: (Double, Double) -> Unit
) {
    val context = LocalContext.current
    val mapView = rememberMapViewWithLifecycle()

    AndroidView(factory = { mapView }, modifier = modifier) { mapView ->
        mapView.getMapAsync { googleMap ->
            val initial = LatLng(initialLat, initialLon)
            googleMap.uiSettings.isZoomControlsEnabled = true
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(initial, 10f))

            // habilitar capa de "My Location" si el permiso está otorgado
            val hasLocationPermission = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (hasLocationPermission) {
                try {
                    googleMap.isMyLocationEnabled = true
                    googleMap.uiSettings.isMyLocationButtonEnabled = true
                    Log.d(MAP_TAG, "My Location enabled")
                } catch (e: SecurityException) {
                    Log.w(MAP_TAG, "Permission missing for My Location: ${e.message}")
                }
            } else {
                Log.d(MAP_TAG, "Location permission not granted")
            }

            googleMap.setOnMapClickListener { latLng ->
                Log.d(MAP_TAG, "Map clicked at: ${latLng.latitude}, ${latLng.longitude}")
                googleMap.clear()
                googleMap.addMarker(MarkerOptions().position(latLng))
                onLocationSelected(latLng.latitude, latLng.longitude)
            }
        }
    }
}

@Composable
fun rememberMapViewWithLifecycle(): MapView {
    val context = LocalContext.current
    val mapView = remember {
        MapView(context).apply {
            // Important: initialize the Maps SDK
            MapsInitializer.initialize(context)
        }
    }

    // Manage MapView lifecycle within Compose: call full lifecycle methods
    DisposableEffect(mapView) {
        mapView.onCreate(Bundle())
        mapView.onStart()
        mapView.onResume()
        onDispose {
            try {
                mapView.onPause()
                mapView.onStop()
                mapView.onDestroy()
            } catch (_: Exception) {
            }
        }
    }

    // handle low memory
    val lifecycleOwner = rememberUpdatedState(mapView)
    DisposableEffect(Unit) {
        onDispose {
            lifecycleOwner.value.onLowMemory()
        }
    }

    return mapView
}
