package com.example.chaski

// Un lugar turístico (LugarPrincipal de modelos.py).
// Ya NO está escrito aquí: viene de Firestore, colección "lugares" (ver LugaresFirebase.kt).
// Cada documento de Firestore se convierte en un LugarMotor.
data class LugarMotor(
    val clave: String,            // id del documento, ej. "sillustani"
    val nombre: String,
    val zona: String,
    val descripcion: String,
    val precio: String,           // texto corto: "Gratis" o "S/ 15 aprox."
    val nivelPrecio: String,      // "Bajo", "Mediano" o "Alto" (Categoría de precio del CSV)
    val duracion: String,
    val categorias: Set<String>,  // intereses que cubre: "arqueologia", "naturaleza", ...
    val dificultad: String,
    val transporte: String,
    val consejo: String,
    val latitud: Double,
    val longitud: Double,
    val provincia: String = "Puno",
    val fotoClave: String = "",   // nombre de la foto en drawable, ej. "isla_taquile"
    val motor: Boolean = false,   // true = uno de los 14 lugares que usan las reglas
    val orden: Int = 0,           // para mostrarlos siempre en el mismo orden
) {
    // la foto sigue en drawable: Firestore solo guarda su clave
    val foto: Int?
        get() = FOTOS[fotoClave] ?: fotoDe(nombre) ?: destinos.find { it.nombre == nombre }?.foto

    // NOMBRE_NIVEL de precios.py
    val nombreNivel: String
        get() = when (nivelPrecio) {
            "Bajo" -> "Accesible"
            "Mediano" -> "Intermedio"
            else -> "Premium"
        }
}

// Los 14 lugares del sistema experto (motor = true en Firestore), indexados por clave.
// Es un get(): se recalcula cada vez con lo último que llegó de Firestore.
val lugaresMotor: Map<String, LugarMotor>
    get() = Lugares.lista.filter { it.motor }.associateBy { it.clave }
