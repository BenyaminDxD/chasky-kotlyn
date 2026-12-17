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

// Los lugares turísticos viven en Firestore, colección "lugares".
// Un documento por lugar; el id del documento es la clave ("sillustani", "uros", ...).
//
// - La app ESCUCHA la colección: si cambias un lugar en Firebase Console, la app se actualiza sola.
// - Firestore guarda una copia en el teléfono (caché offline): sin internet usa la última copia.
// - La primera vez la colección está vacía: la app la llena con assets/lugares_semilla.json.
object Lugares {
    private val coleccion get() = FirebaseFirestore.getInstance().collection("lugares")

    // mutableStateOf: cuando cambian, Compose vuelve a dibujar las pantallas que los leen
    var lista by mutableStateOf<List<LugarMotor>>(emptyList())
        private set
    var cargando by mutableStateOf(true)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var escucha: ListenerRegistration? = null
    private var vacioEnServidor = false   // Firestore respondió "no hay lugares"
    private var subiendo = false
    private var appContext: Context? = null

    // Se llama una vez en MainActivity
    fun iniciar(context: Context) {
        appContext = context.applicationContext
        if (escucha != null) return

        // MetadataChanges.INCLUDE: también avisa cuando el servidor confirma "está vacía"
        escucha = coleccion.addSnapshotListener(MetadataChanges.INCLUDE) { snap, e ->
            if (e != null) {
                error = "No se pudieron leer los lugares: ${e.localizedMessage}"
                cargando = false
                return@addSnapshotListener
            }
            if (snap == null) return@addSnapshotListener

            lista = snap.documents.mapNotNull { desdeFirestore(it) }.sortedBy { it.orden }
            error = null

            // isFromCache = vino de la copia del teléfono, todavía no habló con el servidor
            vacioEnServidor = snap.isEmpty && !snap.metadata.isFromCache
            cargando = snap.isEmpty && snap.metadata.isFromCache
            if (vacioEnServidor) subirSemilla()
        }
    }

    // Se llama al iniciar sesión: si la colección estaba vacía, ahora sí se puede llenar
    fun alIniciarSesion() {
        if (vacioEnServidor) subirSemilla()
    }

    // Sube los 99 lugares de assets/lugares_semilla.json (solo si la colección está vacía).
    // Las reglas piden sesión iniciada para escribir, por eso espera al login.
    private fun subirSemilla() {
        val context = appContext ?: return
        if (subiendo) return
        if (Cuenta.usuarioActual == null) {
            error = "Inicia sesión para cargar los lugares por primera vez."
            return
        }
        subiendo = true
        cargando = true

        val texto = context.assets.open("lugares_semilla.json").bufferedReader().use { it.readText() }
        val json = JSONArray(texto)
        val lote = FirebaseFirestore.getInstance().batch()   // todo en una sola escritura
        for (i in 0 until json.length()) {
            val o = json.getJSONObject(i)
            val cats = o.getJSONArray("categorias")
            val datos = hashMapOf<String, Any>(
                "nombre" to o.getString("nombre"),
                "zona" to o.getString("zona"),
                "provincia" to o.getString("provincia"),
                "descripcion" to o.getString("descripcion"),
                "precio" to o.getString("precio"),
                "nivelPrecio" to o.getString("nivelPrecio"),
                "duracion" to o.getString("duracion"),
                "categorias" to List(cats.length()) { cats.getString(it) },
                "dificultad" to o.getString("dificultad"),
                "transporte" to o.getString("transporte"),
                "consejo" to o.getString("consejo"),
                "latitud" to o.getDouble("latitud"),
                "longitud" to o.getDouble("longitud"),
                "foto" to o.getString("foto"),
                "motor" to o.getBoolean("motor"),
                "orden" to i,
            )
            lote.set(coleccion.document(o.getString("clave")), datos)
        }
        lote.commit()
            .addOnSuccessListener { subiendo = false }   // la escucha recibe los lugares sola
            .addOnFailureListener { e ->
                subiendo = false
                cargando = false
                error = "No se pudieron subir los lugares (revisa las reglas de Firestore): ${e.localizedMessage}"
            }
    }

    // documento de Firestore -> LugarMotor (si falta el nombre, se ignora)
    private fun desdeFirestore(d: DocumentSnapshot): LugarMotor? {
        val nombre = d.getString("nombre") ?: return null
        return LugarMotor(
            clave = d.id,
            nombre = nombre,
            zona = d.getString("zona") ?: "",
            descripcion = d.getString("descripcion") ?: "",
            precio = d.getString("precio") ?: "",
            nivelPrecio = d.getString("nivelPrecio") ?: "Bajo",
            duracion = d.getString("duracion") ?: "",
            categorias = (d.get("categorias") as? List<*>)?.map { it.toString() }?.toSet() ?: emptySet(),
            dificultad = d.getString("dificultad") ?: "",
            transporte = d.getString("transporte") ?: "",
            consejo = d.getString("consejo") ?: "",
            latitud = d.getDouble("latitud") ?: 0.0,
            longitud = d.getDouble("longitud") ?: 0.0,
            provincia = d.getString("provincia") ?: "Puno",
            fotoClave = d.getString("foto") ?: "",
            motor = d.getBoolean("motor") ?: false,
            orden = d.getLong("orden")?.toInt() ?: 999,
        )
    }
}
