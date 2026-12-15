
package com.example.chaski

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat

// Los cuatro estados posibles de la ubicación
sealed interface EstadoUbicacion {

    object Buscando : EstadoUbicacion

    data class Lista(
        val latitud: Double,
        val longitud: Double
    ) : EstadoUbicacion

    object SinPermiso : EstadoUbicacion

    object SinGps : EstadoUbicacion
}

// Comprobar si tenemos permiso de ubicación
fun tienePermisoUbicacion(context: Context): Boolean =
    ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

// Obtener la ubicación actual del teléfono
@SuppressLint("MissingPermission")
fun leerUbicacion(
    context: Context,
    alTerminar: (EstadoUbicacion) -> Unit
) {
    val gestor = context.getSystemService(
        Context.LOCATION_SERVICE
    ) as LocationManager

    val proveedor = when {
        gestor.isProviderEnabled(
            LocationManager.GPS_PROVIDER
        ) -> LocationManager.GPS_PROVIDER

        gestor.isProviderEnabled(
            LocationManager.NETWORK_PROVIDER
        ) -> LocationManager.NETWORK_PROVIDER

        else -> {
            alTerminar(EstadoUbicacion.SinGps)
            return
        }
    }

    LocationManagerCompat.getCurrentLocation(
        gestor,
        proveedor,
        CancellationSignal(),
        ContextCompat.getMainExecutor(context)
    ) { ubicacion ->

        alTerminar(
            if (ubicacion != null) {
                EstadoUbicacion.Lista(
                    ubicacion.latitude,
                    ubicacion.longitude
                )
            } else {
                EstadoUbicacion.SinGps
            }
        )
    }
}

// Solicitar permiso y devolver el estado de ubicación
@Composable
fun rememberMiUbicacion(): EstadoUbicacion {

    val context = LocalContext.current

    var estado by remember {
        mutableStateOf<EstadoUbicacion>(
            EstadoUbicacion.Buscando
        )
    }

    val pedirPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { respuestas ->

        if (respuestas.values.any { it }) {
            leerUbicacion(context) {
                estado = it
            }
        } else {
            estado = EstadoUbicacion.SinPermiso
        }
    }

    LaunchedEffect(Unit) {

        if (tienePermisoUbicacion(context)) {

            leerUbicacion(context) {
                estado = it
            }

        } else {

            pedirPermiso.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    return estado
}
