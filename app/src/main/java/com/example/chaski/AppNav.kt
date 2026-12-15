package com.example.chaski

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute

data class Pestana(val ruta: Any, val titulo: String, val icono: ImageVector)

val pestanas = listOf(
    Pestana(Inicio, "Inicio", Icons.Filled.Home),
    Pestana(Rutas, "Rutas", Icons.Filled.Explore),
    Pestana(Explorar, "Explorar", Icons.Filled.TravelExplore),
    Pestana(Comida, "Comida", Icons.Filled.Restaurant),
    Pestana(MiViaje, "Mi viaje", Icons.Filled.Favorite),
    Pestana(Arbol, "Árbol", Icons.Filled.Forest),
)

@Composable
fun AppNav() {
    val navController = rememberNavController()
    val entrada by navController.currentBackStackEntryAsState()
    val destinoActual = entrada?.destination

    fun irA(ruta: Any) = navController.navigate(ruta) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    Scaffold(
        bottomBar = {
            // sin barra en Bienvenida, Registro ni Inicio
            val ocultar = destinoActual == null ||
                    destinoActual.hasRoute(Bienvenida::class) ||
                    destinoActual.hasRoute(Registro::class) ||
                    destinoActual.hasRoute(Inicio::class)
            if (!ocultar) {
                NavigationBar {
                    pestanas.forEach { p ->
                        NavigationBarItem(
                            // en Resultado se sigue marcando la pestaña Rutas
                            selected = destinoActual!!.hasRoute(p.ruta::class) ||
                                    (p.ruta == Rutas && destinoActual.hasRoute(Resultado::class)),
                            onClick = { irA(p.ruta) },
                            icon = { Icon(p.icono, contentDescription = p.titulo) },
                            label = { Text(p.titulo) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = Bienvenida) {
            composable<Bienvenida> {
                BienvenidaScreen(
                    onRegistrarse = { navController.navigate(Registro) },
                    onIniciarSesion = { navController.navigate(Registro) }
                )
            }
            composable<Registro> {
                RegistroScreen(onContinuar = {
                    navController.navigate(Inicio) {
                        popUpTo<Bienvenida> { inclusive = true }
                    }
                })
            }
            composable<Inicio> {
                InicioScreen(
                    onViajar = { irA(Rutas) },
                    onComida = { irA(Comida) },
                    onRecomendacion = { irA(Arbol) },
                    onExplorar = { irA(Explorar) }
                )
            }
            composable<Rutas> {
                RutasScreen(
                    // Rutas -> Resultado con la lista. Rutas queda debajo para volver con "atrás"
                    onVerRecomendacion = { hechos -> navController.navigate(Resultado(hechos)) },
                    modifier = Modifier.padding(padding)
                )
            }
            composable<Resultado> { entrada ->
                val ruta = entrada.toRoute<Resultado>()     // recupera Resultado con sus datos
                ResultadoScreen(
                    hechos = ruta.hechos,
                    onCambiarPreferencias = { navController.popBackStack() },
                    onNuevaConsulta = { irA(Inicio) },
                    modifier = Modifier.padding(padding)
                )
            }
            composable<Explorar> { ExplorarScreen(Modifier.padding(padding)) }
            composable<Comida> { ComidaScreen(Modifier.padding(padding)) }
            composable<MiViaje> {
                MiViajeScreen(
                    onExplorar = { irA(Explorar) },
                    modifier = Modifier.padding(padding)
                )
            }
            composable<Arbol> { ArbolScreen(Modifier.padding(padding)) }
        }
    }
}