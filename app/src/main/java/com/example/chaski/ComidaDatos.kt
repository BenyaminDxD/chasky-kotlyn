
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

// Un local de gastronomía u ocio
data class LugarGastronomico(
    val nombre: String,
    val categoria: String,
    val rating: Double,
    val resenas: Int,
    val direccion: String,
    val precio: String,
    val tip: String,
    val latitud: Double,
    val longitud: Double,
) {
    // Calificación con estrellas
    val calificacion: String
        get() {
            val llenas = rating.roundToInt()
            val estrellas =
                "★".repeat(llenas) + "☆".repeat(5 - llenas)

            return "$estrellas $rating (${"%,d".format(resenas)} reseñas)"
        }

    // Buscar fotografía en la lista de destinos
    val foto: Int?
        get() = destinos.find { it.nombre == nombre }?.foto
}

// Orden de las categorías
val CATEGORIAS_COMIDA = listOf(
    "Restaurantes",
    "Bares",
    "Vida Nocturna",
    "Heladerías",
    "Pollerías",
    "Parques"
)

// Lista de los 21 establecimientos
val gastronomia = listOf(

    LugarGastronomico(
        "Mojsa Restaurant", "Restaurantes", 4.4, 1642,
        "Jr. Lima 635, Puno",
        "Medio (S/30-60)",
        "Cocina puneña gourmet. Recomendado: alpaca a la parrilla y trucha curada.",
        -15.8404, -70.0276
    ),

    LugarGastronomico(
        "Sushi Ten Bento", "Restaurantes", 4.8, 309,
        "Ancash 239, Puno",
        "Medio-alto (S/40-70)",
        "Único restaurante japonés auténtico de la ciudad.",
        -15.8420, -70.0284
    ),

    LugarGastronomico(
        "PIZZCO Pizzas & Drinks", "Restaurantes", 4.8, 424,
        "Jr. Puno 513, Puno",
        "Medio (S/25-45)",
        "Pizzas artesanales, buen ambiente, abierto hasta las 11:30pm.",
        -15.8411, -70.0283
    ),

    LugarGastronomico(
        "Cafe Bar de la Casa del Corregidor", "Restaurantes", 4.3, 1058,
        "Jr. Deustua 576, Puno",
        "Medio (S/20-40)",
        "Patio colonial muy bonito, ideal para desayuno o brunch.",
        -15.8404, -70.0288
    ),

    LugarGastronomico(
        "The Secret Beer Bar Pilsencita", "Bares", 4.9, 163,
        "Centro de Puno (cerca de Jr. Lima)",
        "Medio (S/15-30)",
        "Bar escondido tipo 'speakeasy' con cervezas artesanales peruanas.",
        -15.8402, -70.0271
    ),

    LugarGastronomico(
        "Positive Rock 'n Reggae", "Bares", 4.3, 276,
        "Jr. Lima 378, Puno",
        "Medio (S/15-35)",
        "Música en vivo, buenos cócteles (Coca Sour), ambiente relajado.",
        -15.8388, -70.0281
    ),

    LugarGastronomico(
        "Discoteca Bryndis", "Vida Nocturna", 4.5, 2,
        "Jr. Libertad 235, Puno",
        "Medio",
        "Discoteca local bien calificada (pocas reseñas todavía).",
        -15.8390, -70.0272
    ),

    LugarGastronomico(
        "Bonnelato", "Heladerías", 4.8, 38,
        "Av. Circunvalación Sur 603, Puno",
        "Medio (S/5-10)",
        "Helados artesanales de sabores andinos únicos.",
        -15.8446, -70.0277
    ),

    LugarGastronomico(
        "Julpi Gelato", "Heladerías", 4.0, 21,
        "Moquegua 334, Puno",
        "Bajo (S/3-8)",
        "Gelato italiano, sabores locales como chicha morada.",
        -15.8400, -70.0263
    ),

    LugarGastronomico(
        "Plaza Mayor de Puno", "Parques", 4.4, 10529,
        "Centro histórico de Puno",
        "Gratuito",
        "Plaza principal junto a la Catedral. Ideal para caminar al atardecer.",
        -15.8406, -70.0280
    ),

    LugarGastronomico(
        "Pino Park", "Parques", 4.3, 5317,
        "Jr. Lima, Puno",
        "Gratuito",
        "Parque rodeado de restaurantes y tiendas.",
        -15.8378, -70.0281
    ),

    LugarGastronomico(
        "Parque de la Cultura", "Parques", 4.0, 715,
        "Jr. Cahuide 204, Puno",
        "Gratuito",
        "Cerca del mercado central, buen lugar para ver la vida local.",
        -15.8387, -70.0242
    ),

    LugarGastronomico(
        "Pollería Parador Chicken", "Pollerías", 4.0, 0,
        "Jr. Lima, Puno (cdra. 3, cerca de Parque Pino)",
        "Bajo-medio (S/15-25)",
        "Pollo a la brasa, buena opción para grupos.",
        -15.8372365, -70.0265899
    ),

    LugarGastronomico(
        "Pollería El Rancho", "Pollerías", 4.0, 0,
        "Jr. Lima, Puno (cdra. 3)",
        "Bajo-medio (S/15-25)",
        "Pollo a la brasa, cerca del Parador Chicken.",
        -15.8373863, -70.0270805
    ),

    LugarGastronomico(
        "Helados Chep's", "Heladerías", 4.0, 0,
        "Jr. Lima, Puno (frente al Parque Pino)",
        "Bajo (S/3-8)",
        "Heladería clásica de la calle Lima, ideal para el paseo por el centro.",
        -15.8382183, -70.0281396
    ),

    LugarGastronomico(
        "Ekekos Restobar Pizzeria", "Restaurantes", 4.0, 0,
        "Jr. Lima 365, Puno",
        "Medio (S/20-40)",
        "Pizzas a leña y platos de pasta, abierto hasta tarde, ambiente internacional.",
        -15.8382183, -70.0281396
    ),

    LugarGastronomico(
        "Moha", "Bares", 4.0, 0,
        "Jr. Lima, Puno (zona de bares del centro)",
        "Medio (S/20-40)",
        "Lounge bar de la calle Lima.",
        -15.8382183, -70.0281396
    ),

    LugarGastronomico(
        "Pacha", "Vida Nocturna", 4.0, 0,
        "Jr. Lima, Puno (zona de bares del centro)",
        "Medio (S/20-40)",
        "Discoteca/lounge de la calle Lima.",
        -15.8382183, -70.0281396
    ),

    LugarGastronomico(
        "Tulipans Restaurant & Pizzeria", "Restaurantes", 4.0, 0,
        "Jr. Lima, Puno",
        "Medio (S/20-40)",
        "Restaurante y pizzería en la calle Lima.",
        -15.8382183, -70.0281396
    ),

    LugarGastronomico(
        "Domino", "Vida Nocturna", 4.0, 0,
        "Puno (centro)",
        "Medio (S/20-40)",
        "Local de vida nocturna del centro de Puno.",
        -15.8391972, -70.0282227
    ),

    LugarGastronomico(
        "The Simp Zone", "Bares", 4.0, 0,
        "Puno (centro)",
        "Medio (S/20-40)",
        "Bar del centro de Puno.",
        -15.8383057, -70.0287629
    ),
)

// Filtrar los locales por categoría
fun localesDe(categoria: String): List<LugarGastronomico> =
    gastronomia.filter { it.categoria == categoria }

// Fórmula de Haversine: distancia entre dos puntos GPS
fun distanciaKm(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Double {
    val r = 6371.0

    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)

    val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) *
            cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)

    return r * 2 * atan2(sqrt(a), sqrt(1 - a))
}

// Mostrar distancia en metros o kilómetros
fun textoDistancia(km: Double): String =
    if (km < 1) {
        "${(km * 1000).roundToInt()} m de ti"
    } else {
        "${"%.1f".format(km)} km de ti"
    }

// Abrir Google Maps para un establecimiento
fun abrirEnGoogleMaps(
    context: Context,
    local: LugarGastronomico
) {
    val uri = Uri.parse(
        "https://www.google.com/maps/dir/?api=1" +
                "&destination=${local.latitud},${local.longitud}" +
                "&travelmode=walking"
    )

    try {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, uri)
        )
    } catch (e: ActivityNotFoundException) {
        // No hay Maps ni navegador disponible
    }
}
