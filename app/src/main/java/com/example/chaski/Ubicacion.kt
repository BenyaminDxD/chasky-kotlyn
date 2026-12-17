package com.example.chaski

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat

// Estados de la ubicación (textos de gastronomia.html)
sealed interface EstadoUbicacion {
    object Buscando : EstadoUbicacion                                 // esperando al GPS
    data class Lista(val latitud: Double, val longitud: Double) : EstadoUbicacion
    object SinPermiso : EstadoUbicacion                               // permiso denegado
    object SinGps : EstadoUbicacion                                   // GPS apagado o sin señal
}

fun tienePermisoUbicacion(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED

// Pide la ubicación (LocationManager), sin hacer esperar a la pantalla:
// 1. al instante: la última ubicación conocida (si el teléfono tiene una guardada)
// 2. luego: la ubicación actual, para afinar
// 3. si en 8 segundos no llegó nada (emulador o GPS sin señal): SinGps
@SuppressLint("MissingPermission")   // el permiso se revisa antes
fun leerUbicacion(context: Context, alTerminar: (EstadoUbicacion) -> Unit) {
    val gestor = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val proveedor = when {
        gestor.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER // más rápido
        gestor.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
        else -> {
            alTerminar(EstadoUbicacion.SinGps)
            return
        }
    }
    var yaHay = false

    // 1. última ubicación conocida: no espera nada
    val ultima = gestor.getLastKnownLocation(proveedor)
        ?: gestor.getLastKnownLocation(LocationManager.GPS_PROVIDER)
    if (ultima != null) {
        yaHay = true
        alTerminar(EstadoUbicacion.Lista(ultima.latitude, ultima.longitude))
    }

    // 3. límite de espera
    val cancelar = CancellationSignal()
    Handler(Looper.getMainLooper()).postDelayed({
        if (!yaHay) {
            cancelar.cancel()
            alTerminar(EstadoUbicacion.SinGps)
        }
    }, 8000)

    // 2. ubicación actual
    LocationManagerCompat.getCurrentLocation(
        gestor, proveedor, cancelar, ContextCompat.getMainExecutor(context)
    ) { ubicacion ->
        if (ubicacion != null) {
            yaHay = true
            alTerminar(EstadoUbicacion.Lista(ubicacion.latitude, ubicacion.longitude))
        } else if (!yaHay) {
            yaHay = true
            alTerminar(EstadoUbicacion.SinGps)
        }
    }
}

// Pide el permiso de ubicación y devuelve el estado
@Composable
fun rememberMiUbicacion(): EstadoUbicacion {
    val context = LocalContext.current
    var estado by remember { mutableStateOf<EstadoUbicacion>(EstadoUbicacion.Buscando) }

    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { respuestas ->
        if (respuestas.values.any { it }) leerUbicacion(context) { estado = it }
        else estado = EstadoUbicacion.SinPermiso
    }

    // una sola vez al abrir la pantalla
    LaunchedEffect(Unit) {
        if (tienePermisoUbicacion(context)) {
            leerUbicacion(context) { estado = it }
        } else {
            pedirPermiso.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }
    return estado
}
