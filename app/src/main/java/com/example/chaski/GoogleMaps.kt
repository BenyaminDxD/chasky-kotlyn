package com.example.chaski

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

// Abre la ruta en Google Maps con un Intent (sin API key).
// Sin "origin", Maps toma la ubicación actual del teléfono.
fun abrirEnGoogleMaps(context: Context, lugar: LugarMotor) {
    val uri = Uri.parse(
        "https://www.google.com/maps/dir/?api=1" +
            "&destination=${lugar.latitud},${lugar.longitud}" +   // sin origin = ubicación actual
            "&travelmode=driving"
    )
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (e: ActivityNotFoundException) {
        // sin Maps ni navegador
    }
}
