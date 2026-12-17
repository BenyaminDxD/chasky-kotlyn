package com.example.chaski

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.automirrored.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.example.chaski.ui.theme.*
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun rememberPlanDao(): PlanDao {
    val context = LocalContext.current
    return remember { MiViajeDb.get(context).planDao() }
}

// foto de una parada: drawable, archivo del usuario o degradado
@Composable
fun FotoParada(parada: ParadaVista, modifier: Modifier = Modifier) {
    if (parada.fotoArchivo != null) {
        AsyncImage(model = File(parada.fotoArchivo), contentDescription = null,
            contentScale = ContentScale.Crop, modifier = modifier)
    } else {
        FotoOGradiente(parada.foto, modifier)   // ResultadoScreen.kt
    }
}

// agrega o quita una parada del plan (lo uso en Comida, Explorar, Mis lugares y el selector)
@Composable
fun rememberEnPlan(parada: ParadaVista): Pair<Boolean, () -> Unit> {
    val dao = rememberPlanDao()
    val scope = rememberCoroutineScope()
    val enPlan by remember(parada.tipo, parada.clave) { dao.estaEnPlan(parada.tipo, parada.clave) }
        .collectAsState(initial = false)
    val cambiar = {
        scope.launch {
            if (enPlan) dao.quitarParada(parada.tipo, parada.clave)
            else dao.agregarParada(ParadaPlan(tipo = parada.tipo, clave = parada.clave, orden = dao.siguienteOrden()))
        }
        Unit
    }
    return enPlan to cambiar
}

// versión ícono (va al lado de otros botones)
@Composable
fun IconoAlPlan(parada: ParadaVista) {
    val (enPlan, cambiar) = rememberEnPlan(parada)
    FilledIconButton(
        onClick = cambiar,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = if (enPlan) SecondaryContainer else OnPrimaryContainer,
            contentColor = if (enPlan) Color.White else Primary,
        ),
    ) {
        Icon(if (enPlan) Icons.AutoMirrored.Filled.PlaylistAddCheck else Icons.AutoMirrored.Filled.PlaylistAdd,
            contentDescription = if (enPlan) "Quitar del plan" else "Agregar al plan")
    }
}

// versión botón ancho
@Composable
fun BotonAlPlan(parada: ParadaVista, modifier: Modifier = Modifier) {
    val (enPlan, cambiar) = rememberEnPlan(parada)
    OutlinedButton(onClick = cambiar, shape = CircleShape, modifier = modifier.fillMaxWidth().height(44.dp)) {
        Icon(if (enPlan) Icons.AutoMirrored.Filled.PlaylistAddCheck else Icons.AutoMirrored.Filled.PlaylistAdd,
            contentDescription = null, tint = Primary)
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (enPlan) "En mi plan (quitar)" else "Agregar a mi plan", color = Primary)
    }
}

