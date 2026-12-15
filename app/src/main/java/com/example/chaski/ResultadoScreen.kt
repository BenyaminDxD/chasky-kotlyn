package com.example.chaski

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chaski.ui.theme.Primary

@Composable
fun ResultadoScreen(
    hechos: List<String>,
    onCambiarPreferencias: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Esto es lo que sabemos de ti", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Con estos ${hechos.size} hechos el sistema experto elegirá tu destino.", color = Color.Gray)
        hechos.forEach { h ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFDFE9FA), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Primary)
                Spacer(modifier = Modifier.width(12.dp))
                // la frase del hecho; si no existe, el hecho con espacios
                Text(Hechos.ETIQUETAS[h] ?: h.replace('_', ' '))
            }
        }
        OutlinedButton(
            onClick = onCambiarPreferencias,
            shape = CircleShape,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cambiar preferencias")
        }
    }
}