package com.example.chaski

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaski.ui.theme.Primary
import com.example.chaski.ui.theme.PrimaryContainer

@Composable
fun BienvenidaScreen(onRegistrarse: () -> Unit, onIniciarSesion: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.llachon), null,
            contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(shape = CircleShape, color = PrimaryContainer) {
                Icon(Icons.AutoMirrored.Filled.DirectionsRun, null, tint = Color.White,
                    modifier = Modifier.padding(10.dp).size(36.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text("CHASKI", color = Color.White, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)
            Text("Tu guía inteligente por Puno", color = Color.White,
                fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Descubre rutas, sabores y experiencias del altiplano, recomendadas por inteligencia artificial según tus gustos.",
                color = Color.White.copy(alpha = 0.85f), textAlign = TextAlign.Center)
            Spacer(Modifier.height(32.dp))
            Button(
                onClick = onRegistrarse,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryContainer),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(Icons.Filled.PersonAdd, null)
                Spacer(Modifier.width(8.dp))
                Text("Registrarse", fontSize = 16.sp)
            }
            TextButton(onClick = onIniciarSesion) {
                Text("Ya tengo cuenta → Iniciar sesión", color = Color.White,
                    textDecoration = TextDecoration.Underline)
            }
        }
    }
}


@Composable
fun RegistroScreen(onListo: () -> Unit, onTengoCuenta: () -> Unit) {
    val contexto = LocalContext.current
    var nombre by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var clave2 by remember { mutableStateOf("") }
    var primeraVisita by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("CHASKI", color = Primary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(16.dp))
        Text("Comienza tu viaje", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Regístrate para empezar tu aventura por el altiplano andino.",
            textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") },
            leadingIcon = { Icon(Icons.Filled.Person, null) }, singleLine = true,
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(apellidos, { apellidos = it }, label = { Text("Apellidos") },
            leadingIcon = { Icon(Icons.Filled.Badge, null) }, singleLine = true,
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(edad, { edad = it.filter { c -> c.isDigit() }.take(3) }, label = { Text("Edad (opcional)") },
            leadingIcon = { Icon(Icons.Filled.CalendarMonth, null) }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(correo, { correo = it }, label = { Text("Correo electrónico") },
            leadingIcon = { Icon(Icons.Filled.Email, null) }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(clave, { clave = it }, label = { Text("Contraseña (mínimo 6)") },
            leadingIcon = { Icon(Icons.Filled.Lock, null) }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(clave2, { clave2 = it }, label = { Text("Repite la contraseña") },
            leadingIcon = { Icon(Icons.Filled.Lock, null) }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            isError = clave2.isNotEmpty() && clave2 != clave,
            modifier = Modifier.fillMaxWidth())

        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.LocationOn, null, tint = Primary)
            Spacer(Modifier.width(8.dp))
            Text("¿Es tu primera visita a Puno?", fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f))
            Switch(checked = primeraVisita, onCheckedChange = { primeraVisita = it })
        }

        Spacer(Modifier.height(12.dp))
        Image(painterResource(R.drawable.islas_flotantes_de_los_uros), null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp)))

        // mensaje de error de Firebase o de validación
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                // primero reviso yo, después Firebase
                error = when {
                    !correoValido(correo) -> "Escribe un correo válido"
                    clave.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
                    clave != clave2 -> "Las contraseñas no coinciden"
                    else -> null
                }
                if (error == null) {
                    cargando = true
                    Cuenta.registrar(
                        nombre, apellidos, correo, clave, edad.toIntOrNull(), primeraVisita,
                        onListo = {
                            cargando = false
                            Toast.makeText(contexto, "¡Bienvenido, ${nombre.trim()}!", Toast.LENGTH_SHORT).show()
                            onListo()
                        },
                        onError = { cargando = false; error = it }
                    )
                }
            },
            enabled = !cargando && nombre.isNotBlank() && apellidos.isNotBlank() &&
                    correo.isNotBlank() && clave.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (cargando) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            else Text("Crear cuenta →")
        }
        TextButton(onClick = onTengoCuenta) { Text("Ya tengo cuenta → Iniciar sesión") }
    }
}

@Composable
fun LoginScreen(onListo: () -> Unit, onCrearCuenta: () -> Unit) {
    val contexto = LocalContext.current
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .systemBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("CHASKI", color = Primary, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(16.dp))
        Image(painterResource(R.drawable.llachon), null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp)))
        Spacer(Modifier.height(16.dp))
        Text("Hola de nuevo", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Inicia sesión para seguir con tu viaje.", textAlign = TextAlign.Center)
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(correo, { correo = it }, label = { Text("Correo electrónico") },
            leadingIcon = { Icon(Icons.Filled.Email, null) }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(clave, { clave = it }, label = { Text("Contraseña") },
            leadingIcon = { Icon(Icons.Filled.Lock, null) }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth())

        // olvidé mi contraseña: Firebase manda un correo
        TextButton(
            onClick = {
                if (!correoValido(correo)) error = "Escribe tu correo arriba para recuperar la contraseña"
                else Cuenta.recuperarClave(correo,
                    onListo = {
                        error = null
                        Toast.makeText(contexto, "Te enviamos un correo para cambiar tu contraseña", Toast.LENGTH_LONG).show()
                    },
                    onError = { error = it })
            },
            modifier = Modifier.align(Alignment.End)
        ) { Text("¿Olvidaste tu contraseña?") }

        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
        }

        Button(
            onClick = {
                error = null
                cargando = true
                Cuenta.iniciarSesion(correo, clave,
                    onListo = { cargando = false; onListo() },
                    onError = { cargando = false; error = it })
            },
            enabled = !cargando && correo.isNotBlank() && clave.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (cargando) CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            else Text("Iniciar sesión")
        }
        TextButton(onClick = onCrearCuenta) { Text("¿No tienes cuenta? Regístrate") }
    }
}
