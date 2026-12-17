package com.example.chaski

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil3.compose.AsyncImage
import com.example.chaski.ui.theme.*
import kotlinx.coroutines.launch
import java.io.File

// ── Lista de mis lugares ──

@Composable
fun MisLugaresScreen(onNuevo: () -> Unit, onPlan: () -> Unit, modifier: Modifier = Modifier) {
    val dao = rememberPlanDao()
    val scope = rememberCoroutineScope()
    val lugares by remember { dao.lugaresPropios() }.collectAsState(initial = emptyList())
    var aBorrar by remember { mutableStateOf<LugarPropio?>(null) }   // para el diálogo de confirmar

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Fondo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column {
            Text("Mis lugares", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Tus restaurantes, heladerías y sitios favoritos · ${lugares.size} guardado(s)",
                fontSize = 13.sp, color = Color.Gray)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onNuevo, shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Primary), modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.AddLocationAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Agregar lugar")
            }
            OutlinedButton(onClick = onPlan, shape = CircleShape, modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Route, contentDescription = null, tint = Primary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Ver mi plan", color = Primary)
            }
        }

        if (lugares.isEmpty()) {
            Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Filled.AddLocationAlt, contentDescription = null, tint = SecondaryContainer,
                        modifier = Modifier.size(40.dp))
                    Text("Aún no agregas lugares", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Guarda ese restaurante o heladería que te gustó, con su ubicación, una foto y tu comentario.",
                        color = Color.Gray, textAlign = TextAlign.Center)
                }
            }
        } else {
            lugares.forEach { lugar -> TarjetaLugarPropio(lugar, onBorrar = { aBorrar = lugar }) }
        }
    }

    // confirmar antes de borrar
    aBorrar?.let { lugar ->
        AlertDialog(
            onDismissRequest = { aBorrar = null },
            title = { Text("¿Borrar \"${lugar.nombre}\"?") },
            text = { Text("También se quita de tu plan.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        dao.quitarParada("propio", lugar.id.toString())
                        dao.borrarLugar(lugar.id)
                        borrarFoto(lugar.foto)
                    }
                    aBorrar = null
                }) { Text("Borrar", color = Color(0xFFE11D48)) }
            },
            dismissButton = { TextButton(onClick = { aBorrar = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
fun TarjetaLugarPropio(lugar: LugarPropio, onBorrar: () -> Unit) {
    val context = LocalContext.current
    val parada = lugar.comoParada()
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(if (lugar.foto != null) 170.dp else 80.dp)) {
            FotoParada(parada, Modifier.fillMaxSize())
            IconButton(
                onClick = onBorrar,
                colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.9f)),
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
            ) {
                Icon(Icons.Filled.Delete, contentDescription = "Borrar", tint = Color.DarkGray)
            }
        }
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(lugar.nombre, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ChipSuave(lugar.categoria, SecondaryFixed, OnSecondaryContainer)     // ExplorarScreen.kt
                ChipSuave("%.5f, %.5f".format(lugar.latitud, lugar.longitud), Color(0xFFEFF4FF), Color.DarkGray,
                    Icons.Filled.LocationOn)
            }
            if (lugar.comentario.isNotBlank()) {
                Text("\"${lugar.comentario}\"", fontSize = 14.sp, color = Color.DarkGray)
            }
            Text("Agregado el ${formatoFecha(lugar.fecha)}", fontSize = 11.sp, color = Color.Gray)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                BotonAlPlan(parada, Modifier.weight(1f))     // PlanScreen.kt
                FilledIconButton(
                    onClick = { abrirPlanEnGoogleMaps(context, listOf(parada), aPie = false) },   // ruta a este solo
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Primary),
                ) {
                    Icon(Icons.Filled.Map, contentDescription = "Cómo llegar")
                }
            }
        }
    }
}

// ── Formulario para un lugar nuevo ──

