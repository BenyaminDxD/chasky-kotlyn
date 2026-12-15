package com.example.chaski

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.chaski.ui.theme.Primary
import kotlinx.coroutines.launch

// acceso al DAO desde un composable
@Composable
fun rememberMiViajeDao(): MiViajeDao {
    val context = LocalContext.current
    return remember { MiViajeDb.get(context).dao() }
}

// estado de favorito + acción para alternarlo (favorito_toggle de app.py)
@Composable
fun rememberFavorito(clave: String): Pair<Boolean, () -> Unit> {
    val dao = rememberMiViajeDao()
    val scope = rememberCoroutineScope()   // para las funciones suspend del DAO
    // Flow de Room -> estado de Compose
    val guardado by remember(clave) { dao.esFavorito(clave) }.collectAsState(initial = false)

    val cambiar = {
        scope.launch {
            if (guardado) dao.quitarFavorito(clave) else dao.guardarFavorito(Favorito(clave))
        }
        Unit
    }
    return guardado to cambiar
}

// botón "Guardar en mi viaje" (Resultado y Árbol)
@Composable
fun BotonGuardarViaje(clave: String, modifier: Modifier = Modifier) {
    val (guardado, cambiar) = rememberFavorito(clave)
    OutlinedButton(
        onClick = cambiar,
        shape = CircleShape,
        modifier = modifier.fillMaxWidth().height(48.dp),
    ) {
        Icon(
            if (guardado) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = null,
            tint = Primary,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(if (guardado) "Guardado en mi viaje" else "Guardar en mi viaje", color = Primary)
    }
}

// corazón sobre la foto (Explorar y Mi viaje)
@Composable
fun CorazonFavorito(clave: String, modifier: Modifier = Modifier) {
    val (guardado, cambiar) = rememberFavorito(clave)
    IconButton(
        onClick = cambiar,
        colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.9f)),
        modifier = modifier,
    ) {
        Icon(
            if (guardado) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = if (guardado) "Quitar de mi viaje" else "Guardar en mi viaje",
            tint = if (guardado) Color(0xFFE11D48) else Color.DarkGray,
        )
    }
}
