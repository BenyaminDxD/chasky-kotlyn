package com.example.chaski

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.MetadataChanges
import org.json.JSONArray

// Los locales de comida y ocio viven en Firestore, colección "comida".
// Funciona IGUAL que Lugares (LugaresFirebase.kt):
// - al abrir la app se muestra al instante la copia local (assets/comida_semilla.json)
// - luego se escucha Firestore en tiempo real (addSnapshotListener) y se reemplaza con lo de la nube
// - caché offline del teléfono
// - si la colección está vacía, la app la llena con la semilla
// La distancia (Haversine) se sigue calculando en el teléfono con latitud/longitud.
object ComidaNube {
    private val coleccion get() = FirebaseFirestore.getInstance().collection("comida")

    var lista by mutableStateOf<List<LugarGastronomico>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var desdeLaNube by mutableStateOf(false)   // true = los datos ya vienen de Firestore
        private set

    private var escucha: ListenerRegistration? = null
    private var vacioEnServidor = false
    private var subiendo = false
    private var semilla: List<LugarGastronomico> = emptyList()

    // Se llama una vez en MainActivity
    fun iniciar(context: Context) {
        if (escucha != null) return
        semilla = leerSemilla(context)
        if (lista.isEmpty()) lista = semilla          // se ve algo YA, sin esperar a internet

        // MetadataChanges.INCLUDE: también avisa cuando el servidor confirma "está vacía"
        escucha = coleccion.addSnapshotListener(MetadataChanges.INCLUDE) { snap, e ->
            if (e != null) {
                cargando = false
                error = "No se pudo leer la colección comida (¿publicaste las reglas?): ${e.localizedMessage}"
                return@addSnapshotListener
            }
            if (snap == null) return@addSnapshotListener

            if (!snap.isEmpty) {
                lista = snap.documents.mapNotNull { desdeFirestore(it) }.sortedBy { it.orden }
                desdeLaNube = true
                cargando = false
                error = null
            } else if (!snap.metadata.isFromCache) {
                // el servidor dice que no hay nada: subir la semilla
                vacioEnServidor = true
                cargando = false
                subirSemilla()
            }
        }
    }

    // Se llama al iniciar sesión
    fun alIniciarSesion() {
        if (vacioEnServidor) subirSemilla()
    }

    // Sube los 21 locales a Firestore (solo si la colección está vacía)
    private fun subirSemilla() {
        if (subiendo || semilla.isEmpty()) return
        if (Cuenta.usuarioActual == null) return       // se intentará otra vez al iniciar sesión
        subiendo = true

        val lote = FirebaseFirestore.getInstance().batch()   // todo en una sola escritura
        semilla.forEach { l ->
            lote.set(coleccion.document(l.clave), hashMapOf<String, Any>(
                "nombre" to l.nombre,
                "categoria" to l.categoria,
                "rating" to l.rating,
                "resenas" to l.resenas,
                "direccion" to l.direccion,
                "precio" to l.precio,
                "tip" to l.tip,
                "latitud" to l.latitud,
                "longitud" to l.longitud,
                "foto" to l.fotoClave,
                "orden" to l.orden,
            ))
        }
        lote.commit()
            .addOnSuccessListener { subiendo = false; vacioEnServidor = false }   // la escucha recibe los datos sola
            .addOnFailureListener { e ->
                subiendo = false
                error = "No se pudieron subir los locales (revisa las reglas de Firestore): ${e.localizedMessage}"
            }
    }

    // assets/comida_semilla.json -> lista de LugarGastronomico
    private fun leerSemilla(context: Context): List<LugarGastronomico> {
        val texto = context.assets.open("comida_semilla.json").bufferedReader().use { it.readText() }
        val json = JSONArray(texto)
        return List(json.length()) { i ->
            val o = json.getJSONObject(i)
            LugarGastronomico(
                nombre = o.getString("nombre"),
                categoria = o.getString("categoria"),
                rating = o.getDouble("rating"),
                resenas = o.getInt("resenas"),
                direccion = o.getString("direccion"),
                precio = o.getString("precio"),
                tip = o.getString("tip"),
                latitud = o.getDouble("latitud"),
                longitud = o.getDouble("longitud"),
                clave = o.getString("clave"),
                fotoClave = o.getString("foto"),
                orden = i,
            )
        }
    }

    // documento de Firestore -> LugarGastronomico
    private fun desdeFirestore(d: DocumentSnapshot): LugarGastronomico? {
        val nombre = d.getString("nombre") ?: return null
        return LugarGastronomico(
            nombre = nombre,
            categoria = d.getString("categoria") ?: "Restaurantes",
            rating = d.getDouble("rating") ?: 0.0,
            resenas = d.getLong("resenas")?.toInt() ?: 0,
            direccion = d.getString("direccion") ?: "",
            precio = d.getString("precio") ?: "",
            tip = d.getString("tip") ?: "",
            latitud = d.getDouble("latitud") ?: 0.0,
            longitud = d.getDouble("longitud") ?: 0.0,
            clave = d.id,
            fotoClave = d.getString("foto") ?: "",
            orden = d.getLong("orden")?.toInt() ?: 999,
        )
    }
}
