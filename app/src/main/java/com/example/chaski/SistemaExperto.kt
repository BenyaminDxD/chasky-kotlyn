package com.example.chaski
// Una regla: SI se cumplen TODAS las condiciones ENTONCES se agrega la conclusión
data class Regla(
    val condiciones: List<String>,
    val conclusion: String,
    val detalle: String,
    val puntaje: Double,
)

// Una recomendación que salió del motor
data class Conclusion(
    val conclusion: String, // ej. "recomendar_sillustani"
    val detalle: String,
    val reglaNum: Int, // número de regla (para "¿Por qué?")
    val puntaje: Double,
)

// Qué condiciones hicieron aparecer una conclusión
data class Explicacion(val condiciones: List<String>, val reglaNum: Int)

// Motor de inferencia con Forward Chaining (clase SistemaExperto de Python)
class SistemaExperto {
    private val reglas = mutableListOf<Regla>() // base de conocimiento
    private val hechos = mutableSetOf<String>() // memoria de trabajo
    private val _explicaciones = mutableMapOf<String, Explicacion>()

    // Solo lectura desde afuera (encapsulamiento): se entrega una copia
    val explicaciones: Map<String, Explicacion>
        get() = _explicaciones.toMap()

    fun agregarRegla(condiciones: List<String>, conclusion: String, detalle: String, puntaje: Double) {
        reglas.add(Regla(condiciones, conclusion, detalle, puntaje))
    }

    fun agregarHecho(hecho: String) {
        hechos.add(hecho)
    }

    fun inferir(): List<Conclusion> {
        val conclusiones = mutableListOf<Conclusion>()
        _explicaciones.clear()
        val disparada = BooleanArray(reglas.size) // una bandera por regla, todas en false
        var huboCambio = true

        while (huboCambio) { // repite mientras aparezcan hechos nuevos
            huboCambio = false
            reglas.forEachIndexed { i, regla ->
                // containsAll == "all(c in hechos for c in condiciones)" de Python
                if (!disparada[i] && hechos.containsAll(regla.condiciones)) {
                    disparada[i] = true
                    hechos.add(regla.conclusion) // el hecho derivado entra a la memoria
                    if (regla.conclusion.startsWith("recomendar_")) {
                        conclusiones.add(Conclusion(regla.conclusion, regla.detalle, i + 1, regla.puntaje))
                    }
                    _explicaciones[regla.conclusion] = Explicacion(regla.condiciones, i + 1)
                    huboCambio = true
                }
            }
        }

        // De mayor a menor puntaje y sin repetidos (cada lugar una sola vez)
        return conclusiones.sortedByDescending { it.puntaje }.distinctBy { it.conclusion }
    }
}

// Sin base de datos, todos los lugares parten con satisfacción 4.0 (igual que database.py)
const val SATISFACCION_INICIAL = 4.0

