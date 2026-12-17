package com.example.chaski

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.chaski.ui.theme.ChaskiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Lugares.iniciar(this)   // empieza a escuchar los lugares de Firestore
        ComidaNube.iniciar(this)    // y los locales de comida
        setContent {
            ChaskiTheme {
                AppNav()
            }
        }
    }
}