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

        // Botones de sección
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            BotonSeccion(
                "Lugares",
                Icons.Filled.LocationOn,
                lugaresMotor.size,
                elegido = seccion == "lugares",
                modifier = Modifier.weight(1f),
                onClick = { cambiarSeccion("lugares") }
            )

            BotonSeccion(
                "Cultura viva",
                Icons.Filled.MusicNote,
                culturaViva.size,
                elegido = seccion == "cultura",
                modifier = Modifier.weight(1f),
                onClick = { cambiarSeccion("cultura") }
            )
        }

// Nota de Cultura viva
        AnimatedVisibility(visible = seccion == "cultura") {
            Text(
                "Fiestas, ceremonias, ferias y artesanía de Puno. " +
                        "No son un lugar fijo: se viven en su pueblo " +
                        "y en la fecha indicada en cada tarjeta.",
                fontSize = 13.sp,
                color = Color.Gray,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }

// Filtro por provincia
        FilaFiltros(
            "Todas las provincias",
            PROVINCIAS.associateWith { it },
            provincia
        ) {
            provincia = it
        }

// Filtro por interés
        FilaFiltros(
            "Todos los intereses",
            CATEGORIAS,
            categoria
        ) {
            categoria = it
        }

// Filtro por precio
        AnimatedVisibility(visible = seccion == "lugares") {
            FilaFiltros(
                "Todos los precios",
                NIVELES_PRECIO,
                precio
            ) {
                precio = it
            }
        }

// Contador animado
        ContadorResultados(total)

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
@Composable
fun BotonSeccion(
    texto: String,
    icono: ImageVector,
    cantidad: Int,
    elegido: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val fondo by animateColorAsState(
        if (elegido) Primary else Color.White,
        label = "fondo"
    )

    val colorTexto by animateColorAsState(
        if (elegido) Color.White else Color.DarkGray,
        label = "texto"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(fondo)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icono,
            contentDescription = null,
            tint = colorTexto,
            modifier = Modifier.size(18.dp)
        )

        Spacer(modifier = Modifier.width(6.dp))

        Text(
            "$texto ($cantidad)",
            color = colorTexto,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    }
}
@Composable
fun FilaFiltros(
    textoTodos: String,
    opciones: Map<String, String>,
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
fun ContadorResultados(total: Int) {
    Row(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AnimatedContent(
            targetState = total,
            transitionSpec = {
                if (targetState > initialState) {
                    (slideInVertically { it } + fadeIn()) togetherWith
                            (slideOutVertically { -it } + fadeOut())
                } else {
                    (slideInVertically { -it } + fadeIn()) togetherWith
                            (slideOutVertically { it } + fadeOut())
                }
            },
            label = "contador",
        ) { n ->
            Text(
                "$n",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Primary
            )
        }

        Text(
            " resultados",
            fontSize = 13.sp,
            color = Color.Gray
        )
    }
}
