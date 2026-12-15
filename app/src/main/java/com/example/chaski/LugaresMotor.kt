package com.example.chaski

// Un lugar que el sistema experto puede recomendar (LugarPrincipal de modelos.py)
data class LugarMotor(
    val clave: String, // la "Clave del motor" del CSV, ej. "sillustani"
    val nombre: String, // IGUAL que en tu lista destinos, para encontrar la foto
    val zona: String,
    val descripcion: String,
    val precio: String, // texto corto: "Gratis" o "S/ 15 aprox."
    val nivelPrecio: String, // "Bajo", "Mediano" o "Alto" (Categoría de precio del CSV)
    val duracion: String,
    val categorias: Set<String>, // intereses que cubre: "arqueologia", "naturaleza", etc.
    val dificultad: String,
    val transporte: String,
    val consejo: String,
    val latitud: Double, // coordenadas del CSV, para abrir Google Maps
    val longitud: Double,
) {
    // Busca la foto en tu lista destinos por el nombre. null si todavía no la agregaste
    val foto: Int?
        get() = destinos.find { it.nombre == nombre }?.foto

    // "Accesible", "Intermedio" o "Premium", como NOMBRE_NIVEL de precios.py
    val nombreNivel: String
        get() = when (nivelPrecio) {
            "Bajo" -> "Accesible"
            "Mediano" -> "Intermedio"
            else -> "Premium"
        }
}

