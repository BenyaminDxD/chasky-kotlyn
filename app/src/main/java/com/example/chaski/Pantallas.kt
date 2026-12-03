package com.example.chaski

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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
fun RegistroScreen(onContinuar: () -> Unit) {
    var nombre by remember { mutableStateOf("") }
    var edad by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var primeraVisita by remember { mutableStateOf(false) }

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

        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre completo") },
            leadingIcon = { Icon(Icons.Filled.Person, null) }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(edad, { edad = it }, label = { Text("Edad") },
            leadingIcon = { Icon(Icons.Filled.CalendarMonth, null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(correo, { correo = it }, label = { Text("Correo electrónico (opcional)") },
            leadingIcon = { Icon(Icons.Filled.Email, null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(clave, { clave = it }, label = { Text("Contraseña") },
            leadingIcon = { Icon(Icons.Filled.Lock, null) },
            visualTransformation = PasswordVisualTransformation(),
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

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onContinuar,
            enabled = nombre.isNotBlank() && clave.length >= 6,
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) { Text("Continuar →") }
    }
}

