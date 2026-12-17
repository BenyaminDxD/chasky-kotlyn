package com.example.chaski

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaski.ui.theme.*

@Composable
fun ComidaScreen(modifier: Modifier = Modifier) {
    // categoría elegida (?categoria= en la web)
    var activa by rememberSaveable { mutableStateOf(CATEGORIAS_COMIDA.first()) }
    val ubicacion = rememberMiUbicacion()      // Ubicacion.kt

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Fondo)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // encabezado (hero de gastronomia.html)
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text("Sabores y diversión", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(
                "Lo mejor de Puno ciudad según Google Maps · solo lugares 4.0+ · ${gastronomia.size} verificados",
                fontSize = 13.sp, color = Color.Gray,
            )
            Spacer(modifier = Modifier.height(8.dp))
            EstadoUbicacionFila(ubicacion)
        }

        // pestañas de categoría
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(CATEGORIAS_COMIDA) { cat ->
                PestanaComida(cat, seleccionada = cat == activa) { activa = cat }
            }
        }

        // locales de la categoría
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // si Firestore dio error se avisa, pero la lista se sigue viendo (copia local)
            ComidaNube.error?.let { Text(it, fontSize = 12.sp, color = Color(0xFFB3261E)) }
            // se muestran YA; cuando llega la ubicación se ordenan del más cercano al más lejano
            val locales = localesDe(activa).let { lista ->
                val yo = ubicacion as? EstadoUbicacion.Lista
                if (yo == null) lista
                else lista.sortedBy { distanciaKm(yo.latitud, yo.longitud, it.latitud, it.longitud) }
            }
            locales.forEach { TarjetaComida(it, ubicacion) }
        }
    }
}

// fila con el estado de la ubicación
@Composable
fun EstadoUbicacionFila(estado: EstadoUbicacion) {
    // sealed interface: el when no necesita else
    val (icono, texto) = when (estado) {
        is EstadoUbicacion.Buscando -> Icons.Filled.LocationSearching to
            "Buscando tu ubicación para mostrarte qué tan cerca está cada local..."
        is EstadoUbicacion.Lista -> Icons.Filled.MyLocation to
            "Mostrando la distancia real desde tu ubicación actual."
        is EstadoUbicacion.SinPermiso -> Icons.Filled.LocationOff to
            "No diste permiso de ubicación. Actívalo en Ajustes para ver distancias."
        is EstadoUbicacion.SinGps -> Icons.Filled.LocationOff to
            "No se pudo acceder a tu ubicación. Activa el GPS para ver distancias."
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(texto, fontSize = 12.sp, color = Color.Gray)
    }
}

// ícono lleno si está elegida, de contorno si no
fun iconoCategoria(categoria: String, llena: Boolean): ImageVector = when (categoria) {
    "Restaurantes" -> if (llena) Icons.Filled.Restaurant else Icons.Outlined.Restaurant
    "Bares" -> if (llena) Icons.Filled.LocalBar else Icons.Outlined.LocalBar
    "Vida Nocturna" -> if (llena) Icons.Filled.Nightlife else Icons.Outlined.Nightlife
    "Heladerías" -> if (llena) Icons.Filled.Icecream else Icons.Outlined.Icecream
    "Pollerías" -> if (llena) Icons.Filled.KebabDining else Icons.Outlined.KebabDining
    "Parques" -> if (llena) Icons.Filled.Park else Icons.Outlined.Park
    else -> Icons.Filled.Star
}

@Composable
fun PestanaComida(categoria: String, seleccionada: Boolean, onClick: () -> Unit) {
    val fondo = if (seleccionada) PrimaryContainer else Color(0xFFE6EEFF)
    val colorTexto = if (seleccionada) OnPrimaryContainer else Color(0xFF4A4455)
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(fondo)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(iconoCategoria(categoria, seleccionada), contentDescription = null, tint = colorTexto,
            modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(categoria, color = colorTexto, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TarjetaComida(local: LugarGastronomico, ubicacion: EstadoUbicacion) {
    val context = LocalContext.current
    // distancia en línea recta, solo si ya hay ubicación
    val distancia = (ubicacion as? EstadoUbicacion.Lista)?.let {
        textoDistancia(distanciaKm(it.latitud, it.longitud, local.latitud, local.longitud))
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        // foto + rating
        Box(modifier = Modifier.fillMaxWidth().height(if (local.foto != null) 176.dp else 96.dp)) {
            FotoOGradiente(local.foto, Modifier.fillMaxSize())   // ResultadoScreen.kt
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.9f))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFF904D00),
                    modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("${local.rating}", color = Color(0xFF904D00), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(local.nombre, fontSize = 19.sp, fontWeight = FontWeight.Bold)

            // dirección + distancia
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Color.Gray,
                    modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(local.direccion, fontSize = 13.sp, color = Color.DarkGray, modifier = Modifier.weight(1f))
                if (distancia != null) {
                    ChipSuave(distancia, OnPrimaryContainer, Primary)   // ExplorarScreen.kt
                }
            }

            Text(local.calificacion, fontSize = 12.sp, color = Color.Gray)
            Text(local.tip, fontSize = 14.sp, color = Color.DarkGray)

            // chips y botón del mapa
            Row(verticalAlignment = Alignment.CenterVertically) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ChipSuave(local.categoria, SecondaryFixed, OnSecondaryContainer)
                    ChipSuave(local.precio, Color(0xFFEFF4FF), Color.DarkGray, Icons.Filled.Payments)
                }
                IconoAlPlan(local.comoParada())   // PlanScreen.kt
                FilledIconButton(
                    onClick = { abrirEnGoogleMaps(context, local) },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Primary),
                ) {
                    Icon(Icons.Filled.Map, contentDescription = "Cómo llegar")
                }
            }
        }
    }
}