// "-15.84, -70.02" (como lo copia Google Maps) -> par de números; null si está mal
fun leerCoordenadas(texto: String): Pair<Double, Double>? {
    val partes = texto.split(",", ";", " ").filter { it.isNotBlank() }
    if (partes.size != 2) return null
    val lat = partes[0].trim().toDoubleOrNull() ?: return null
    val lon = partes[1].trim().toDoubleOrNull() ?: return null
    if (lat !in -90.0..90.0 || lon !in -180.0..180.0) return null
    return lat to lon
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NuevoLugarScreen(onListo: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val dao = rememberPlanDao()
    val scope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf(CATEGORIAS_PROPIAS.first()) }
    var coordenadas by remember { mutableStateOf("") }
    var comentario by remember { mutableStateOf("") }
    var foto by remember { mutableStateOf<String?>(null) }           // ruta del archivo
    var alPlan by remember { mutableStateOf(true) }
    var avisoGps by remember { mutableStateOf<String?>(null) }
    var fotoCamara by remember { mutableStateOf<File?>(null) }       // archivo que llena la cámara

    val punto = leerCoordenadas(coordenadas)
    val puedeGuardar = nombre.isNotBlank() && punto != null

    // GPS: escribe la ubicación actual en el campo
    fun usarGps() {
        avisoGps = "Buscando tu ubicación..."
        leerUbicacion(context) { estado ->       // Ubicacion.kt
            when (estado) {
                is EstadoUbicacion.Lista -> {
                    coordenadas = "%.6f, %.6f".format(java.util.Locale.US, estado.latitud, estado.longitud)
                    avisoGps = null
                }
                else -> avisoGps = "No pude leer el GPS. Actívalo o escribe las coordenadas."
            }
        }
    }
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { r ->
        if (r.values.any { it }) usarGps() else avisoGps = "Sin permiso de ubicación. Escribe las coordenadas."
    }

    // galería: no necesita permiso
    val elegirFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            borrarFoto(foto)                           // si ya había otra
            foto = copiarFotoDeGaleria(context, uri)
        }
    }
    // cámara: guarda la foto completa en el archivo que le paso
    val tomarFoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val archivo = fotoCamara
        if (ok && archivo != null) {
            borrarFoto(foto)
            foto = archivo.absolutePath
        } else {
            archivo?.delete()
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
        Text("Nuevo lugar", fontSize = 26.sp, fontWeight = FontWeight.Bold)

        OutlinedTextField(
            value = nombre, onValueChange = { nombre = it },
            label = { Text("Nombre") }, placeholder = { Text("Ej. Heladería de la esquina") },
            singleLine = true, modifier = Modifier.fillMaxWidth(),
        )

        Text("Categoría", fontWeight = FontWeight.SemiBold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CATEGORIAS_PROPIAS.forEach { c ->
                FilterChip(selected = categoria == c, onClick = { categoria = c }, label = { Text(c) })
            }
        }

        // ubicación
        Text("Ubicación exacta", fontWeight = FontWeight.SemiBold)
        OutlinedButton(
            onClick = {
                if (tienePermisoUbicacion(context)) usarGps()
                else pedirPermiso.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            },
            shape = CircleShape, modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Filled.MyLocation, contentDescription = null, tint = Primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Usar mi ubicación actual", color = Primary)
        }
        avisoGps?.let { Text(it, fontSize = 12.sp, color = OnSecondaryContainer) }
        OutlinedTextField(
            value = coordenadas, onValueChange = { coordenadas = it },
            label = { Text("Coordenadas (latitud, longitud)") },
            placeholder = { Text("-15.840600, -70.028000") },
            supportingText = {
                Text(if (coordenadas.isNotBlank() && punto == null) "Formato: -15.8406, -70.0280"
                else "Tip: en Google Maps mantén presionado el punto y copia las coordenadas")
            },
            isError = coordenadas.isNotBlank() && punto == null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            singleLine = true, modifier = Modifier.fillMaxWidth(),
        )
        if (punto != null) {
            TextButton(onClick = { verPuntoEnGoogleMaps(context, punto.first, punto.second) }) {
                Icon(Icons.Filled.Map, contentDescription = null, tint = Primary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Revisar el punto en Google Maps", color = Primary)
            }
        }

        // imagen
        Text("Imagen", fontWeight = FontWeight.SemiBold)
        if (foto != null) {
            AsyncImage(
                model = File(foto!!), contentDescription = "Foto del lugar", contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(16.dp)),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                shape = CircleShape, modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Filled.PhotoLibrary, contentDescription = null, tint = Primary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Galería", color = Primary)
            }
            OutlinedButton(
                onClick = {
                    val archivo = nuevoArchivoFoto(context)
                    fotoCamara = archivo
                    // la cámara es otra app: necesita un content:// (FileProvider del manifest)
                    val uri = FileProvider.getUriForFile(context, context.packageName + ".fotos", archivo)
                    tomarFoto.launch(uri)
                },
                shape = CircleShape, modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Filled.PhotoCamera, contentDescription = null, tint = Primary)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Cámara", color = Primary)
            }
        }

        OutlinedTextField(
            value = comentario, onValueChange = { comentario = it },
            label = { Text("Comentario") }, placeholder = { Text("¿Qué te gustó? ¿Qué pedir?") },
            minLines = 3, modifier = Modifier.fillMaxWidth(),
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = alPlan, onCheckedChange = { alPlan = it })
            Text("Agregarlo también a mi plan")
        }

        Button(
            onClick = {
                val (lat, lon) = punto ?: return@Button
                scope.launch {
                    val id = dao.guardarLugar(
                        LugarPropio(nombre = nombre.trim(), categoria = categoria, latitud = lat, longitud = lon,
                            foto = foto, comentario = comentario.trim())
                    )
                    if (alPlan) dao.agregarParada(ParadaPlan(tipo = "propio", clave = id.toString(), orden = dao.siguienteOrden()))
                    onListo()
                }
            },
            enabled = puedeGuardar,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
            Icon(Icons.Filled.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Guardar lugar")
        }
        if (!puedeGuardar) {
            Text("Falta el nombre y una ubicación válida.", fontSize = 12.sp, color = Color.Gray,
                modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}