@Composable
fun PlanScreen(onMisLugares: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val dao = rememberPlanDao()
    val scope = rememberCoroutineScope()
    val filas by remember { dao.paradas() }.collectAsState(initial = emptyList())
    val propios by remember { dao.lugaresPropios() }.collectAsState(initial = emptyList())
    val ubicacion = rememberMiUbicacion()          // Ubicacion.kt
    var aPie by remember { mutableStateOf(true) }
    var mostrarSelector by remember { mutableStateOf(false) }

    // fila de Room + cómo se ve; se saltan las que ya no existen
    val plan = filas.mapNotNull { f -> resolverParada(f, propios)?.let { f to it } }
    val paradas = plan.map { it.second }
    val miPos = ubicacion as? EstadoUbicacion.Lista
    val totalKm = distanciaTotalKm(paradas, miPos?.latitud, miPos?.longitud)

    // guarda el orden nuevo en Room
    fun guardarOrden(nuevo: List<Pair<ParadaPlan, ParadaVista>>) {
        scope.launch {
            dao.actualizarParadas(nuevo.mapIndexed { i, (fila, _) -> fila.copy(orden = i) })
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Fondo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column {
            Text("Mi plan", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(
                if (paradas.isEmpty()) "Arma tu ruta con restaurantes, heladerías y lugares"
                else "${paradas.size} parada(s) · ${"%.1f".format(totalKm)} km aprox. en línea recta",
                fontSize = 13.sp, color = Color.Gray,
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { mostrarSelector = true },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Agregar paradas")
            }
            OutlinedButton(onClick = onMisLugares, shape = CircleShape, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.AddLocationAlt, contentDescription = null, tint = Primary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Mis lugares", color = Primary)
            }
        }

        if (paradas.isEmpty()) {
            PlanVacio()
        } else {
            EstadoUbicacionFila(ubicacion)     // ComidaScreen.kt

            // a pie / en auto
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected = aPie, onClick = { aPie = true }, label = { Text("A pie") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.DirectionsWalk, contentDescription = null) })
                FilterChip(selected = !aPie, onClick = { aPie = false }, label = { Text("En auto") },
                    leadingIcon = { Icon(Icons.Filled.DirectionsCar, contentDescription = null) })
                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    // empieza desde donde estoy; si no hay GPS, desde la primera parada
                    val lat = miPos?.latitud ?: paradas[0].latitud
                    val lon = miPos?.longitud ?: paradas[0].longitud
                    val ordenadas = ordenarPorCercania(paradas, lat, lon)
                    guardarOrden(ordenadas.map { v -> plan.first { it.second == v } })
                }) {
                    Icon(Icons.Filled.Route, contentDescription = null, tint = Primary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ordenar", color = Primary)
                }
            }

            // las paradas numeradas
            plan.forEachIndexed { i, (_, parada) ->
                val anterior = paradas.getOrNull(i - 1)
                val tramo = when {
                    anterior != null -> distanciaKm(anterior.latitud, anterior.longitud, parada.latitud, parada.longitud)
                    miPos != null -> distanciaKm(miPos.latitud, miPos.longitud, parada.latitud, parada.longitud)
                    else -> null
                }
                FilaParada(
                    numero = i + 1,
                    parada = parada,
                    tramoKm = tramo,
                    desdeMi = anterior == null,
                    puedeSubir = i > 0,
                    puedeBajar = i < plan.lastIndex,
                    onSubir = { guardarOrden(plan.toMutableList().apply { add(i - 1, removeAt(i)) }) },
                    onBajar = { guardarOrden(plan.toMutableList().apply { add(i + 1, removeAt(i)) }) },
                    onQuitar = { scope.launch { dao.quitarParada(parada.tipo, parada.clave) } },
                )
            }

            if (paradas.size > MAX_PARADAS_MAPS) {
                Text("Google Maps solo acepta $MAX_PARADAS_MAPS paradas. Se abrirán las primeras $MAX_PARADAS_MAPS.",
                    fontSize = 12.sp, color = OnSecondaryContainer)
            }

            Button(
                onClick = { abrirPlanEnGoogleMaps(context, paradas, aPie) },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Primary),
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                Icon(Icons.Filled.Directions, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ver la ruta del plan en Google Maps")
            }
            TextButton(onClick = { scope.launch { dao.vaciarPlan() } }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Vaciar plan", color = Color.Gray)
            }
        }
    }

    if (mostrarSelector) {
        SelectorParadas(propios = propios, onCerrar = { mostrarSelector = false }, onMisLugares = {
            mostrarSelector = false
            onMisLugares()
        })
    }
}

