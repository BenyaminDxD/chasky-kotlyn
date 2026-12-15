package com.example.chaski

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.example.chaski.ui.theme.*

@Composable
fun RutasScreen(
    onVerRecomendacion: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val foto = remember { destinos.random().foto }
    val intereses = rememberSaveable(
        saver = listSaver(save = { it.toList() }, restore = { it.toMutableStateList() })
    ) { mutableStateListOf<String>() }
    var tiempo by rememberSaveable { mutableStateOf(Hechos.DIA_COMPLETO) }
    var presupuesto by rememberSaveable { mutableStateOf(Hechos.MEDIO) }
    var transporte by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    ConstraintLayout(modifier = modifier.fillMaxSize()) {
        val (contenido, barraBoton) = createRefs()

        // Parte que se desliza: desde arriba hasta ENCIMA del botón
        Column(
            modifier = Modifier
                .constrainAs(contenido) {
                    top.linkTo(parent.top)
                    bottom.linkTo(barraBoton.top)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                    width = Dimension.fillToConstraints
                    height = Dimension.fillToConstraints
                }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Portada(foto)
            MensajeError(error)
            SeccionIntereses(
                elegidos = intereses,
                onCambiar = { clave ->
                    if (clave in intereses) intereses.remove(clave) else intereses.add(clave)
                    error = null
                },
            )
            SeccionHorario(tiempo, onElegir = { tiempo = it })
            SeccionPresupuesto(presupuesto, onElegir = { presupuesto = it })
            FilaTransporte(transporte, onCambiar = { transporte = it })
        }

        // Barra del botón: pegada abajo, de lado a lado
        Surface(
            shadowElevation = 8.dp,
            modifier = Modifier.constrainAs(barraBoton) {
                bottom.linkTo(parent.bottom)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            },
        ) {
            BotonRecomendacion(
                onClick = {
                    if (intereses.isEmpty()) {
                        error = "Selecciona al menos un tipo de turismo."
                    } else {
                        onVerRecomendacion(Hechos.construir(intereses, tiempo, presupuesto, transporte))
                    }
                },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
    }
}
@Composable
fun Portada(foto: Int) {
    val transicion = rememberInfiniteTransition(label = "zoom")
    val escala by transicion.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Reverse),
        label = "escala",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(192.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        Image(
            painter = painterResource(foto),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().scale(escala) // aplica el zoom
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(0f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.6f)))
        )
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text("Personaliza tu viaje", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Cuéntanos qué te mueve en los Andes.", color = Color.White.copy(alpha = 0.8f))
        }
    }
}
@Preview(showBackground = true)
@Composable
fun RutasPreview() {
    ChaskiTheme {
        RutasScreen(onVerRecomendacion = {})
    }
}
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeccionIntereses(elegidos: List<String>, onCambiar: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "¿Qué te interesa?", fontSize = 20.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            AnimatedContent(
                targetState = elegidos.size,
                transitionSpec = {
                    if (targetState > initialState) {
                        // sube: el nuevo entra por abajo, el viejo sale por arriba
                        (slideInVertically { it } + fadeIn()) togetherWith
                                (slideOutVertically { -it } + fadeOut())
                    } else {
                        // baja: al revés
                        (slideInVertically { -it } + fadeIn()) togetherWith
                                (slideOutVertically { it } + fadeOut())
                    }
                },
                label = "contador",
            ) { n ->
                Text(if (n == 1) "1 elegido" else "$n elegidos", color = Primary, fontSize = 13.sp)
            }
        }
        // FlowRow: Row que baja de línea cuando no cabe (flex-wrap de la web)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Hechos.INTERESES.forEach { (clave, etiqueta) ->
                FilterChip(
                    selected = clave in elegidos,
                    onClick = { onCambiar(clave) },
                    label = { Text(etiqueta) },
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryContainer,
                        selectedLabelColor = Color.White,
                    ),
                )
            }
        }
    }
}
@Composable
fun SeccionHorario(tiempo: String, onElegir: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Tu horario", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TarjetaHorario("Pocas horas", Icons.Filled.Schedule, tiempo == Hechos.POCAS_HORAS,
                onClick = { onElegir(Hechos.POCAS_HORAS) }, modifier = Modifier.weight(1f))
            TarjetaHorario("Medio día", Icons.Filled.WbTwilight, tiempo == Hechos.MEDIO_DIA,
                onClick = { onElegir(Hechos.MEDIO_DIA) }, modifier = Modifier.weight(1f))
            TarjetaHorario("Día completo", Icons.Filled.WbSunny, tiempo == Hechos.DIA_COMPLETO,
                onClick = { onElegir(Hechos.DIA_COMPLETO) }, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun TarjetaHorario(
    titulo: String,
    icono: ImageVector,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fondo by animateColorAsState(if (seleccionada) PrimaryContainer else Color.White, label = "fondo")
    val texto by animateColorAsState(if (seleccionada) Color.White else Color.Black, label = "texto")
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = fondo, contentColor = texto),
        elevation = CardDefaults.cardElevation(defaultElevation = if (seleccionada) 6.dp else 1.dp),
        modifier = modifier.height(96.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icono, contentDescription = null)
            Spacer(modifier = Modifier.height(4.dp))
            Text(titulo, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
    }
}
@Composable
fun SeccionPresupuesto(presupuesto: String, onElegir: (String) -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFDFE9FA)),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("¿Cuánto quieres gastar en entradas?", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            OpcionPresupuesto("Ahorrador", "Lugares gratis o con entrada barata",
                Icons.Filled.AccountBalanceWallet, presupuesto == Hechos.BAJO,
                onClick = { onElegir(Hechos.BAJO) })
            OpcionPresupuesto("Equilibrado", "Entradas de precio intermedio",
                Icons.Filled.Balance, presupuesto == Hechos.MEDIO,
                onClick = { onElegir(Hechos.MEDIO) })
            OpcionPresupuesto("Sin límites", "También islas, tours y turismo vivencial",
                Icons.Filled.Diamond, presupuesto == Hechos.ALTO,
                onClick = { onElegir(Hechos.ALTO) })
        }
    }
}

