package com.example.chaski.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ChaskiColors = lightColorScheme(
    primary = Primary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    background = Fondo,
    surface = Fondo,
)

@Composable
fun ChaskiTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ChaskiColors,
        typography = Typography,
        content = content
    )
}