package com.example.chaski

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaski.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// milisegundos -> dd/MM/yyyy HH:mm
fun formatoFecha(milis: Long): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(milis))

@Composable
fun MiViajeScreen(
    onExplorar: () -> Unit,
    onPlan: () -> Unit,
    onMisLugares: () -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // nombre del usuario desde Firestore
    var miNombre by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { Cuenta.leerNombre { miNombre = it } }

    val dao = rememberMiViajeDao()
    val scope = rememberCoroutineScope()
    // favoritos e historial desde Room
    val favoritos by remember { dao.favoritos() }.collectAsState(initial = emptyList())
    val historial by remember { dao.historial() }.collectAsState(initial = emptyList())

    // como /favoritos en app.py: clave -> lugar
    val guardados = favoritos.mapNotNull { f -> lugarPorClave[f.clave]?.let { it to f.fecha } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Fondo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                if (miNombre.isNotBlank()) Text("Hola, $miNombre", color = Primary, fontWeight = FontWeight.SemiBold)
                Text("Mi viaje", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                Text("Los lugares que guardaste · ${guardados.size} guardado(s)", fontSize = 13.sp, color = Color.Gray)
            }
            // cerrar sesión
            IconButton(onClick = onCerrarSesion) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Cerrar sesión", tint = Primary)
            }
        }

        // accesos al plan y a mis lugares
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onPlan, shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Primary), modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.Route, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Mi plan")
            }
            Button(onClick = onMisLugares, shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = SecondaryContainer), modifier = Modifier.weight(1f)) {
                Icon(Icons.Filled.AddLocationAlt, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Mis lugares")
            }
        }

        if (guardados.isEmpty()) {
            MiViajeVacio(onExplorar)
        } else {
            guardados.forEach { (lugar, fecha) -> TarjetaGuardado(lugar, fecha) }
        }

        // ── Historial de consultas ──
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Tus consultas", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            if (historial.isNotEmpty()) {
                TextButton(onClick = { scope.launch { dao.borrarHistorial() } }) {
                    Text("Borrar historial", color = Primary)
                }
            }
        }
        if (historial.isEmpty()) {
            Text("Aún no tienes consultas. Ve a Rutas y pide una recomendación.",
                fontSize = 13.sp, color = Color.Gray)
        } else {
            historial.forEach { FilaConsulta(it) }
        }
    }
}

@Composable
fun MiViajeVacio(onExplorar: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Filled.Favorite, contentDescription = null, tint = SecondaryContainer,
                modifier = Modifier.size(40.dp))
            Text("Todavía no guardas ningún lugar.", fontSize = 18.sp, fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center)
            Text("Toca el corazón en cualquier tarjeta de Explorar, o \"Guardar en mi viaje\" en tu recomendación.",
                color = Color.Gray, textAlign = TextAlign.Center)
            Button(onClick = onExplorar, shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                Text("Explorar lugares")
            }
        }
    }
}

@Composable
fun TarjetaGuardado(lugar: LugarMotor, fecha: Long) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            FotoOGradiente(lugar.foto, Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)))
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(lugar.nombre, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(lugar.zona, fontSize = 12.sp, color = Color.Gray)
                Text("Guardado el ${formatoFecha(fecha)}", fontSize = 11.sp, color = Color.Gray)
            }
            CorazonFavorito(lugar.clave)   // quitar de favoritos
        }
        Column(modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonGoogleMaps(lugar)
            BotonAlPlan(lugar.comoParada())   // PlanScreen.kt
        }
    }
}

@Composable
fun FilaConsulta(c: Consulta) {
    val lugar = lugarPorClave[c.lugarClave]
    Surface(color = Color.White, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.History, contentDescription = null, tint = Primary)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(lugar?.nombre ?: c.lugarClave, fontWeight = FontWeight.SemiBold)
                Text("${formatoFecha(c.fecha)} · ${c.hechos.split(",").size} preferencias",
                    fontSize = 12.sp, color = Color.Gray)
            }
            // voto de la consulta (null = sin votar)
            when (c.util) {
                true -> Icon(Icons.Filled.ThumbUp, contentDescription = "Te sirvió", tint = Primary)
                false -> Icon(Icons.Filled.ThumbDown, contentDescription = "No te sirvió", tint = Color.Gray)
                null -> Text("sin votar", fontSize = 11.sp, color = Color.Gray)
            }
        }
    }
}
