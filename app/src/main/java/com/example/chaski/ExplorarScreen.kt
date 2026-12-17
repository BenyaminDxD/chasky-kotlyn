package com.example.chaski

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaski.ui.theme.*

@Composable
fun ExplorarScreen(modifier: Modifier = Modifier) {
    // filtros guardados con rememberSaveable (no se pierden al girar)
    var seccion by rememberSaveable { mutableStateOf("lugares") }   // "lugares" o "cultura"
    var provincia by rememberSaveable { mutableStateOf("") }        // "" = todas
    var categoria by rememberSaveable { mutableStateOf("") }
    var precio by rememberSaveable { mutableStateOf("") }

    val lugares = filtrarLugares(provincia, categoria, precio)
    val cultura = filtrarCultura(provincia, categoria)
    val total = if (seccion == "lugares") lugares.size else cultura.size

    // al cambiar de sección se limpian los filtros (igual que en la web)
    fun cambiarSeccion(nueva: String) {
        seccion = nueva
        provincia = ""
        categoria = ""
        precio = ""
    }

    // LazyColumn porque son ~100 lugares con foto: solo se dibuja lo visible
    LazyColumn(
        modifier = modifier.fillMaxSize().background(Fondo),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text("Explora la región Puno", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text(
                    "${PROVINCIAS.size} provincias · filtra por provincia, interés o precio",
                    fontSize = 13.sp, color = Color.Gray,
                )
            }
        }

        // botones de sección
        item {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BotonSeccion("Lugares", Icons.Filled.LocationOn, todosLosLugares.size,
                    elegido = seccion == "lugares", modifier = Modifier.weight(1f),
                    onClick = { cambiarSeccion("lugares") })
                BotonSeccion("Cultura viva", Icons.Filled.MusicNote, culturaViva.size,
                    elegido = seccion == "cultura", modifier = Modifier.weight(1f),
                    onClick = { cambiarSeccion("cultura") })
            }
        }

        // nota de Cultura viva
        if (seccion == "cultura") {
            item {
                Text(
                    "Fiestas, ceremonias, ferias y artesanía de Puno. No son un lugar fijo: se viven " +
                        "en su pueblo y en la fecha indicada en cada tarjeta.",
                    fontSize = 13.sp, color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }

        // filtros
        item { FilaFiltros("Todas las provincias", PROVINCIAS.associateWith { it }, provincia) { provincia = it } }
        item { FilaFiltros("Todos los intereses", CATEGORIAS, categoria) { categoria = it } }
        // el filtro de precio solo aplica a Lugares
        if (seccion == "lugares") {
            item { FilaFiltros("Todos los precios", NIVELES_PRECIO, precio) { precio = it } }
        }

        // contador de resultados
        item {
            Text(
                "$total resultados",
                fontSize = 13.sp, color = Color.Gray,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

        // lista de tarjetas (key para no mezclar estados al filtrar)
        val vacia = if (seccion == "lugares") lugares.isEmpty() else cultura.isEmpty()
        if (seccion == "lugares" && todosLosLugares.isEmpty()) {
            // todavía no llegan los lugares de Firestore (o hubo un error)
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (Lugares.cargando) CircularProgressIndicator(color = Primary)
                    Text(
                        Lugares.error ?: "Cargando lugares desde Firebase…",
                        fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            }
        } else if (vacia) {
            item { SinResultadosExplorar(onQuitarFiltros = { cambiarSeccion(seccion) }) }
        } else if (seccion == "lugares") {
            items(lugares, key = { it.clave }) { lugar ->
                Box(modifier = Modifier.padding(horizontal = 20.dp)) { TarjetaExplorar(lugar) }
            }
        } else {
            items(cultura, key = { it.nombre }) { fiesta ->
                Box(modifier = Modifier.padding(horizontal = 20.dp)) { TarjetaCultura(fiesta) }
            }
        }
    }
}

@Composable
fun BotonSeccion(
    texto: String,
    icono: ImageVector,
    cantidad: Int,
    elegido: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    // colores según si está elegido
    val fondo = if (elegido) Primary else Color.White
    val colorTexto = if (elegido) Color.White else Color.DarkGray

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(fondo)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icono, contentDescription = null, tint = colorTexto, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("$texto ($cantidad)", color = colorTexto, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun FilaFiltros(
    textoTodos: String,
    opciones: Map<String, String>,   // valor -> texto que se ve
    elegido: String,
    onElegir: (String) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            FilterChip(
                selected = elegido.isEmpty(),
                onClick = { onElegir("") },
                label = { Text(textoTodos) },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = PrimaryContainer,
                    selectedLabelColor = Color.White,
                ),
            )
        }
        items(opciones.toList()) { (valor, texto) ->
            FilterChip(
                selected = valor == elegido,
                onClick = { onElegir(valor) },
                label = { Text(texto) },
                shape = CircleShape,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = PrimaryContainer,
                    selectedLabelColor = Color.White,
                ),
            )
        }
    }
}

