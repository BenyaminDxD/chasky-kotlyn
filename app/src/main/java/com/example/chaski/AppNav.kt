package com.example.chaski

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hasRoute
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

    // si ya inició sesión antes, Firebase lo recuerda y entra directo
    val primeraPantalla: Any = remember { if (Cuenta.usuarioActual != null) Inicio else Bienvenida }

    // después de registrarse o iniciar sesión: borra Bienvenida/Login/Registro del historial
    fun entrarALaApp() {
        Lugares.alIniciarSesion()   // si Firestore está vacío, sube los lugares
        ComidaNube.alIniciarSesion()    // y los locales de comida
        navController.navigate(Inicio) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    fun cerrarSesion() {
        Cuenta.cerrarSesion()
        navController.navigate(Bienvenida) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    fun irA(ruta: Any) = navController.navigate(ruta) {
        // Inicio siempre queda al fondo (Bienvenida/Login ya se borraron)
        popUpTo<Inicio> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    Scaffold(
        bottomBar = {
            // sin barra en Bienvenida, Registro, Login ni Inicio
            val ocultar = destinoActual == null ||
                    destinoActual.hasRoute(Bienvenida::class) ||
                    destinoActual.hasRoute(Registro::class) ||
                    destinoActual.hasRoute(Login::class) ||
                    destinoActual.hasRoute(Inicio::class)
            if (!ocultar) {
                NavigationBar {
                    pestanas.forEach { p ->
                        NavigationBarItem(
                            // en Resultado se sigue marcando la pestaña Rutas
                            // Plan y Mis lugares cuelgan de Mi viaje
                            selected = destinoActual!!.hasRoute(p.ruta::class) ||
                                    (p.ruta == Rutas && destinoActual.hasRoute(Resultado::class)) ||
                                    (p.ruta == MiViaje && (destinoActual.hasRoute(Plan::class) ||
                                            destinoActual.hasRoute(MisLugares::class) ||
                                            destinoActual.hasRoute(NuevoLugar::class))),
                            onClick = { irA(p.ruta) },
                            icon = { Icon(p.icono, contentDescription = p.titulo) },
                            label = { Text(p.titulo) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(navController, startDestination = primeraPantalla) {
            composable<Bienvenida> {
                BienvenidaScreen(
                    onRegistrarse = { navController.navigate(Registro) },
                    onIniciarSesion = { navController.navigate(Login) }
                )
            }
            composable<Registro> {
                RegistroScreen(
                    onListo = { entrarALaApp() },
                    // si ya está Login debajo, vuelve a él; si no, lo abre
                    onTengoCuenta = { navController.navigate(Login) { popUpTo<Bienvenida>() } }
                )
            }
            composable<Login> {
                LoginScreen(
                    onListo = { entrarALaApp() },
                    onCrearCuenta = { navController.navigate(Registro) { popUpTo<Bienvenida>() } }
                )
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
                    onPlan = { navController.navigate(Plan) },
                    onMisLugares = { navController.navigate(MisLugares) },
                    onCerrarSesion = { cerrarSesion() },
                    modifier = Modifier.padding(padding)
                )
            }
            composable<Plan> {
                PlanScreen(
                    onMisLugares = { navController.navigate(MisLugares) { launchSingleTop = true } },
                    modifier = Modifier.padding(padding)
                )
            }
            composable<MisLugares> {
                MisLugaresScreen(
                    onNuevo = { navController.navigate(NuevoLugar) },
                    onPlan = { navController.navigate(Plan) { launchSingleTop = true } },
                    modifier = Modifier.padding(padding)
                )
            }
            composable<NuevoLugar> {
                // al guardar vuelve a la pantalla anterior
                NuevoLugarScreen(onListo = { navController.popBackStack() }, modifier = Modifier.padding(padding))
            }
            composable<Arbol> { ArbolScreen(Modifier.padding(padding)) }
        }
    }
}