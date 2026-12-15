package com.example.chaski

import kotlin.math.pow
import kotlin.random.Random

// Una línea de "¿Por qué te lo recomendamos?"
data class LineaExplicacion(
    val regla: Int,
    val condiciones: String, // "te interesa la arqueología Y tienes medio día"
    val nombre: String, // lugar o ruta que concluyó
    val fuera: Boolean, // true == descartado por presupuesto
)

// Una tarjeta del carrusel "Más lugares según tus intereses"
data class Sugerencia(val lugar: LugarMotor, val match: Int)

// Todo lo que necesita ResultadoScreen (las variables que app.py manda a resultado.html)
data class Recomendacion(
    val lugar: LugarMotor?, // null == no hubo coincidencia
    val score: Double,
    val coincidencia: Double, // 0..1, la "Coincidencia IA"
    val fueraDePresupuesto: Boolean, // 0..1, qué parte de tus intereses cubre
    val explicacion: List<LineaExplicacion>,
    val rutas: List<String>,
    val sugerencias: List<Sugerencia>,
)

// Una conclusión con su score híbrido ya calculado
private data class Puntuada(val c: Conclusion, val score: Double, val coincidencia: Double)

// Presupuesto -> categorías de precio que puede pagar (PRECIOS_POR_PRESUPUESTO de app.py)
private val PRECIOS_POR_PRESUPUESTO = mapOf(
    Hechos.BAJO to setOf("Bajo"),
    Hechos.MEDIO to setOf("Bajo", "Mediano"),
    Hechos.ALTO to setOf("Bajo", "Mediano", "Alto"),
)

fun preciosPermitidos(hechos: List<String>): Set<String> =
    hechos.flatMap { PRECIOS_POR_PRESUPUESTO[it] ?: emptySet() }.toSet()
        .ifEmpty { setOf("Bajo", "Mediano", "Alto") }

// "interes_arqueologia" -> "arqueologia"
fun interesesDe(hechos: List<String>): Set<String> =
    hechos.filter { it.startsWith("interes_") }.map { it.removePrefix("interes_") }.toSet()

private fun lugarDe(conclusion: String): LugarMotor? =
    lugaresMotor[conclusion.removePrefix("recomendar_")]

// Lo mismo que hace la ruta /resultado de app.py, paso a paso
fun recomendar(hechos: List<String>, azar: Random = Random.Default): Recomendacion {
    // 1. Forward Chaining
    val motor = construirMotor()
    hechos.forEach { motor.agregarHecho(it) }
    val conclusiones = motor.inferir()
    val explicaciones = motor.explicaciones
    val intereses = interesesDe(hechos)

    // 2. Score híbrido == 0.50 reglas + 0.30 categorías + 0.10 popularidad + 0.10 satisfacción
    // (sin base de datos: popularidad 0 y satisfacción 4.0 para todos)
    val puntuadas = conclusiones.map { c ->
        val l = lugarDe(c.conclusion)
        val cat = if (intereses.isNotEmpty() && l != null)
            (intereses intersect l.categorias).size.toDouble() / intereses.size else 0.0
        val sat = if (l != null) SATISFACCION_INICIAL / 5.0 else 0.0
        val score = 0.50 * (minOf(c.puntaje, 5.0) / 5.0) + 0.30 * cat + 0.10 * 0.0 + 0.10 * sat
        Puntuada(c, score, cat)
    }

    // 3. Rotación: los empatados (bandas de 0.05) se barajan entre sí
    val ordenadas = puntuadas
        .groupBy { Math.round(it.score / 0.05) }
        .toSortedMap(compareByDescending { it })
        .values.flatMap { it.shuffled(azar) }

    // 4. Presupuesto: un lugar (o TODOS los de una ruta) debe caber
    val precios = preciosPermitidos(hechos)
    fun cabe(conclusion: String): Boolean {
        val l = lugarDe(conclusion)
        return if (l != null) l.nivelPrecio in precios
        else explicaciones.getValue(conclusion).condiciones.all { cabe(it) }
    }

    val lugares = ordenadas.filter { lugarDe(it.c.conclusion) != null }
    val rutas = ordenadas
        .filter { lugarDe(it.c.conclusion) == null && cabe(it.c.conclusion) }
        .map { it.c.detalle }
    val enPresupuesto = lugares.filter { cabe(it.c.conclusion) }
    val fueraDePresupuesto = lugares.isNotEmpty() && enPresupuesto.isEmpty()
    val candidatos = enPresupuesto.ifEmpty { lugares }.toMutableList()

    // 5. Ruleta entre los 3 mejores (peso score al cubo)
    if (candidatos.size > 1) {
        val pesos = candidatos.take(3).map { maxOf(it.score, 0.01).pow(3) }
        var tiro = azar.nextDouble() * pesos.sum()
        var elegido = 0
        while (elegido < pesos.lastIndex && tiro > pesos[elegido]) {
            tiro -= pesos[elegido]
            elegido++
        }
        candidatos.add(0, candidatos.removeAt(elegido)) // el elegido pasa al primer lugar
    }

    val top = candidatos.firstOrNull()
    val lugar = top?.let { lugarDe(it.c.conclusion) }

    // 6. Modo explicación: reglas disparadas en lenguaje natural
    val explicacion = if (lugar == null) emptyList() else ordenadas.map { p ->
        val exp = explicaciones.getValue(p.c.conclusion)
        LineaExplicacion(
            regla = exp.reglaNum,
            condiciones = exp.condiciones.joinToString(" Y ") { Hechos.ETIQUETAS[it] ?: it.replace('_', ' ') },
            nombre = lugarDe(p.c.conclusion)?.nombre
                ?: p.c.conclusion.removePrefix("recomendar_").replace('_', ' '),
            fuera = !cabe(p.c.conclusion),
        )
    }

    // 7. Más lugares: primero los que cubren TODOS tus intereses, luego los parciales
    val otros = lugaresMotor.values
        .filter { it != lugar && it.nivelPrecio in precios }
        .map { it to (it.categorias intersect intereses).size }
        .filter { (_, n) -> n > 0 }
        .shuffled(azar)
        .sortedByDescending { (_, n) -> n }
    val sugerencias = if (intereses.isEmpty()) emptyList() else
        otros.take(12).map { (l, n) -> Sugerencia(l, 100 * n / intereses.size) }

    return Recomendacion(
        lugar = lugar,
        score = top?.score ?: 0.0,
        coincidencia = top?.coincidencia ?: 0.0,
        fueraDePresupuesto = fueraDePresupuesto,
        explicacion = explicacion,
        rutas = if (lugar == null) emptyList() else rutas,
        sugerencias = sugerencias,
    )
}