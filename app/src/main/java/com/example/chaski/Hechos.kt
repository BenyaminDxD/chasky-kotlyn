package com.example.chaski
object Hechos {
    // clave interna (la que entiende el sistema experto) to texto del chip
    val INTERESES = linkedMapOf(
        "interes_arqueologia" to "Arqueología",
        "interes_naturaleza" to "Naturaleza",
        "interes_cultura" to "Cultura andina",
        "interes_misticismo" to "Misticismo",
        "interes_aventura" to "Aventura",
        "interes_fotografia" to "Fotografía",
        "interes_historia" to "Historia colonial",
        "interes_vivencial" to "Turismo vivencial",
        "interes_colonial" to "Arquitectura colonial",
    )

    const val POCAS_HORAS = "tiempo_pocas_horas"
    const val MEDIO_DIA = "tiempo_medio_dia"
    const val DIA_COMPLETO = "tiempo_dia_completo"

    const val BAJO = "presupuesto_bajo"
    const val MEDIO = "presupuesto_medio"
    const val ALTO = "presupuesto_alto"

    const val TRANSPORTE = "transporte_propio"

    // frase para explicar cada hecho en Resultado
    val ETIQUETAS = mapOf(
        "interes_arqueologia" to "te interesa la arqueología",
        "interes_naturaleza" to "te interesa la naturaleza y el lago",
        "interes_cultura" to "te interesa la cultura andina",
        "interes_misticismo" to "te interesa el misticismo",
        "interes_aventura" to "te interesa la aventura",
        "interes_fotografia" to "te interesa la fotografía",
        "interes_historia" to "te interesa la historia",
        "interes_colonial" to "te interesa lo colonial",
        "interes_vivencial" to "te interesa el turismo vivencial",
        POCAS_HORAS to "tienes pocas horas",
        MEDIO_DIA to "tienes medio día",
        DIA_COMPLETO to "tienes el día completo",
        BAJO to "prefieres gastar poco (modo ahorrador)",
        MEDIO to "aceptas entradas intermedias (modo equilibrado)",
        ALTO to "no tienes límite de gasto",
        TRANSPORTE to "tienes transporte propio",
    )

    // Igual que el POST de /preferencias en app.py
    fun construir(
        intereses: List<String>,
        tiempo: String,
        presupuesto: String,
        transportePropio: Boolean,
    ): List<String> = buildList {
        addAll(intereses)
        add(tiempo)
        if (tiempo == POCAS_HORAS) add(MEDIO_DIA)   // pocas horas también cubre medio día
        add(presupuesto)
        if (presupuesto == ALTO) add(MEDIO)         // alto también acepta precio medio
        if (transportePropio) add(TRANSPORTE)
    }
}