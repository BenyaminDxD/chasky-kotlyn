<div align="center">

# 🏃 CHASKI — Guía turística inteligente de Puno

**App Android para descubrir rutas, sabores y experiencias del altiplano peruano.**

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white)
![Estado](https://img.shields.io/badge/estado-en%20desarrollo-FE932C)

</div>

---

## 📖 Descripción

**Chaski** (del quechua *chasqui*, mensajero del Tahuantinsuyo) es una aplicación móvil que funciona como guía turística de la región **Puno, Perú**. Permite al visitante conocer destinos como el lago Titicaca, las islas de los Uros, Taquile o Llachón, descubrir la gastronomía típica y armar su propio itinerario de viaje.

Es la versión Android del sistema recomendador **CHASKI**, desarrollado como proyecto universitario en la **Escuela Profesional de Ingeniería de Sistemas** de la **Universidad Nacional del Altiplano (UNA Puno)**.

## ✨ Funcionalidades

| Pantalla | Descripción | Estado |
|---|---|:---:|
| **Bienvenida** | Presentación de la app con opción de registrarse o iniciar sesión | ✅ |
| **Registro** | Formulario con nombre, edad, correo, contraseña y "¿primera visita a Puno?" | ✅ |
| **Inicio** | Destino sugerido al azar y accesos rápidos a las secciones | ✅ |
| **Comida** | Platos típicos de Puno filtrados por categoría; se marcan con ♥ para probarlos | ✅ |
| **Mi viaje** | Itinerario personal: agregar lugares, marcarlos como visitados, ver el progreso y las comidas favoritas | ✅ |
| **Rutas** | Rutas turísticas por la región | 🚧 |
| **Explorar** | Catálogo de todos los lugares de la región | 🚧 |
| **Árbol** | Recomendación rápida mediante árbol de decisión | 🚧 |

## 🛠️ Tecnologías

| Área | Herramienta |
|---|---|
| Lenguaje | Kotlin 2.2 |
| Interfaz | Jetpack Compose + Material 3 |
| Navegación | Navigation Compose con rutas tipadas (`kotlinx.serialization`) |
| Diseño | ConstraintLayout para Compose |
| Íconos | Material Icons Extended |
| Imágenes | Coil 3 |
| Compilación | Gradle 9.5 (Kotlin DSL) + Version Catalog (`libs.versions.toml`) |

## 📂 Estructura del proyecto

```
app/src/main/java/com/example/chaski/
├── MainActivity.kt      # Punto de entrada: aplica el tema y carga AppNav
├── AppNav.kt            # NavHost, barra inferior y pestañas
├── Rutas.kt             # Objetos @Serializable que definen cada ruta de navegación
├── Destinos.kt          # Modelo Destino + lista de lugares turísticos
├── Pantallas.kt         # BienvenidaScreen y RegistroScreen
├── InicioScreen.kt      # Pantalla principal con destino sugerido
├── ComidaScreen.kt      # Gastronomía típica con filtros y favoritos
├── MiViajeScreen.kt     # Itinerario personal del viajero
├── ViajeEstado.kt       # Estado compartido entre Comida y Mi viaje
└── ui/theme/            # Colores, tipografía y tema de la app
```

## 🧭 Flujo de navegación

```mermaid
flowchart LR
    A[Bienvenida] --> B[Registro]
    B --> C[Inicio]
    C --> D[Rutas]
    C --> E[Comida]
    C --> F[Árbol]
    C --> G[Explorar]
    E <--> H[Mi viaje]
```

Desde **Inicio** en adelante, la barra inferior permite moverse entre *Inicio, Rutas, Explorar, Comida, Mi viaje* y *Árbol*.

## 🚀 Cómo ejecutar

**Requisitos:** Android Studio (versión reciente), JDK 17 o superior y un emulador o celular con Android 7.0 (API 24) o superior.

1. Clona el repositorio:
   ```bash
   git clone https://github.com/BenyaminDxD/chasky-kotlyn.git
   ```
2. Ábrelo en Android Studio con **File → Open** y espera a que termine la sincronización de Gradle.
3. Elige un emulador o conecta tu celular con la depuración USB activada.
4. Presiona **▶ Run 'app'**.

## 👥 Equipo de desarrollo

| Integrante | GitHub | Aportes principales |
|---|---|---|
| Benjamin Chuquimia Arroyo | [@BenyaminDxD](https://github.com/BenyaminDxD) | Estructura del proyecto, navegación, pantallas de Inicio, Rutas y Explorar |
| Juan Diego Nieto Paco | [@Nietoo2006](https://github.com/Nietoo2006) | Pantallas de Comida y Mi viaje, estado compartido del itinerario |
| Abraham Hermosilla Coila | [@usuario](https://github.com/usuario) | Pantallas de Bienvenida y Registro, Árbol de recomendación, documentación |

Las pantallas iniciales (Bienvenida, Registro e Inicio) se diseñaron en equipo.

## 🌿 Forma de trabajo

- **`main`**: versión estable que siempre compila.
- **`feature/<nombre>`**: una rama por pantalla o funcionalidad (ej. `feature/comida-miviaje`).
- Cada cambio entra a `main` mediante un **Pull Request** revisado por otro integrante.
- Mensajes de commit en español y en presente, por ejemplo: `Agrega pantalla Comida con filtros por categoría`.

## 🗺️ Próximos pasos

- [ ] Completar las pantallas Rutas, Explorar y Árbol
- [ ] Guardar el itinerario y los favoritos con DataStore o Room
- [ ] Conectar con el sistema recomendador CHASKI (motor de reglas y árbol de decisión)
- [ ] Mostrar los destinos en un mapa
- [ ] Agregar más destinos y platos típicos

---

<div align="center">

Hecho con 💜 en Puno, Perú · Universidad Nacional del Altiplano · 2026

</div>
