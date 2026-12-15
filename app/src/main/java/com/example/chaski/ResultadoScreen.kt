package com.example.chaski

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaski.ui.theme.*
import kotlin.random.Random

@Composable
fun ResultadoScreen(
    hechos: List<String>,
    onCambiarPreferencias: () -> Unit,
    onNuevaConsulta: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Semilla guardada: al girar el teléfono sale la MISMA recomendación
    val semilla = rememberSaveable { Random.nextInt() }
    // remember: el motor corre una sola vez, no en cada redibujo
    val rec = remember(hechos, semilla) { recomendar(hechos, Random(semilla)) }
    val lugar = rec.lugar

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text("Recomendación basada en ${hechos.size} preferencias", fontSize = 13.sp, color = Color.Gray)
        if (lugar == null) {
            SinResultado(onCambiarPreferencias)
        } else {
            AvisoPresupuesto(rec.fueraDePresupuesto)
            TarjetaRecomendado(lugar, rec)
            FichaDatos(lugar)
            SeccionFeedback()
            MasLugares(rec.sugerencias)
            rec.rutas.forEach { TarjetaRuta(it) }
            BotonesFinales(onNuevaConsulta, onCambiarPreferencias)
        }
    }
}

@Composable
fun SinResultado(onCambiarPreferencias: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                Icons.Filled.SearchOff, contentDescription = null, tint = SecondaryContainer,
                modifier = Modifier.size(40.dp)
            )
            Text("No encontramos un lugar exacto para tu perfil.", fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(
                "Intenta seleccionar más intereses o más tiempo disponible.", color = Color.Gray,
                textAlign = TextAlign.Center
            )
            Button(onClick = onCambiarPreferencias, shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                Text("Cambiar preferencias")
            }
        }
    }
}

@Composable
fun AvisoPresupuesto(visible: Boolean) {
    if (visible) {
        Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp)) {
            Row(modifier = Modifier.padding(12.dp)) {
                Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Ningún lugar recomendado entra en tu presupuesto; te mostramos el " +
                            "que mejor encaja con tus intereses. Prueba con otro presupuesto o con más " +
                            "intereses.",
                    fontSize = 13.sp, color = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }
    }
}

@Composable
fun BotonesFinales(onNuevaConsulta: () -> Unit, onCambiarPreferencias: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = onNuevaConsulta, shape = CircleShape, modifier = Modifier.weight(1f)) {
            Text("Nueva consulta")
        }
        Button(
            onClick = onCambiarPreferencias, shape = CircleShape, modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
        ) {
            Text("Cambiar preferencias")
        }
    }
}
@Composable
fun FotoOGradiente(foto: Int?, modifier: Modifier = Modifier) {
    if (foto != null) {
        Image(painter = painterResource(foto), contentDescription = null, contentScale = ContentScale.Crop, modifier = modifier)
    } else {
        // Si el lugar aún no tiene foto en destinos: degradado morado (como la web)
        Box(modifier = modifier.background(Brush.linearGradient(listOf(Primary, PrimaryContainer))))
    }
}

@Composable
fun DatoChip(icono: ImageVector, texto: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.2f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icono, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(texto, color = Color.White, fontSize = 12.sp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TarjetaRecomendado(lugar: LugarMotor, rec: Recomendacion) {
    // Animación: el % cuenta desde 0 al entrar
    var objetivo by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { objetivo = (rec.score * 100).toInt() }
    val porcentaje by animateIntAsState(objetivo, animationSpec = tween(1200), label = "porcentaje")

    // Animación: la estrellita late sin parar
    val latido by rememberInfiniteTransition(label = "latido").animateFloat(
        initialValue = 1f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "escala",
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
            FotoOGradiente(lugar.foto, Modifier.fillMaxSize())
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(0.4f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.7f)))
            )
            // Insignia "Coincidencia IA"
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .clip(CircleShape)
                    .background(PrimaryContainer)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Filled.AutoAwesome, contentDescription = null, tint = OnPrimaryContainer,
                    modifier = Modifier.size(16.dp).scale(latido)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    "Coincidencia IA: $porcentaje%", color = OnPrimaryContainer,
                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold
                )
            }
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                Text(lugar.nombre, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DatoChip(Icons.Filled.Place, lugar.zona)
                    DatoChip(Icons.Filled.Payments, "${lugar.precio} ${lugar.nombreNivel}")
                    DatoChip(Icons.Filled.Schedule, lugar.duracion)
                }
            }
        }
        Column(modifier = Modifier.padding(16.dp)) {
            Text(lugar.descripcion, color = Color.DarkGray)
            Spacer(modifier = Modifier.height(12.dp))
            BotonGoogleMaps(lugar)
            Spacer(modifier = Modifier.height(4.dp))
            PorQue(rec, lugar)
        }
    }
}

