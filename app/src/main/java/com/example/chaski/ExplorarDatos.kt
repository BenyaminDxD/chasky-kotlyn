package com.example.chaski


// Una fiesta, ceremonia o feria de "Cultura viva".
// No es un sitio al que se va: se vive en su pueblo y en su fecha.
data class CulturaViva(
    val nombre: String,
    val provincia: String,
    val distrito: String,
    val subtipo: String,       // "Fiestas religiosas-patronales", "Ferias"...
    val fecha: String,         // las FECHAS de cultura_viva.py
    val descripcion: String,   // "" si el CSV no trae descripción
    val categorias: Set<String>,
) {
    // "Acora, Puno"; si distrito y provincia son iguales, solo "Puno"
    val zona: String
        get() = if (distrito == provincia) provincia else "$distrito, $provincia"
}

// Las fiestas, ceremonias y ferias que tienen fecha en cultura_viva.py
val culturaViva = listOf(

    // ── Puno ──
    CulturaViva(
        "Festividad de la Virgen de la Candelaria",
        "Puno",
        "Puno",
        "Fiestas religiosas-patronales",
        "Febrero · día central 2 de febrero",
        "",
        setOf("cultura", "misticismo")
    ),

    CulturaViva(
        "Año Nuevo Andino",
        "Puno",
        "Puno",
        "Tradiciones",
        "21 de junio (solsticio de invierno)",
        "",
        setOf("cultura", "misticismo")
    ),

    CulturaViva(
        "Feria de Arte Popular en Miniatura - Alasitas",
        "Puno",
        "Puno",
        "Ferias Artesanales",
        "3 de mayo",
        "",
        setOf("cultura")
    ),

    CulturaViva(
        "Quqawi",
        "Puno",
        "Puno",
        "Costumbres",
        "Semana Santa (fecha móvil: marzo o abril)",
        "",
        setOf("cultura", "misticismo")
    ),

    CulturaViva(
        "Ceremonia del Apu Kankawi de Juruhuanani",
        "Puno",
        "Acora",
        "Costumbres",
        "Fecha variable · consultar en la comunidad",
        "",
        setOf("cultura", "misticismo")
    ),

    CulturaViva(
        "Festividad de la Santísima Virgen de Natividad de Culta",
        "Puno",
        "Acora",
        "Fiestas religiosas-patronales",
        "8 de septiembre",
        "",
        setOf("cultura", "misticismo")
    ),

    CulturaViva(
        "Festividad del Señor de Exaltación Pataza",
        "Puno",
        "Acora",
        "Fiestas religiosas-patronales",
        "14 de septiembre",
        "",
        setOf("cultura", "misticismo")
    ),

    CulturaViva(
        "Festividad Octava de la Virgen de la Natividad de Acora",
        "Puno",
        "Acora",
        "Fiestas religiosas-patronales",
        "Mediados de septiembre (octava del 8 de septiembre)",
        "",
        setOf("cultura", "misticismo")
    ),

    CulturaViva(
        "Mercado Ancestral de Acora",
        "Puno",
        "Acora",
        "Mercados",
        "Todos los domingos",
        "Mercado dominical con trueque tradicional entre pobladores.",
        setOf("cultura", "vivencial")
    ),

    // ── Azángaro ──
    CulturaViva(
        "Festividad de la Octava del Niño Jesús",
        "Azángaro",
        "Azángaro",
        "Fiestas religiosas-patronales",
        "Inicios de enero (octava de Navidad)",
        "",
        setOf("cultura", "misticismo")
    ),

    // ── Carabaya ──
    CulturaViva(
        "Festividad Patronal de la Virgen Inmaculada Concepción",
        "Carabaya",
        "Macusani",
        "Fiestas religiosas-patronales",
        "8 de diciembre",
        "",
        setOf("cultura", "misticismo")
    ),

    CulturaViva(
        "Fiesta Allincápac Raymi",
        "Carabaya",
        "Macusani",
        "Festivales",
        "24 de junio (Día del Campesino)",
        "Pago a la Pachamama y concurso de danzas folclóricas al pie del nevado Allincápac.",
        setOf("cultura", "misticismo")
    ),

    // ── Chucuito ──
    CulturaViva(
        "Festividad de la Exaltación de la Santa Cruz U Orqu Phista",
        "Chucuito",
        "Juli",
        "Fiestas religiosas-patronales",
        "14 de septiembre",
        "",
        setOf("cultura", "misticismo")
    ),

    CulturaViva(
        "Festividad Virgen de la Inmaculada Concepción",
        "Chucuito",
        "Juli",
        "Fiestas religiosas-patronales",
        "8 de diciembre",
        "",
        setOf("cultura", "misticismo")
    ),

    CulturaViva(
        "Roscasiri, Fiesta del Pan",
        "Chucuito",
        "Pomata",
        "Costumbres",
        "Primeros días de enero (cambio de autoridades)",
        "",
        setOf("cultura", "misticismo")
    ),

    // ── El Collao ──
    CulturaViva(
        "Feria dominical de Ilave",
        "El Collao",
        "Ilave",
        "Ferias",
        "Todos los domingos",
        "Mercado semanal, uno de los más grandes e importantes del sur andino.",
        setOf("cultura")
    ),

    // ── Huancané ──
    CulturaViva(
        "Festividad de la Santísima Cruz de Huancané",
        "Huancané",
        "Huancané",
        "Fiestas religiosas-patronales",
        "Mayo · día central 3 de mayo",
        "Festividad religiosa tradicional de mayo.",
        setOf("cultura", "misticismo")
    ),

    // ── Moho ──
    CulturaViva(
        "Festividad Señor de la Exaltación de Moho",
        "Moho",
        "Moho",
        "Fiestas religiosas-patronales",
        "14 de septiembre",
        "",
        setOf("cultura", "misticismo")
    ),

    // ── San Román ──
    CulturaViva(
        "Feria de Alasitas y la Fiesta de las Cruces",
        "San Román",
        "Juliaca",
        "Ferias Artesanales",
        "3 de mayo",
        "",
        setOf("cultura")
    ),

    // ── Sandia ──
    CulturaViva(
        "Festividad del Señor de Pacaypampa",
        "Sandia",
        "Sandia",
        "Fiestas religiosas-patronales",
        "Septiembre (octava hacia el 20 de septiembre)",
        "",
        setOf("cultura", "misticismo")
    ),

    // ── Yunguyo ──
    CulturaViva(
        "Festividad de San Francisco de Borja - Tata Pancho",
        "Yunguyo",
        "Yunguyo",
        "Fiestas religiosas-patronales",
        "Octubre · día central 10 de octubre",
        "",
        setOf("cultura", "misticismo")
    ),
)

