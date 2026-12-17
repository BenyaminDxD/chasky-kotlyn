package com.example.chaski

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaski.ui.theme.*

@Composable
fun ArbolScreen(modifier: Modifier = Modifier) {
    // respuestas elegidas (session["arbol_camino"] en la web)
    var camino by rememberSaveable { mutableStateOf(listOf<String>()) }
    // camino inválido -> raíz
    val nodo = ArbolDecisiones.navegar(camino) ?: ArbolDecisiones.raiz
    val lugar = ArbolDecisiones.obtenerLugar(nodo)   // null mientras sea pregunta

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Fondo)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CabeceraArbol()

        // camino recorrido
        if (camino.isNotEmpty()) {
            Text(camino.joinToString(" → "), fontSize = 12.sp, color = Color.Gray)
        }

        if (lugar == null) {
            TarjetaPregunta(
                nodo = nodo,
                puedeVolver = camino.isNotEmpty(),
                onResponder = { respuesta -> camino = camino + respuesta },   // baja un nivel
                onVolver = { camino = camino.dropLast(1) },                   // sube un nivel
            )
        } else {
            HojaArbol(lugar, camino, onEmpezarDeNuevo = { camino = emptyList() })
        }
    }
}

@Composable
fun CabeceraArbol() {
    Surface(color = SecondaryContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = OnSecondaryContainer)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Recomendación rápida", fontSize = 22.sp, fontWeight = FontWeight.Bold,
                    color = OnSecondaryContainer)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Árbol de decisiones: responde y te guiamos a un destino.", fontSize = 13.sp,
                color = OnSecondaryContainer)
        }
    }
}

@Composable
fun TarjetaPregunta(
    nodo: NodoDecision,
    puedeVolver: Boolean,
    onResponder: (String) -> Unit,
    onVolver: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(nodo.pregunta, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            // una opción por cada hijo
            nodo.opciones.keys.forEach { opcion ->
                OpcionArbol(opcion, onClick = { onResponder(opcion) })
            }
            if (puedeVolver) {
                TextButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null,
                        tint = Color.Gray, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pregunta anterior", color = Color.Gray)
                }
            }
        }
    }
}

@Composable
fun OpcionArbol(texto: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFEFF4FF))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(texto, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Primary)
    }
}

@Composable
fun HojaArbol(lugar: LugarMotor, camino: List<String>, onEmpezarDeNuevo: () -> Unit) {
    var verCamino by rememberSaveable { mutableStateOf(false) }

    // foto con el nombre (hoja de arbol.html)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp)),
    ) {
        FotoOGradiente(lugar.foto, Modifier.fillMaxSize())      // ResultadoScreen.kt
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(0.4f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.7f)))
        )
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text("EL ÁRBOL TE RECOMIENDA", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
            Text(lugar.nombre, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }

    Text(lugar.descripcion, color = Color.DarkGray)
    FichaDatos(lugar)                                           // ResultadoScreen.kt

    // explicación del recorrido
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { verCamino = !verCamino },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Psychology, contentDescription = null, tint = Primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("¿Cómo llegó el árbol a esta recomendación?", color = Primary,
                    fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Icon(if (verCamino) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null, tint = Primary)
            }
            if (verCamino) {
                Text("El árbol recorre una rama por cada respuesta, desde la raíz hasta una hoja:",
                    fontSize = 12.sp, color = Color.Gray)
                camino.forEachIndexed { i, paso ->
                    Text("${i + 1}. Elegiste: $paso", fontSize = 14.sp)
                }
                Text("${camino.size + 1}. Hoja alcanzada: ${lugar.nombre}", fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold)
            }
        }
    }

    BotonGoogleMaps(lugar)              // ResultadoScreen.kt
    BotonGuardarViaje(lugar.clave)      // Favoritos.kt
    OutlinedButton(
        onClick = onEmpezarDeNuevo,
        shape = CircleShape,
        modifier = Modifier.fillMaxWidth().height(48.dp),
    ) {
        Icon(Icons.Filled.Refresh, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Empezar de nuevo")
    }
}