@Composable
fun ChipSuave(texto: String, fondo: Color, colorTexto: Color, icono: ImageVector? = null) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(fondo)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, tint = colorTexto, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(texto, color = colorTexto, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun InsigniaZona(zona: String, modifier: Modifier = Modifier) {
    Text(
        zona,
        fontSize = 12.sp,
        modifier = modifier
            .padding(12.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.9f))
            .padding(horizontal = 12.dp, vertical = 4.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TarjetaExplorar(lugar: LugarMotor) {
    // estado abierto/cerrado de cada tarjeta
    var abierta by remember(lugar.clave) { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(if (lugar.foto != null) 176.dp else 96.dp)) {
            FotoOGradiente(lugar.foto, Modifier.fillMaxSize())       // ResultadoScreen.kt
            CorazonFavorito(lugar.clave, Modifier.align(Alignment.TopStart).padding(8.dp))   // Favoritos.kt
            InsigniaZona(lugar.zona, Modifier.align(Alignment.TopEnd))
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(lugar.nombre, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(lugar.descripcion, fontSize = 13.sp, color = Color.DarkGray)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val textoPrecio = if (lugar.precio.isBlank()) lugar.nombreNivel
                else "${lugar.precio} · ${lugar.nombreNivel}"
                ChipSuave(textoPrecio, SecondaryFixed, OnSecondaryContainer, Icons.Filled.Payments)
                lugar.categorias.forEach { c ->
                    ChipSuave(CATEGORIAS[c] ?: c, Color(0xFFEFF4FF), Color.DarkGray)
                }
            }

            // el catálogo no trae todos estos datos, se muestran solo los que hay
            val datos = listOf(
                "Duración" to lugar.duracion,
                "Dificultad" to lugar.dificultad,
                "Transporte" to lugar.transporte,
                "Consejo" to lugar.consejo,
            ).filter { (_, valor) -> valor.isNotBlank() }
            if (datos.isNotEmpty()) {
                TextButton(onClick = { abierta = !abierta }) {
                    Text(if (abierta) "Menos datos" else "Más datos", color = Primary)
                    Icon(if (abierta) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null, tint = Primary)
                }
            }
            if (abierta) {
                datos.forEach { (etiqueta, valor) -> DatoExplorar(etiqueta, valor) }
            }

            BotonGoogleMaps(lugar)   // ResultadoScreen.kt
            BotonAlPlan(lugar.comoParada())   // PlanScreen.kt
        }
    }
}

@Composable
fun DatoExplorar(etiqueta: String, valor: String) {
    Row {
        Text("$etiqueta: ", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(valor, fontSize = 13.sp, color = Color.DarkGray)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TarjetaCultura(fiesta: CulturaViva) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(if (fiesta.foto != null) 176.dp else 96.dp)) {
            FotoOGradiente(fiesta.foto, Modifier.fillMaxSize())     // foto o degradado morado
            InsigniaZona(fiesta.zona, Modifier.align(Alignment.TopEnd))
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(fiesta.nombre, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            // fecha resaltada
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(PrimaryContainer)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Event, contentDescription = null, tint = OnPrimaryContainer,
                    modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(fiesta.fecha, color = OnPrimaryContainer, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            if (fiesta.descripcion.isNotEmpty()) {
                Text(fiesta.descripcion, fontSize = 13.sp, color = Color.DarkGray)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ChipSuave(fiesta.subtipo, Color(0xFFFFDBCF), Color(0xFF3A0A00))
                fiesta.categorias.forEach { c ->
                    ChipSuave(CATEGORIAS[c] ?: c, Color(0xFFEFF4FF), Color.DarkGray)
                }
            }
        }
    }
}

@Composable
fun SinResultadosExplorar(onQuitarFiltros: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(Icons.Filled.SearchOff, contentDescription = null, tint = SecondaryContainer,
            modifier = Modifier.size(40.dp))
        Text("No hay lugares con esos filtros. Prueba otra combinación.",
            color = Color.Gray, textAlign = TextAlign.Center)
        OutlinedButton(onClick = onQuitarFiltros, shape = CircleShape) {
            Text("Quitar filtros")
        }
    }
}