// Provincia de cada lugar del motor (columna "Provincia" del CSV)
private val PROVINCIA_DE = mapOf(
    "sillustani" to "Puno",
    "uros" to "Puno",
    "taquile" to "Puno",
    "cutimbo" to "Puno",
    "amantani" to "Puno",
    "chucuito" to "Puno",
    "capachica" to "Puno",
    "catedral_puno" to "Puno",
    "kuntur_wasi" to "Puno",
    "museo_dreyer" to "Puno",
    "juli" to "Chucuito",
    "aramu_muru" to "El Collao",
    "lampa" to "Lampa",
    "pukara" to "Lampa",
)

/*
Propiedad de extensión: val LugarMotor.provincia le "agrega"
una propiedad a LugarMotor sin tocar LugaresMotor.kt.
Así no tienes que cambiar los 14 lugares.

S/ 8 y S/ 15 son los terciles que calcula precios.py con los
precios publicados de tu CSV (los mismos cortes que usa la web).

✅ Checkpoint:
Build > Make Project termina sin errores.

Si sale Unresolved reference: lugaresMotor o nivelPrecio,
te falta el Paso 1 del tutorial de Resultado.
*/

// Propiedad de extensión: LugarMotor no tiene provincia,
// se la "agregamos" desde afuera
val LugarMotor.provincia: String
    get() = PROVINCIA_DE[clave] ?: "Puno"

// Provincias sin repetir: Puno primero y luego en orden alfabético (como app.py)
val PROVINCIAS: List<String> =
    (lugaresMotor.values.map { it.provincia } +
            culturaViva.map { it.provincia })
        .distinct()
        .sortedWith(compareBy<String>({ it != "Puno" }, { it }))

// Los 9 intereses del proyecto (COLUMNAS_CATEGORIA de modelos.py),
// con su texto bonito
val CATEGORIAS = linkedMapOf(
    "arqueologia" to "Arqueología",
    "naturaleza" to "Naturaleza",
    "cultura" to "Cultura",
    "misticismo" to "Misticismo",
    "aventura" to "Aventura",
    "fotografia" to "Fotografía",
    "historia" to "Historia",
    "colonial" to "Colonial",
    "vivencial" to "Vivencial",
)

// Niveles de precio: "Bajo" -> "Accesible (gratis o hasta S/ 8)"
// S/ 8 y S/ 15 son los terciles que calcula precios.py con tu CSV
val NIVELES_PRECIO = linkedMapOf(
    "Bajo" to "Accesible (gratis o hasta S/ 8)",
    "Mediano" to "Intermedio (de S/ 8 a S/ 15)",
    "Alto" to "Premium (más de S/ 15)",
)

// La ruta /explorar de app.py: "" significa "sin filtro"
fun filtrarLugares(
    provincia: String,
    categoria: String,
    precio: String
): List<LugarMotor> =
    lugaresMotor.values.filter { l ->
        (provincia.isEmpty() || l.provincia == provincia) &&
                (categoria.isEmpty() || categoria in l.categorias) &&
                (precio.isEmpty() || l.nivelPrecio == precio)
    }

fun filtrarCultura(
    provincia: String,
    categoria: String
): List<CulturaViva> =
    culturaViva.filter { c ->
        (provincia.isEmpty() || c.provincia == provincia) &&
                (categoria.isEmpty() || categoria in c.categorias)
    }