// Los 14 lugares que tienen "Clave del motor" en tu CSV.
// associateBy convierte la lista en un mapa: clave -> lugar
val lugaresMotor: Map<String, LugarMotor> = listOf(
    LugarMotor(
        "sillustani", "Chullpas de Sillustani", "Atuncolla, Puno",
        "Torres funerarias preincas de la cultura Qolla junto a la laguna Umayo.",
        "S/ 25 aprox.", "Alto", "3-4 horas",
        setOf("arqueologia", "naturaleza", "misticismo", "fotografia"),
        "Baja", "Tour organizado / taxi",
        "Lleva abrigo y protector solar. Mejor en la mañana.",
        -15.723518, -70.155137
    ),
    LugarMotor(
        "uros", "Islas Flotantes de los Uros", "Puno",
        "Islas artificiales de totora habitadas por la etnia Uros.",
        "S/ 15 aprox.", "Mediano", "3-4 horas",
        setOf("naturaleza", "cultura", "fotografia", "vivencial"),
        "Baja", "Lancha turística",
        "Sal temprano. Lleva efectivo para artesanías.",
        -15.818632, -69.968995
    ),
    LugarMotor(
        "taquile", "Isla Taquile", "Amantaní, Puno",
        "Isla quechua famosa por su textilería, Patrimonio Cultural Inmaterial UNESCO.",
        "S/ 20 aprox.", "Alto", "6-8 horas",
        setOf("naturaleza", "cultura", "aventura", "fotografia", "vivencial"),
        "Media", "Lancha turística",
        "Combina con Islas Uros. Prueba la trucha fresca.",
        -15.770025, -69.684767
    ),
    LugarMotor(
        "cutimbo", "Chullpas de Cutimbo", "Pichacani, Puno",
        "Torres funerarias con relieves de felinos, vizcachas y serpientes; pinturas rupestres de 8000 a.C.",
        "S/ 8 aprox.", "Bajo", "2-3 horas",
        setOf("arqueologia", "aventura", "fotografia"),
        "Media", "Transporte propio",
        "Ideal para fotógrafos y aventureros.",
        -16.020783, -70.005116
    ),
    LugarMotor(
        "pukara", "Complejo Arqueológico y Museo Lítico de Pucará", "Pucará, Lampa",
        "Centro ceremonial preincaico (pirámide Kalasaya) y museo con monolitos y cerámica Pucará.",
        "S/ 3 aprox.", "Bajo", "2-3 horas",
        setOf("arqueologia", "cultura"),
        "Baja", "Transporte propio / bus",
        "Combina con artesanía de toritos de Pucará.",
        -15.04563, -70.372454
    ),
    LugarMotor(
        "aramu_muru", "Portal Aramu Muru (Puerta de Hayu Marca)", "Ilave, El Collao",
        "Portal tallado en roca, considerado por algunos un sitio energético o interdimensional.",
        "Gratis", "Bajo", "1-2 horas",
        setOf("arqueologia", "misticismo", "aventura", "fotografia"),
        "Baja", "Transporte propio",
        "Lugar místico. Perfecto al atardecer.",
        -16.170688, -69.541038
    ),
    LugarMotor(
        "amantani", "Isla Amantaní", "Amantaní, Puno",
        "Turismo vivencial y alojamiento con familias locales; templos preincaicos en la cima.",
        "S/ 25 aprox.", "Alto", "1-2 días (incluye noche en la isla)",
        setOf("naturaleza", "cultura", "misticismo", "aventura", "fotografia", "vivencial"),
        "Media", "Lancha turística",
        "Lleva un pequeño regalo para la familia anfitriona.",
        -15.662617, -69.712383
    ),
    LugarMotor(
        "chucuito", "Templo de la Fertilidad (Inca Uyo)", "Chucuito, Puno",
        "Recinto con esculturas líticas fálicas de origen preincaico.",
        "S/ 6.50 aprox.", "Bajo", "1 hora",
        setOf("arqueologia", "misticismo", "fotografia"),
        "Baja", "Combi / colectivo",
        "Combínalo con una parada corta en el camino.",
        -15.892228, -69.888741
    ),
    LugarMotor(
        "juli", "Ciudad de Juli", "Juli, Chucuito",
        "La 'Roma de América': cuatro iglesias coloniales con arte virreinal.",
        "Gratis", "Bajo", "3-4 horas",
        setOf("fotografia", "historia", "colonial"),
        "Baja", "Bus / colectivo",
        "Visita el templo de San Pedro y San Juan de Letrán.",
        -16.213225, -69.459161
    ),
    LugarMotor(
        "lampa", "Templo Santiago Apóstol y Catacumbas", "Lampa",
        "Iglesia virreinal (1675-1776) con réplica de La Piedad de Miguel Ángel y catacumbas.",
        "S/ 3 aprox.", "Bajo", "2-3 horas",
        setOf("misticismo", "historia", "colonial"),
        "Baja", "Bus / colectivo",
        "Las catacumbas tienen restos humanos reales.",
        -15.365008, -70.366874
    ),
    LugarMotor(
        "capachica", "Península de Capachica", "Capachica, Puno",
        "Península con comunidades de turismo vivencial y miradores al Titicaca.",
        "S/ 2 aprox.", "Bajo", "1-2 días",
        setOf("naturaleza", "fotografia", "vivencial"),
        "Media", "Bus + combi / lancha",
        "Experiencia con familias locales y gastronomía típica.",
        -15.642099, -69.830689
    ),
    LugarMotor(
        "catedral_puno", "Catedral de Puno", "Puno",
        "Catedral de 1757 construida sobre el antiguo sitio ceremonial 'Supay Kancha'.",
        "Gratis", "Bajo", "30-45 minutos",
        setOf("historia", "colonial"),
        "Baja", "A pie",
        "Ideal si tienes pocas horas libres en la ciudad.",
        -15.840907, -70.028736
    ),
    LugarMotor(
        "kuntur_wasi", "Mirador Kuntur Wasi", "Puno",
        "Escultura metálica de un cóndor de 11 m (2003); vista panorámica de la bahía.",
        "Gratis", "Bajo", "1-2 horas",
        setOf("aventura", "fotografia"),
        "Media (escaleras)", "A pie / taxi",
        "Mejor al atardecer; lleva agua para la subida.",
        -15.847264, -70.030295
    ),
    LugarMotor(
        "museo_dreyer", "Museo Carlos Dreyer", "Puno",
        "Pinacoteca y piezas prehispánicas: orfebrería, cerámica, textiles y litos.",
        "S/ 15 aprox.", "Mediano", "1 hora",
        setOf("arqueologia", "cultura", "historia"),
        "Baja", "A pie",
        "Combínalo con la Catedral, están a pocas cuadras.",
        -15.840543, -70.028878
    ),
).associateBy { it.clave }