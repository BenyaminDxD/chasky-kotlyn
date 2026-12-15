package com.example.chaski

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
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

    var seccion by rememberSaveable { mutableStateOf("lugares") }
    var provincia by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf("") }
    var precio by rememberSaveable { mutableStateOf("") }

    val lugares = filtrarLugares(provincia, categoria, precio)
    val cultura = filtrarCultura(provincia, categoria)
    val total = if (seccion == "lugares") lugares.size else cultura.size

    fun cambiarSeccion(nueva: String) {
        seccion = nueva
        provincia = ""
        categoria = ""
        precio = ""
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Fondo)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Text(
                "Explora la región Puno",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "${PROVINCIAS.size} provincias · filtra por provincia, interés o precio",
                fontSize = 13.sp,
                color = Color.Gray,
            )
        }

        // AQUI VAN LOS BOTONES Y FILTROS

        // AQUI VA LA LISTA (provisional)
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (seccion == "lugares") {
                lugares.forEach { Text("• ${it.nombre}") }
            } else {
                cultura.forEach { Text("• ${it.nombre}") }
            }
        }
    }
}
