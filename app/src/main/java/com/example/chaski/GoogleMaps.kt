package com.example.chaski
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri

// Abre Google Maps con la ruta desde TU ubicación hasta el lugar.
// No necesita librería ni API key: es un Intent, Android busca qué app lo abre
// (la app de Google Maps si está instalada; si no, el navegador).
fun abrirEnGoogleMaps(context: Context, lugar: LugarMotor) {
    val uri = Uri.parse(
        "https://www.google.com/maps/dir/?api=1" +
                "&destination=${lugar.latitud},${lugar.longitud}" + // sin "origin" == desde donde estás
                "&travelmode=driving"
    )
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (e: ActivityNotFoundException) {
        // el teléfono no tiene ni Maps ni navegador: no hacemos nada
    }
}