package com.example.chaski

// ============================================================
// ÁRBOL DE DECISIONES: segundo modelo de IA del proyecto
// (arbol_decisiones.py pasado a Kotlin)
// El sistema experto evalúa TODAS las reglas a la vez; el árbol
// guía pregunta por pregunta, de la raíz hasta una hoja.
// ============================================================

// Un nodo del árbol. Si tiene claveLugar es una HOJA (recomendación final)
class NodoDecision(
    val pregunta: String = "",
    val opciones: Map<String, NodoDecision> = emptyMap(),   // respuesta -> nodo hijo
    val claveLugar: String? = null,                         // solo en las hojas
) {
    fun esHoja(): Boolean = claveLugar != null
}

// el árbol es fijo: object
object ArbolDecisiones {

    val raiz: NodoDecision = construirArbol()

    private fun construirArbol(): NodoDecision {
        // ── Nodos hoja (recomendaciones finales) ──
        val sillustani = NodoDecision(claveLugar = "sillustani")
        val pukara = NodoDecision(claveLugar = "pukara")
        val cutimbo = NodoDecision(claveLugar = "cutimbo")
        val uros = NodoDecision(claveLugar = "uros")
        val taquile = NodoDecision(claveLugar = "taquile")
        val amantani = NodoDecision(claveLugar = "amantani")
        val capachica = NodoDecision(claveLugar = "capachica")
        val juli = NodoDecision(claveLugar = "juli")
        val lampa = NodoDecision(claveLugar = "lampa")
        val aramuMuru = NodoDecision(claveLugar = "aramu_muru")
        val chucuito = NodoDecision(claveLugar = "chucuito")
        val catedral = NodoDecision(claveLugar = "catedral_puno")
        val kunturWasi = NodoDecision(claveLugar = "kuntur_wasi")

        // ── Nivel 2: preguntas de cada rama ──
        val arqueologiaDistancia = NodoDecision(
            "¿Prefieres quedarte cerca de Puno o viajar más lejos?",
            mapOf(
                "Cerca de Puno (menos de 35 km)" to NodoDecision(
                    "¿Turismo clásico o fuera de lo común?",
                    mapOf(
                        "Clásico y bien conservado" to sillustani,
                        "Poco concurrido y aventurero" to cutimbo,
                    ),
                ),
                "Más lejos (vale la pena el viaje)" to pukara,
            ),
        )

        val lagoExperiencia = NodoDecision(
            "¿Qué tipo de experiencia buscas en el lago?",
            mapOf(
                "Visita corta de medio día" to uros,
                "Día completo con caminata" to taquile,
                "Dormir con una familia local" to amantani,
            ),
        )

        val vivencialTipo = NodoDecision(
            "¿Isla o península?",
            mapOf(
                "Isla (Titicaca adentro)" to amantani,
                "Península (accesible por tierra)" to capachica,
            ),
        )

        val colonialTipo = NodoDecision(
            "¿Qué te atrae más?",
            mapOf(
                "Iglesias y arte virreinal" to juli,
                "Catacumbas y pueblo rosado" to lampa,
                "Algo rápido en el centro de Puno" to catedral,
            ),
        )

        val misticoTipo = NodoDecision(
            "¿Qué experiencia mística prefieres?",
            mapOf(
                "Portal de piedra legendario" to aramuMuru,
                "Templo de la fertilidad inca" to chucuito,
            ),
        )

        val rapidoTipo = NodoDecision(
            "¿Qué prefieres hacer en pocas horas?",
            mapOf(
                "Vista panorámica de la ciudad" to kunturWasi,
                "Visitar la catedral e iglesias" to catedral,
            ),
        )

        // ── Raíz ──
        return NodoDecision(
            "¿Qué tipo de experiencia buscas en Puno?",
            mapOf(
                "Arqueología preinca" to arqueologiaDistancia,
                "Lago Titicaca e islas" to lagoExperiencia,
                "Turismo vivencial con comunidades" to vivencialTipo,
                "Historia y arquitectura colonial" to colonialTipo,
                "Misticismo y espiritualidad" to misticoTipo,
                "Tengo pocas horas en la ciudad" to rapidoTipo,
            ),
        )
    }

    // recorre el árbol; null si el camino no existe
    fun navegar(camino: List<String>): NodoDecision? {
        var nodo = raiz
        for (respuesta in camino) {
            nodo = nodo.opciones[respuesta] ?: return null
        }
        return nodo
    }

    // lugar de la hoja (null en nodos internos)
    fun obtenerLugar(nodo: NodoDecision?): LugarMotor? {
        if (nodo == null || !nodo.esHoja()) return null   // los nodos internos no recomiendan
        return lugaresMotor[nodo.claveLugar!!]
    }
}
