package com.example.chaski
data class Destino(
    val nombre: String,
    val zona: String,
    val descripcion: String,
    val foto: Int
)


val destinos = listOf(
    Destino("Isla Taquile", "Amantaní, Puno",
        "Isla quechua famosa por su textilería, Patrimonio Cultural Inmaterial UNESCO.",
        R.drawable.isla_taquile),
    Destino("Islas Flotantes de los Uros", "Puno",
        "Islas artificiales de totora habitadas por la etnia Uros.",
        R.drawable.islas_flotantes_de_los_uros),
    Destino("Catedral de Puno", "Puno",
        "Catedral de 1757 construida sobre el antiguo sitio ceremonial 'Supay Kancha'.",
        R.drawable.catedral_de_puno),
    Destino("Llachón", "Capachica, Puno",
        "Comunidad quechua pionera en turismo vivencial; miradores, kayak, textilería.",
        R.drawable.llachon),
)