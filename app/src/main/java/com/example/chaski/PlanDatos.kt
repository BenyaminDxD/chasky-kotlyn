package com.example.chaski

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.io.File
import java.io.FileOutputStream

// ── Tablas nuevas ──

// Lugar que agrega el usuario (su restaurante, heladería, mirador, etc.)
@Entity(tableName = "lugar_propio")
data class LugarPropio(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val categoria: String,          // una de CATEGORIAS_PROPIAS
    val latitud: Double,
    val longitud: Double,
    val foto: String? = null,       // ruta del archivo en filesDir, null = sin foto
    val comentario: String = "",
    val fecha: Long = System.currentTimeMillis(),
)

// Una parada del plan. tipo dice de dónde sale el lugar:
// "lugar" = catálogo (clave de lugarPorClave), "comida" = gastronomia (claveDe(nombre)),
// "propio" = LugarPropio (id como texto)
@Entity(tableName = "parada_plan")
data class ParadaPlan(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: String,
    val clave: String,
    val orden: Int,                 // posición en la ruta (0, 1, 2...)
    val fecha: Long = System.currentTimeMillis(),
)

@Dao
interface PlanDao {
    // mis lugares
    @Query("SELECT * FROM lugar_propio ORDER BY fecha DESC")
    fun lugaresPropios(): Flow<List<LugarPropio>>

    @Insert
    suspend fun guardarLugar(lugar: LugarPropio): Long

    @Query("DELETE FROM lugar_propio WHERE id = :id")
    suspend fun borrarLugar(id: Long)

    // el plan
    @Query("SELECT * FROM parada_plan ORDER BY orden")
    fun paradas(): Flow<List<ParadaPlan>>

    // el orden que le toca a una parada nueva (al final)
    @Query("SELECT COALESCE(MAX(orden), -1) + 1 FROM parada_plan")
    suspend fun siguienteOrden(): Int

    @Query("SELECT EXISTS(SELECT 1 FROM parada_plan WHERE tipo = :tipo AND clave = :clave)")
    fun estaEnPlan(tipo: String, clave: String): Flow<Boolean>

    @Insert
    suspend fun agregarParada(parada: ParadaPlan)

    @Update
    suspend fun actualizarParadas(paradas: List<ParadaPlan>)

    @Query("DELETE FROM parada_plan WHERE tipo = :tipo AND clave = :clave")
    suspend fun quitarParada(tipo: String, clave: String)

    @Query("DELETE FROM parada_plan")
    suspend fun vaciarPlan()
}

// categorías que puede elegir el usuario
val CATEGORIAS_PROPIAS = listOf(
    "Restaurante", "Heladería", "Café", "Bar", "Pollería",
    "Atractivo", "Mirador", "Hospedaje", "Tienda", "Otro",
)

// ── Parada "resuelta": lo que se muestra en pantalla, venga de donde venga ──
data class ParadaVista(
    val tipo: String,
    val clave: String,
    val nombre: String,
    val categoria: String,
    val latitud: Double,
    val longitud: Double,
    val foto: Int? = null,          // drawable (catálogo / comida)
    val fotoArchivo: String? = null, // archivo (lugar propio)
    val nota: String = "",          // zona, dirección o comentario
)

fun LugarMotor.comoParada() = ParadaVista(
    "lugar", clave, nombre, "Atractivo", latitud, longitud, foto = foto, nota = zona,
)

fun LugarGastronomico.comoParada() = ParadaVista(
    "comida", claveDe(nombre), nombre, categoria, latitud, longitud, foto = foto, nota = direccion,
)

fun LugarPropio.comoParada() = ParadaVista(
    "propio", id.toString(), nombre, categoria, latitud, longitud, fotoArchivo = foto, nota = comentario,
)

// de la fila de Room a la parada; null si el lugar ya no existe (ej. lo borraron)
fun resolverParada(p: ParadaPlan, propios: List<LugarPropio>): ParadaVista? = when (p.tipo) {
    "lugar" -> lugarPorClave[p.clave]?.comoParada()
    "comida" -> gastronomia.find { claveDe(it.nombre) == p.clave }?.comoParada()
    "propio" -> propios.find { it.id.toString() == p.clave }?.comoParada()
    else -> null
}

// ── Ruta del plan ──

// ordena por el vecino más cercano: desde el inicio va al más cerca, luego al más cerca de ese...
// no es la ruta perfecta pero para pocas paradas sale bien
fun ordenarPorCercania(paradas: List<ParadaVista>, latIni: Double, lonIni: Double): List<ParadaVista> {
    val quedan = paradas.toMutableList()
    val ruta = mutableListOf<ParadaVista>()
    var lat = latIni
    var lon = lonIni
    while (quedan.isNotEmpty()) {
        val siguiente = quedan.minBy { distanciaKm(lat, lon, it.latitud, it.longitud) }
        ruta.add(siguiente)
        quedan.remove(siguiente)
        lat = siguiente.latitud
        lon = siguiente.longitud
    }
    return ruta
}

// km sumando tramo por tramo (en línea recta)
fun distanciaTotalKm(paradas: List<ParadaVista>, latIni: Double? = null, lonIni: Double? = null): Double {
    var total = 0.0
    if (latIni != null && lonIni != null && paradas.isNotEmpty()) {
        total += distanciaKm(latIni, lonIni, paradas[0].latitud, paradas[0].longitud)
    }
    for (i in 1 until paradas.size) {
        val a = paradas[i - 1]
        val b = paradas[i]
        total += distanciaKm(a.latitud, a.longitud, b.latitud, b.longitud)
    }
    return total
}

// Google Maps acepta hasta 9 paradas intermedias + el destino
const val MAX_PARADAS_MAPS = 10

// Abre todo el plan en Google Maps: el último es el destino, los demás van como waypoints.
// Sin origin -> sale desde mi ubicación
fun abrirPlanEnGoogleMaps(context: Context, paradas: List<ParadaVista>, aPie: Boolean) {
    if (paradas.isEmpty()) return
    val ruta = paradas.take(MAX_PARADAS_MAPS)
    val destino = ruta.last()
    val intermedias = ruta.dropLast(1).joinToString("|") { "${it.latitud},${it.longitud}" }
    var url = "https://www.google.com/maps/dir/?api=1" +
        "&destination=${destino.latitud},${destino.longitud}" +
        "&travelmode=" + (if (aPie) "walking" else "driving")
    if (intermedias.isNotEmpty()) url += "&waypoints=" + Uri.encode(intermedias)
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (e: ActivityNotFoundException) {
        // sin Maps ni navegador
    }
}

// para revisar en Maps que las coordenadas estén bien (pone un pin)
fun verPuntoEnGoogleMaps(context: Context, lat: Double, lon: Double) {
    val uri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$lat,$lon")
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (e: ActivityNotFoundException) {
        // nada
    }
}

// ── Fotos de los lugares propios ──
// copio la imagen a la carpeta de la app; el permiso de la galería se pierde al cerrar la app

fun copiarFotoDeGaleria(context: Context, uri: Uri): String? = try {
    val archivo = nuevoArchivoFoto(context)
    context.contentResolver.openInputStream(uri)?.use { entrada ->
        FileOutputStream(archivo).use { salida -> entrada.copyTo(salida) }
    }
    archivo.absolutePath
} catch (e: Exception) {
    null
}

// archivo vacío donde la cámara va a escribir la foto
fun nuevoArchivoFoto(context: Context): File =
    File(context.filesDir, "lugar_${System.currentTimeMillis()}.jpg")

// borra la foto cuando se borra el lugar
fun borrarFoto(ruta: String?) {
    if (ruta != null) File(ruta).delete()
}