@Composable
fun OpcionPresupuesto(
    titulo: String,
    detalle: String,
    icono: ImageVector,
    seleccionada: Boolean,
    onClick: () -> Unit,
) {
    val borde by animateColorAsState(if (seleccionada) Primary else Color.Transparent, label = "borde")
    Card(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, borde),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = seleccionada, onClick = onClick, role = Role.RadioButton)
            .animateContentSize(), // si cambia de alto, lo anima
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = seleccionada, onClick = null)
            Spacer(modifier = Modifier.width(8.dp))
            Icon(icono, contentDescription = null, tint = Primary)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(titulo, fontWeight = FontWeight.SemiBold)
                Text(detalle, fontSize = 12.sp, color = Color.Gray)
                if (seleccionada) {
                    Text(
                        // esta línea solo existe en la elegida
                        "✓ Filtraremos tus lugares con este presupuesto",
                        fontSize = 12.sp, color = Primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}
@Composable
fun FilaTransporte(activo: Boolean, onCambiar: (Boolean) -> Unit) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = activo, onClick = { onCambiar(!activo) }, role = Role.Switch),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(SecondaryFixed)
                    .padding(8.dp)
            ) {
                Icon(Icons.Filled.DirectionsCar, contentDescription = null, tint = OnSecondaryContainer)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Tengo transporte propio", fontWeight = FontWeight.SemiBold)
                Text("Vehículo personal o alquilado", fontSize = 12.sp, color = Color.Gray)
            }
            Switch(checked = activo, onCheckedChange = null) // el clic lo maneja la Card
        }
    }
}
@Composable
fun MensajeError(error: String?) {
    AnimatedVisibility(
        visible = error != null,
        enter = expandVertically() + fadeIn(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        Surface(color = MaterialTheme.colorScheme.errorContainer, shape = RoundedCornerShape(12.dp)) {
            Text(
                error.orEmpty(), // orEmpty: si es null, texto vacío (mientras se va)
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.fillMaxWidth().padding(12.dp)
            )
        }
    }
}

@Composable
fun BotonRecomendacion(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(if (presionado) 0.95f else 1f, label = "presion")
    val giro by rememberInfiniteTransition(label = "giro").animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)),
        label = "angulo",
    )
    Button(
        onClick = onClick,
        interactionSource = interaccion,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Primary),
        modifier = modifier.fillMaxWidth().height(52.dp).scale(escala),
    ) {
        Text("Ver recomendación", fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.width(8.dp))
        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.rotate(giro))
    }
}