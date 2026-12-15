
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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

    // La pestaña elegida se mantiene al girar el teléfono
    var activa by rememberSaveable {
        mutableStateOf(CATEGORIAS_COMIDA.first())
    }

    val ubicacion = rememberMiUbicacion()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Fondo)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Encabezado
        Column(
            modifier = Modifier.padding(horizontal = 20.dp)
        ) {
            Text(
                "Sabores y diversión",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Lo mejor de Puno ciudad según Google Maps · " +
                        "solo lugares 4.0+ · ${gastronomia.size} verificados",
                fontSize = 13.sp,
                color = Color.Gray,
            )

            // AQUI VA LA UBICACION
        }

        // AQUI VAN LAS PESTAÑAS

        // AQUI VA LA LISTA (provisional)
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            localesDe(activa).forEach {
                Text("• ${it.nombre}")
            }
        }
    }
}