// Las mismas 36 reglas de construir_motor() en sistema_experto.py
fun construirMotor(): SistemaExperto {
    val motor = SistemaExperto()

    // Regla que recomienda un lugar. El detalle se arma con los datos del lugar
    fun lugar(condiciones: List<String>, clave: String, texto: String) {
        val l = lugaresMotor.getValue(clave)
        motor.agregarRegla(
            condiciones,
            "recomendar_$clave",
            "${l.nombre}: $texto | Entrada: ${l.precio} | Duración: ${l.duracion}",
            SATISFACCION_INICIAL,
        )
    }

    // Lugares originales
    lugar(listOf("interes_arqueologia", "tiempo_medio_dia"), "sillustani", "Torres funerarias preincas.")
    lugar(listOf("interes_arqueologia", "tiempo_dia_completo"), "sillustani", "Visita extendida con caminata.")
    lugar(listOf("interes_historia", "tiempo_medio_dia"), "sillustani", "Ideal para amantes de la historia.")
    lugar(listOf("interes_naturaleza", "tiempo_dia_completo"), "uros", "Islas flotantes en el Titicaca.")
    lugar(listOf("interes_cultura", "tiempo_dia_completo"), "uros", "Experiencia cultural con la comunidad Uro.")
    lugar(listOf("interes_fotografia", "tiempo_medio_dia"), "uros", "Paisajes únicos para fotografía.")
    lugar(listOf("interes_cultura", "tiempo_dia_completo", "presupuesto_medio"), "taquile", "Textiles UNESCO y tradiciones.")
    lugar(listOf("interes_aventura", "tiempo_dia_completo"), "taquile", "Senderismo con vistas al Titicaca.")
    lugar(listOf("interes_arqueologia", "presupuesto_bajo"), "cutimbo", "Chullpas y pinturas rupestres.")
    lugar(listOf("interes_aventura", "presupuesto_bajo"), "cutimbo", "Aventura fuera del turismo masivo.")
    lugar(listOf("interes_arqueologia", "transporte_propio"), "pukara", "Ciudad preinca con museo.")
    lugar(listOf("interes_historia", "transporte_propio"), "pukara", "Museo con piezas de la cultura Pukara.")
    lugar(listOf("interes_misticismo", "presupuesto_bajo"), "aramu_muru", "Entrada gratuita. Espiritualidad andina.")
    lugar(listOf("interes_misticismo", "transporte_propio"), "aramu_muru", "Portal de piedra inca.")
    lugar(listOf("interes_fotografia", "transporte_propio"), "aramu_muru", "Fotografía única al atardecer.")

    // Lugares nuevos
    lugar(listOf("interes_vivencial", "tiempo_dia_completo"), "amantani", "Turismo vivencial con familias de la isla.")
    lugar(listOf("interes_naturaleza", "tiempo_dia_completo", "presupuesto_medio"), "amantani", "Cerros Pachatata y Pachamama con vista al lago.")
    lugar(listOf("interes_misticismo", "transporte_propio"), "chucuito", "Templo de la Fertilidad (Inca Uyo).")
    lugar(listOf("interes_historia", "presupuesto_bajo"), "chucuito", "Sitio inca-colonial muy cercano a Puno.")
    lugar(listOf("interes_colonial", "transporte_propio"), "juli", "Cuatro iglesias coloniales, la Roma de América.")
    lugar(listOf("interes_historia", "tiempo_dia_completo"), "juli", "Arte y arquitectura religiosa virreinal.")
    lugar(listOf("interes_colonial", "presupuesto_bajo"), "lampa", "Catacumbas y la Capilla Sixtina del Altiplano.")
    lugar(listOf("interes_misticismo", "transporte_propio"), "lampa", "Catacumbas con restos humanos, ambiente único.")
    lugar(listOf("interes_vivencial", "presupuesto_medio"), "capachica", "Turismo vivencial en la península Capachica.")
    lugar(listOf("interes_naturaleza", "tiempo_dia_completo"), "capachica", "Miradores naturales y comunidades locales.")
    lugar(listOf("interes_colonial", "tiempo_pocas_horas"), "catedral_puno", "Catedral barroca-mestiza en la Plaza de Armas.")
    lugar(listOf("interes_historia", "tiempo_pocas_horas"), "catedral_puno", "Patrimonio religioso del centro histórico.")
    lugar(listOf("interes_fotografia", "tiempo_pocas_horas"), "kuntur_wasi", "Vista panorámica de Puno y el lago.")
    lugar(listOf("interes_aventura", "presupuesto_bajo"), "kuntur_wasi", "Caminata corta con recompensa visual.")
    lugar(listOf("interes_arqueologia", "tiempo_pocas_horas"), "museo_dreyer", "Colección arqueológica y colonial.")
    lugar(listOf("interes_historia", "presupuesto_bajo"), "museo_dreyer", "Museo con piezas precolombinas.")

    // Rutas combinadas: sus condiciones son CONCLUSIONES de otras reglas
    motor.agregarRegla(
        listOf("recomendar_sillustani", "recomendar_cutimbo"),
        "recomendar_ruta_arqueologica",
        "RUTA ARQUEOLÓGICA: Sillustani (mañana) + Cutimbo (tarde). Transporte propio.",
        4.5
    )
    motor.agregarRegla(
        listOf("recomendar_uros", "recomendar_taquile"),
        "recomendar_ruta_lago",
        "RUTA DEL LAGO: Islas Uros (mañana) + Isla Taquile (tarde). Costo S/ 80-150.",
        4.8
    )
    motor.agregarRegla(
        listOf("recomendar_catedral_puno", "recomendar_museo_dreyer"),
        "recomendar_ruta_ciudad",
        "RUTA CIUDAD DE PUNO: Catedral + Museo Carlos Dreyer + Mirador Kuntur Wasi, todo a pie.",
        4.2
    )
    motor.agregarRegla(
        listOf("recomendar_amantani", "recomendar_capachica"),
        "recomendar_ruta_vivencial",
        "RUTA VIVENCIAL: Amantaní (noche en familia) + Capachica/Llachón. 2 días.",
        4.6
    )
    motor.agregarRegla(
        listOf("recomendar_juli", "recomendar_lampa"),
        "recomendar_ruta_colonial",
        "RUTA COLONIAL: Juli (Roma de América) + Lampa (Ciudad Rosada).",
        4.3
    )

    return motor
}