package com.example.chaski

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.example.chaski.ui.theme.ChaskiTheme
import com.example.chaski.ui.theme.OnPrimaryContainer
import com.example.chaski.ui.theme.OnSecondaryContainer
import com.example.chaski.ui.theme.Primary
import com.example.chaski.ui.theme.PrimaryContainer
import com.example.chaski.ui.theme.SecondaryContainer
import com.example.chaski.ui.theme.SecondaryFixed

@Composable
fun InicioScreen(
    onViajar: () -> Unit,
    onComida: () -> Unit,
    onRecomendacion: () -> Unit,
    onExplorar: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Capa 1: la foto
        Image(
            painter = painterResource(R.drawable.isla_taquile),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Capa 2: el degradado oscuro
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.5f),
                        0.5f to Color.Black.copy(alpha = 0.1f),
                        1f to Color.Black.copy(alpha = 0.8f)
                    )
                )
        )
        // Capa 3: todo ordenado con ConstraintLayout
        ConstraintLayout(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            val (encabezado, tarjeta, botones) = createRefs()
            val guiaSuperior = createGuidelineFromTop(0.06f)

            Encabezado(
                modifier = Modifier.constrainAs(encabezado) {
                    top.linkTo(guiaSuperior)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
            )
            TarjetaDestino(
                destino = destinos.random(),
                modifier = Modifier.constrainAs(tarjeta) {
                    bottom.linkTo(botones.top, margin = 16.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
            )
            Botones(
                onViajar = onViajar, onComida = onComida,
                onRecomendacion = onRecomendacion, onExplorar = onExplorar,
                modifier = Modifier.constrainAs(botones) {
                    bottom.linkTo(parent.bottom, margin = 16.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                }
            )
        }
    }
}

@Composable
fun Encabezado(modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(shape = CircleShape, color = PrimaryContainer) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                contentDescription = null,
                tint = OnPrimaryContainer,
                modifier = Modifier.padding(4.dp).size(32.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("CHASKI", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)
        Text("Puno, Perú", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Guía Inteligente", color = Color.White.copy(alpha = 0.8f), fontSize = 24.sp)
    }
}

@Composable
fun TarjetaDestino(destino: Destino, modifier: Modifier = Modifier) {
    Card(shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Box {
            Image(
                painter = painterResource(destino.foto),
                contentDescription = destino.nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            Box(
                Modifier
                    .matchParentSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))))
            )
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 64.dp, bottom = 16.dp)) {
                Text("DESTINO SUGERIDO PARA TI", color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = SecondaryFixed)
                    Spacer(Modifier.width(8.dp))
                    Text(destino.nombre, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Text(destino.zona, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp,
                    modifier = Modifier.padding(start = 32.dp, top = 4.dp))
            }
        }
    }
}

@Composable
fun BotonPildora(
    texto: String,
    icono: ImageVector,
    fondo: Color,
    colorTexto: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = fondo, contentColor = colorTexto),
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = Modifier.fillMaxWidth().height(64.dp)
    ) {
        Icon(icono, contentDescription = null)
        Spacer(Modifier.width(16.dp))
        Text(texto, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Icon(Icons.Filled.ChevronRight, contentDescription = null)
    }
}

@Composable
fun Botones(
    onViajar: () -> Unit, onComida: () -> Unit,
    onRecomendacion: () -> Unit, onExplorar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        BotonPildora("Viajar — Rutas turísticas", Icons.Filled.Explore,
            PrimaryContainer, OnPrimaryContainer, onClick = onViajar)
        BotonPildora("Puno ciudad — Comer y salir", Icons.Filled.Restaurant,
            Color.White, Primary, onClick = onComida)
        BotonPildora("Recomendación rápida", Icons.Filled.AutoAwesome,
            SecondaryContainer, OnSecondaryContainer, onClick = onRecomendacion)
        TextButton(onClick = onExplorar, modifier = Modifier.fillMaxWidth()) {
            Text("Explorar todos los lugares de la región →", color = Color.White,
                textDecoration = TextDecoration.Underline)
        }
    }
}