@Composable
fun BotonGoogleMaps(lugar: LugarMotor) {
    val context = LocalContext.current // el "contexto" de Android que pide startActivity
    Button(
        onClick = { abrirEnGoogleMaps(context, lugar) },
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Primary),
        modifier = Modifier.fillMaxWidth().height(48.dp),
    ) {
        Icon(Icons.Filled.Directions, contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Ruta más rápida desde mi ubicación")
    }
}
@Composable
fun FichaDatos(lugar: LugarMotor) {
    val datos = listOf(
        "Zona" to lugar.zona,
        "Entrada estimada" to "${lugar.precio} ${lugar.nombreNivel}",
        "Duración" to lugar.duracion,
        "Dificultad" to lugar.dificultad,
        "Transporte" to lugar.transporte,
        "Consejo" to lugar.consejo,
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // chunked(2) parte la lista en pares: una fila por cada 2 datos
        datos.chunked(2).forEach { fila ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(IntrinsicSize.Min), // las 2 cajas con la misma altura
            ) {
                fila.forEach { (titulo, valor) ->
                    DatoFicha(titulo, valor, Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
    }
}

@Composable
fun DatoFicha(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(titulo.uppercase(), fontSize = 11.sp, color = Color.Gray)
            Text(valor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
    }
}
@Composable
fun PorQue(rec: Recomendacion, lugar: LugarMotor) {
    var abierto by rememberSaveable { mutableStateOf(false) }
    // Animación: la flecha gira media vuelta
    val giro by animateFloatAsState(if (abierto) 180f else 0f, label = "flecha")

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { abierto = !abierto }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "¿Por qué te lo recomendamos?", color = Primary, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Filled.ExpandMore, contentDescription = null, tint = Primary,
                modifier = Modifier.rotate(giro)
            )
        }
        // Animación: el acordeón se despliega
        AnimatedVisibility(
            visible = abierto,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "El sistema experto evaluó tus datos con reglas SI...ENTONCES (Forward Chaining). " +
                            "Estas reglas se activaron:", fontSize = 12.sp, color = Color.Gray
                )
                rec.explicacion.forEach { e ->
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                                append("Regla ${e.regla}: ")
                            }
                            append("SI ${e.condiciones} ENTONCES recomendar ")
                            withStyle(SpanStyle(color = OnSecondaryContainer, fontWeight = FontWeight.SemiBold)) {
                                append(e.nombre)
                            }
                            if (e.fuera) {
                                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                                    append(" (descartado: fuera de tu presupuesto)")
                                }
                            }
                        },
                        fontSize = 14.sp,
                        modifier = Modifier.alpha(if (e.fuera) 0.6f else 1f),
                    )
                }
                Text(
                    "Además, ${lugar.nombre} coincide con el ${(rec.coincidencia * 100).toInt()}% " +
                            "de tus intereses seleccionados.", fontSize = 12.sp, color = Color.Gray
                )
            }
        }
    }
}
@Composable
fun SeccionFeedback() {
    var voto by rememberSaveable { mutableStateOf<Boolean?>(null) } // null == aún no vota
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        // Animación: cambia de "pregunta" a "gracias" con un fundido
        AnimatedContent(
            targetState = voto,
            transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.9f)) togetherWith fadeOut() },
            label = "feedback",
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        ) { v ->
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                if (v == null) {
                    Text("¿Te fue útil esta recomendación?", fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { voto = true }, shape = CircleShape) {
                            Icon(Icons.Filled.ThumbUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sí, me sirve")
                        }
                        OutlinedButton(onClick = { voto = false }, shape = CircleShape) {
                            Icon(Icons.Filled.ThumbDown, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("No mucho")
                        }
                    }
                } else {
                    Icon(
                        if (v) Icons.Filled.ThumbUp else Icons.Filled.ThumbDown,
                        contentDescription = null, tint = Primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "¡Gracias! Tu opinión nos ayuda a mejorar las recomendaciones.",
                        color = Color.Gray, textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
@Composable
fun MasLugares(sugerencias: List<Sugerencia>) {
    if (sugerencias.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Más lugares según tus intereses", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        // LazyRow == carrusel horizontal: solo dibuja las tarjetas que se ven
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(sugerencias) { s -> TarjetaSugerencia(s) }
        }
    }
}

@Composable
fun TarjetaSugerencia(s: Sugerencia) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.width(200.dp),
    ) {
        FotoOGradiente(s.lugar.foto, Modifier.fillMaxWidth().height(110.dp))
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                "${s.match}% DE TUS INTERESES", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                color = OnSecondaryContainer
            )
            Text(
                s.lugar.nombre, fontWeight = FontWeight.SemiBold, fontSize = 15.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            Text(s.lugar.zona, fontSize = 12.sp, color = Color.Gray)
            Text(s.lugar.precio, fontSize = 12.sp, color = Primary, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun TarjetaRuta(detalle: String) {
    Surface(color = PrimaryContainer, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("RUTA RECOMENDADA", fontSize = 11.sp, color = OnPrimaryContainer.copy(alpha = 0.8f))
            Spacer(modifier = Modifier.height(4.dp))
            Text(detalle, color = OnPrimaryContainer)
        }
    }
}