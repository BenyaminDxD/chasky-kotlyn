package com.example.chaski

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// Local de gastronomía u ocio (tabla LugarGastronomia de database.py)
data class LugarGastronomico(
    val nombre: String,
    val categoria: String,     // Restaurantes, Bares, Vida Nocturna, ...
    val rating: Double,        // calificación de Google Maps
    val resenas: Int,          // número de reseñas en Google Maps
    val direccion: String,
    val precio: String,        // rango de consumo, ej. "Medio (S/30-60)"
    val tip: String,           // recomendación o dato útil
    val latitud: Double,
    val longitud: Double,
    val clave: String = "",    // id del documento en Firestore, ej. "mojsa_restaurant"
    val fotoClave: String = "", // nombre de la foto en drawable
    val orden: Int = 0,        // para mostrarlos siempre en el mismo orden
) {
    // como ficha() en modelos.py: "★★★★☆  4.4  (1,642 reseñas)"
    val calificacion: String
        get() {
            val llenas = rating.roundToInt()
            val estrellas = "★".repeat(llenas) + "☆".repeat(5 - llenas)
            return "$estrellas  $rating  (${"%,d".format(resenas)} reseñas)"
        }

    // la foto sigue en drawable: Firestore solo guarda su clave
    val foto: Int?
        get() = FOTOS[fotoClave] ?: fotoDe(nombre) ?: destinos.find { it.nombre == nombre }?.foto
}

// Orden fijo de las pestañas (ORDEN_CATEGORIAS_GASTRO de database.py)
val CATEGORIAS_COMIDA = listOf("Restaurantes", "Bares", "Vida Nocturna", "Heladerías", "Pollerías", "Parques")

// Los locales ya NO están escritos aquí: vienen de Firestore, colección "comida"
// (ver ComidaFirebase.kt). get(): siempre la lista más nueva.
val gastronomia: List<LugarGastronomico>
    get() = ComidaNube.lista

// locales de una categoría
fun localesDe(categoria: String): List<LugarGastronomico> =
    gastronomia.filter { it.categoria == categoria }

// Haversine: distancia en km entre dos puntos
fun distanciaKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0                                   // radio de la Tierra en km
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2)
    return r * 2 * atan2(sqrt(a), sqrt(1 - a))
}

// texto de distancia (m o km)
fun textoDistancia(km: Double): String =
    if (km < 1) "${(km * 1000).roundToInt()} m de ti" else "${"%.1f".format(km)} km de ti"

// sobrecarga de abrirEnGoogleMaps para locales de comida
fun abrirEnGoogleMaps(context: Context, local: LugarGastronomico) {
    val uri = Uri.parse(
        "https://www.google.com/maps/dir/?api=1" +
            "&destination=${local.latitud},${local.longitud}" +
            "&travelmode=walking"                    // en el centro se va a pie
    )
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (e: ActivityNotFoundException) {
        // sin Maps ni navegador
    }
}