@Composable
fun PlanVacio() {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Filled.Route, contentDescription = null, tint = SecondaryContainer, modifier = Modifier.size(40.dp))
            Text("Tu plan está vacío", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Toca \"Agregar paradas\" y elige restaurantes, heladerías, atractivos o tus propios lugares. " +
                "Luego Chaski arma la ruta y la abre en Google Maps.",
                color = Color.Gray, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun FilaParada(
    numero: Int,
    parada: ParadaVista,
    tramoKm: Double?,
    desdeMi: Boolean,
    puedeSubir: Boolean,
    puedeBajar: Boolean,
    onSubir: () -> Unit,
    onBajar: () -> Unit,
    onQuitar: () -> Unit,
) {
    Column {
        // distancia desde la parada anterior (o desde mí si es la primera)
        if (tramoKm != null) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 14.dp, bottom = 4.dp)) {
                Icon(Icons.Filled.MoreVert, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text((if (desdeMi) "desde tu ubicación: " else "") + textoDistancia(tramoKm).removeSuffix(" de ti"),
                    fontSize = 11.sp, color = Color.Gray)
            }
        }
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                // número de parada
                Box(
                    modifier = Modifier.size(28.dp).clip(CircleShape).background(Primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("$numero", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                FotoParada(parada, Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)))
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(parada.nombre, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(parada.categoria + if (parada.tipo == "propio") " · mío" else "",
                        fontSize = 12.sp, color = OnSecondaryContainer)
                    if (parada.nota.isNotBlank()) {
                        Text(parada.nota, fontSize = 11.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                // subir / bajar / quitar
                Column {
                    IconButton(onClick = onSubir, enabled = puedeSubir, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "Subir")
                    }
                    IconButton(onClick = onBajar, enabled = puedeBajar, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "Bajar")
                    }
                }
                IconButton(onClick = onQuitar) {
                    Icon(Icons.Filled.Close, contentDescription = "Quitar del plan", tint = Color.Gray)
                }
            }
        }
    }
}

// ventana para elegir paradas: servicios (comida), atractivos y mis lugares
@Composable
fun SelectorParadas(propios: List<LugarPropio>, onCerrar: () -> Unit, onMisLugares: () -> Unit) {
    var pestana by remember { mutableIntStateOf(0) }
    var categoria by remember { mutableStateOf(CATEGORIAS_COMIDA.first()) }
    var busqueda by remember { mutableStateOf("") }

    // lista según la pestaña
    val opciones: List<ParadaVista> = when (pestana) {
        0 -> localesDe(categoria).map { it.comoParada() }
        1 -> todosLosLugares
            .filter { busqueda.isBlank() || it.nombre.contains(busqueda, ignoreCase = true) || it.zona.contains(busqueda, ignoreCase = true) }
            .map { it.comoParada() }
        else -> propios.map { it.comoParada() }
    }

    Dialog(onDismissRequest = onCerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = Fondo) {
            Column {
                Row(modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Agregar paradas", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onCerrar) { Text("Listo", color = Primary, fontWeight = FontWeight.Bold) }
                }
                TabRow(selectedTabIndex = pestana, containerColor = Fondo, contentColor = Primary) {
                    Tab(selected = pestana == 0, onClick = { pestana = 0 }, text = { Text("Servicios") })
                    Tab(selected = pestana == 1, onClick = { pestana = 1 }, text = { Text("Atractivos") })
                    Tab(selected = pestana == 2, onClick = { pestana = 2 }, text = { Text("Mis lugares") })
                }

                // filtros de cada pestaña
                when (pestana) {
                    0 -> Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CATEGORIAS_COMIDA.forEach { c ->
                            FilterChip(selected = categoria == c, onClick = { categoria = c }, label = { Text(c) })
                        }
                    }
                    1 -> OutlinedTextField(
                        value = busqueda,
                        onValueChange = { busqueda = it },
                        placeholder = { Text("Buscar lugar o zona") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                    else -> if (propios.isEmpty()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Todavía no agregas lugares propios.", color = Color.Gray)
                            TextButton(onClick = onMisLugares) { Text("Ir a Mis lugares", color = Primary) }
                        }
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(opciones, key = { it.tipo + it.clave }) { p -> FilaOpcion(p) }
                }
            }
        }
    }
}

@Composable
fun FilaOpcion(parada: ParadaVista) {
    Surface(color = Color.White, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            FotoParada(parada, Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(parada.nombre, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(parada.nota, fontSize = 11.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconoAlPlan(parada)
        }
    }
}
